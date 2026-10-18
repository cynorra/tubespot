package com.cynorra.tubespot;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.content.ContextCompat;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialException;

import com.cynorra.tubespot.data.local.GuestSession;
import com.cynorra.tubespot.data.local.TokenStore;
import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.data.remote.SpotifyConfig;
import com.cynorra.tubespot.data.repository.SpotifyAuthRepository;
import com.cynorra.tubespot.data.repository.SpotifyRepository;
import com.cynorra.tubespot.util.AnalyticsUtil;
import com.cynorra.tubespot.util.PkceUtil;
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

import java.util.UUID;

/**
 * Entry point for signing in. Offers Google sign-in and a time-limited guest account; the
 * original Spotify Authorization Code + PKCE login (driven through a Chrome Custom Tab, since
 * Spotify's developer terms disallow embedded WebView login) is used only while
 * {@link SpotifyConfig#ENABLED} is on.
 */
public class AuthActivity extends AppCompatActivity {

    /** Set by the splash screen when a guest's trial has run out and a real sign-in is required. */
    public static final String EXTRA_GUEST_EXPIRED = "guest_expired";

    /** Set when a guest opens this screen from the profile just to attach a Google account. */
    public static final String EXTRA_LINK_ONLY = "link_only";

    private static final String REDIRECT_SCHEME = "tubespot";

    private TokenStore tokenStore;
    private SpotifyAuthRepository authRepository;
    private boolean exchangeInFlight = false;

    private View llAuthButtons;
    private Button btnLogin;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        llAuthButtons = findViewById(R.id.llAuthButtons);
        btnLogin = findViewById(R.id.btnLogin);
        Button btnGoogle = findViewById(R.id.btnGoogle);
        Button btnGuest = findViewById(R.id.btnGuest);
        TextView tvAuthNotice = findViewById(R.id.tvAuthNotice);
        progressBar = findViewById(R.id.progressBar);

        tokenStore = TokenStore.getInstance(this);
        authRepository = new SpotifyAuthRepository();

        if (SpotifyConfig.ENABLED) {
            btnLogin.setVisibility(View.VISIBLE);
            btnGoogle.setVisibility(View.GONE);
            btnGuest.setVisibility(View.GONE);
            btnLogin.setOnClickListener(v -> startLogin());
            com.cynorra.tubespot.util.MotionUtils.startPulse(btnLogin);

            Uri redirectData = getIntent() != null ? getIntent().getData() : null;
            if (redirectData != null && REDIRECT_SCHEME.equals(redirectData.getScheme())) {
                showLoading();
                handleRedirect(redirectData);
            }
            return;
        }

        boolean guestExpired = getIntent().getBooleanExtra(EXTRA_GUEST_EXPIRED, false);
        if (guestExpired) {
            tvAuthNotice.setText(R.string.auth_guest_expired);
            tvAuthNotice.setVisibility(View.VISIBLE);
            btnGuest.setVisibility(View.GONE);
        } else if (getIntent().getBooleanExtra(EXTRA_LINK_ONLY, false)) {
            btnGuest.setVisibility(View.GONE);
        } else {
            btnGuest.setText(getString(R.string.auth_continue_guest, GuestSession.DURATION_DAYS));
            btnGuest.setOnClickListener(v -> startGuest());
        }

        // The Google web client id is generated from google-services.json once Google sign-in is
        // set up in the Firebase console; without it the button would have nothing to talk to.
        if (googleWebClientId() == null) {
            btnGoogle.setVisibility(View.GONE);
        } else {
            btnGoogle.setOnClickListener(v -> startGoogleSignIn());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!exchangeInFlight && SpotifyConfig.ENABLED) {
            hideLoading();
        }
    }

    private void showLoading() {
        llAuthButtons.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);
    }

    private void hideLoading() {
        llAuthButtons.setVisibility(View.VISIBLE);
        progressBar.setVisibility(View.GONE);
    }

    private String googleWebClientId() {
        return googleWebClientId(this);
    }

    /** Null until Google sign-in is configured in Firebase and google-services.json is refreshed. */
    public static String googleWebClientId(Context context) {
        int id = context.getResources().getIdentifier("default_web_client_id", "string", context.getPackageName());
        return id == 0 ? null : context.getString(id);
    }

    // --- Guest ---------------------------------------------------------------------------

    private void startGuest() {
        if (GuestSession.isExpired(this)) {
            // Logging out must not hand out a fresh trial.
            TextView tvAuthNotice = findViewById(R.id.tvAuthNotice);
            tvAuthNotice.setText(R.string.auth_guest_expired);
            tvAuthNotice.setVisibility(View.VISIBLE);
            findViewById(R.id.btnGuest).setVisibility(View.GONE);
            return;
        }
        showLoading();
        FirebaseManager.getInstance().getAuth().signInAnonymously()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        GuestSession.startIfNeeded(this);
                        MusicTasteActivity.continueFlow(this);
                    } else {
                        hideLoading();
                        Toast.makeText(this, getString(R.string.error_firebase_login_failed), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // --- Google --------------------------------------------------------------------------

    private void startGoogleSignIn() {
        String webClientId = googleWebClientId();
        if (webClientId == null) {
            return;
        }
        showLoading();
        GetSignInWithGoogleOption option = new GetSignInWithGoogleOption.Builder(webClientId).build();
        GetCredentialRequest request = new GetCredentialRequest.Builder().addCredentialOption(option).build();
        CredentialManager.create(this).getCredentialAsync(this, request, null,
                ContextCompat.getMainExecutor(this),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override
                    public void onResult(GetCredentialResponse result) {
                        if (result.getCredential() instanceof CustomCredential
                                && GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                                .equals(result.getCredential().getType())) {
                            try {
                                GoogleIdTokenCredential google = GoogleIdTokenCredential
                                        .createFrom(result.getCredential().getData());
                                signInToFirebaseWithGoogle(google.getIdToken());
                                return;
                            } catch (GoogleIdTokenParsingException ignored) {
                                // fall through to the failure path
                            }
                        }
                        onGoogleFailed();
                    }

                    @Override
                    public void onError(GetCredentialException e) {
                        onGoogleFailed();
                    }
                });
    }

    private void onGoogleFailed() {
        hideLoading();
        Toast.makeText(this, R.string.auth_google_failed, Toast.LENGTH_SHORT).show();
    }

    /**
     * A signed-in guest keeps their profile: the Google credential is linked to the existing
     * anonymous account. If that Google account already has its own account, sign into it instead.
     */
    private void signInToFirebaseWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        FirebaseUser current = FirebaseManager.getInstance().getAuth().getCurrentUser();
        if (current != null && current.isAnonymous()) {
            current.linkWithCredential(credential).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    onGoogleSignedIn();
                } else if (task.getException() instanceof FirebaseAuthUserCollisionException) {
                    signInWithCredential(credential);
                } else {
                    onGoogleFailed();
                }
            });
        } else {
            signInWithCredential(credential);
        }
    }

    private void signInWithCredential(AuthCredential credential) {
        FirebaseManager.getInstance().getAuth().signInWithCredential(credential)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        onGoogleSignedIn();
                    } else {
                        onGoogleFailed();
                    }
                });
    }

    private void onGoogleSignedIn() {
        GuestSession.clear(this);
        MusicTasteActivity.continueFlow(this);
    }

    // --- Spotify (only while SpotifyConfig.ENABLED) ----------------------------------------

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        Uri redirectData = intent.getData();
        if (SpotifyConfig.ENABLED && redirectData != null && REDIRECT_SCHEME.equals(redirectData.getScheme())) {
            showLoading();
            handleRedirect(redirectData);
        }
    }

    private void startLogin() {
        showLoading();
        String codeVerifier = PkceUtil.generateCodeVerifier();
        String codeChallenge = PkceUtil.generateCodeChallenge(codeVerifier);
        String state = UUID.randomUUID().toString();
        tokenStore.savePendingCodeVerifier(codeVerifier);
        tokenStore.savePendingState(state);

        Uri authUri = Uri.parse("https://accounts.spotify.com/authorize").buildUpon()
                .appendQueryParameter("client_id", SpotifyConfig.CLIENT_ID)
                .appendQueryParameter("response_type", "code")
                .appendQueryParameter("redirect_uri", SpotifyConfig.REDIRECT_URI)
                .appendQueryParameter("code_challenge_method", "S256")
                .appendQueryParameter("code_challenge", codeChallenge)
                .appendQueryParameter("scope", SpotifyConfig.SCOPES)
                .appendQueryParameter("state", state)
                .build();

        CustomTabsIntent customTabsIntent = new CustomTabsIntent.Builder().build();
        customTabsIntent.launchUrl(this, authUri);
    }

    private void handleRedirect(Uri redirectUri) {
        if (exchangeInFlight) {
            return;
        }

        String authError = redirectUri.getQueryParameter("error");
        if (authError != null) {
            hideLoading();
            Toast.makeText(this, getString(R.string.error_spotify_login_incomplete), Toast.LENGTH_LONG).show();
            return;
        }

        String code = redirectUri.getQueryParameter("code");
        String returnedState = redirectUri.getQueryParameter("state");
        String pendingState = tokenStore.consumePendingState();
        String codeVerifier = tokenStore.consumePendingCodeVerifier();

        if (code == null || codeVerifier == null || pendingState == null || !pendingState.equals(returnedState)) {
            hideLoading();
            Toast.makeText(this, getString(R.string.error_security_verification_failed), Toast.LENGTH_LONG).show();
            return;
        }

        exchangeInFlight = true;
        authRepository.exchangeCodeForTokens(this, code, codeVerifier, SpotifyConfig.REDIRECT_URI, SpotifyConfig.CLIENT_ID,
                new SpotifyAuthRepository.TokenCallback() {
                    @Override
                    public void onSuccess(String accessToken) {
                        signInToFirebaseAndSync(accessToken);
                    }

                    @Override
                    public void onError(String message) {
                        exchangeInFlight = false;
                        hideLoading();
                        Toast.makeText(AuthActivity.this, getString(R.string.error_spotify_token_failed, message), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void signInToFirebaseAndSync(String accessToken) {
        FirebaseManager.getInstance().getAuth().signInAnonymously()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null && task.getResult().getUser() != null) {
                        String userId = task.getResult().getUser().getUid();
                        new SpotifyRepository().syncUserDataToFirebase(accessToken, userId,
                                new SpotifyRepository.SyncCallback() {
                                    @Override
                                    public void onSuccess() {
                                        AnalyticsUtil.logEvent(AuthActivity.this, AnalyticsUtil.EVENT_SPOTIFY_CONNECTED);
                                        goToMain();
                                    }

                                    @Override
                                    public void onError(String message) {
                                        Toast.makeText(AuthActivity.this,
                                                getString(R.string.error_sync_failed, message), Toast.LENGTH_LONG).show();
                                        goToMain();
                                    }
                                });
                    } else {
                        exchangeInFlight = false;
                        hideLoading();
                        Toast.makeText(AuthActivity.this, getString(R.string.error_firebase_login_failed), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void goToMain() {
        startActivity(new Intent(AuthActivity.this, MainActivity.class));
        finish();
    }
}
