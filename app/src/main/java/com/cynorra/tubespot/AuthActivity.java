package com.cynorra.tubespot;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.browser.customtabs.CustomTabsIntent;

import com.cynorra.tubespot.data.local.TokenStore;
import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.data.remote.SpotifyConfig;
import com.cynorra.tubespot.data.repository.SpotifyAuthRepository;
import com.cynorra.tubespot.data.repository.SpotifyRepository;
import com.cynorra.tubespot.util.AnalyticsUtil;
import com.cynorra.tubespot.util.PkceUtil;

import java.util.UUID;

/**
 * Spotify Authorization Code + PKCE login, driven through a Chrome Custom Tab
 * (Spotify's developer terms disallow embedded WebView login).
 */
public class AuthActivity extends AppCompatActivity {

    private static final String REDIRECT_SCHEME = "tubespot";

    private TokenStore tokenStore;
    private SpotifyAuthRepository authRepository;
    private boolean exchangeInFlight = false;

    private Button btnLogin;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        btnLogin = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.progressBar);

        tokenStore = TokenStore.getInstance(this);
        authRepository = new SpotifyAuthRepository();

        btnLogin.setOnClickListener(v -> startLogin());
        com.cynorra.tubespot.util.MotionUtils.startPulse(btnLogin);

        Uri redirectData = getIntent() != null ? getIntent().getData() : null;
        if (redirectData != null && REDIRECT_SCHEME.equals(redirectData.getScheme())) {
            showLoading();
            handleRedirect(redirectData);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!exchangeInFlight) {
            hideLoading();
        }
    }

    private void showLoading() {
        btnLogin.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);
    }

    private void hideLoading() {
        btnLogin.setVisibility(View.VISIBLE);
        progressBar.setVisibility(View.GONE);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        Uri redirectData = intent.getData();
        if (redirectData != null && REDIRECT_SCHEME.equals(redirectData.getScheme())) {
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
