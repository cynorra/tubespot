package com.cynorra.tubespot;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.browser.customtabs.CustomTabsIntent;

import com.cynorra.tubespot.data.local.TokenStore;
import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.data.repository.SpotifyAuthRepository;
import com.cynorra.tubespot.data.repository.SpotifyRepository;
import com.cynorra.tubespot.util.PkceUtil;

import java.util.UUID;

/**
 * Spotify Authorization Code + PKCE login, driven through a Chrome Custom Tab
 * (Spotify's developer terms disallow embedded WebView login).
 */
public class AuthActivity extends AppCompatActivity {

    private static final String CLIENT_ID = "049362f3e6c04e2ca26af07cd2d6174f";
    private static final String REDIRECT_URI = "tubespot://callback";
    private static final String REDIRECT_SCHEME = "tubespot";
    private static final String SCOPES = "user-top-read user-read-currently-playing";

    private TokenStore tokenStore;
    private SpotifyAuthRepository authRepository;
    private boolean exchangeInFlight = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        tokenStore = TokenStore.getInstance(this);
        authRepository = new SpotifyAuthRepository();

        Uri redirectData = getIntent() != null ? getIntent().getData() : null;
        if (redirectData != null && REDIRECT_SCHEME.equals(redirectData.getScheme())) {
            handleRedirect(redirectData);
        } else {
            startLogin();
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        Uri redirectData = intent.getData();
        if (redirectData != null && REDIRECT_SCHEME.equals(redirectData.getScheme())) {
            handleRedirect(redirectData);
        }
    }

    private void startLogin() {
        String codeVerifier = PkceUtil.generateCodeVerifier();
        String codeChallenge = PkceUtil.generateCodeChallenge(codeVerifier);
        String state = UUID.randomUUID().toString();
        tokenStore.savePendingCodeVerifier(codeVerifier);
        tokenStore.savePendingState(state);

        Uri authUri = Uri.parse("https://accounts.spotify.com/authorize").buildUpon()
                .appendQueryParameter("client_id", CLIENT_ID)
                .appendQueryParameter("response_type", "code")
                .appendQueryParameter("redirect_uri", REDIRECT_URI)
                .appendQueryParameter("code_challenge_method", "S256")
                .appendQueryParameter("code_challenge", codeChallenge)
                .appendQueryParameter("scope", SCOPES)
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
            Toast.makeText(this, "Spotify girişi tamamlanmadı.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        String code = redirectUri.getQueryParameter("code");
        String returnedState = redirectUri.getQueryParameter("state");
        String pendingState = tokenStore.consumePendingState();
        String codeVerifier = tokenStore.consumePendingCodeVerifier();

        if (code == null || codeVerifier == null || pendingState == null || !pendingState.equals(returnedState)) {
            Toast.makeText(this, "Güvenlik doğrulaması başarısız oldu, lütfen tekrar deneyin.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        exchangeInFlight = true;
        authRepository.exchangeCodeForTokens(this, code, codeVerifier, REDIRECT_URI, CLIENT_ID,
                new SpotifyAuthRepository.TokenCallback() {
                    @Override
                    public void onSuccess(String accessToken) {
                        signInToFirebaseAndSync(accessToken);
                    }

                    @Override
                    public void onError(String message) {
                        exchangeInFlight = false;
                        Toast.makeText(AuthActivity.this, "Spotify token alınamadı: " + message, Toast.LENGTH_LONG).show();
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
                                        goToMain();
                                    }

                                    @Override
                                    public void onError(String message) {
                                        Toast.makeText(AuthActivity.this,
                                                "Senkronizasyon Hatası: " + message, Toast.LENGTH_LONG).show();
                                        goToMain();
                                    }
                                });
                    } else {
                        exchangeInFlight = false;
                        Toast.makeText(AuthActivity.this, "Firebase Giriş Hatası!", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void goToMain() {
        startActivity(new Intent(AuthActivity.this, MainActivity.class));
        finish();
    }
}
