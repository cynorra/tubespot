package com.cynorra.tubespot;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.UUID;

public class AuthActivity extends AppCompatActivity {

    private WebView webView;
    private String pendingState;
    private static final String CLIENT_ID = "049362f3e6c04e2ca26af07cd2d6174f";
    private static final String REDIRECT_URI = "tubespot://callback";
    private static final String SCOPES = "user-top-read user-read-currently-playing";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        webView = findViewById(R.id.webView);
        webView.getSettings().setJavaScriptEnabled(true);
        
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (uri.getScheme() != null && uri.getScheme().equals("tubespot")) {
                    String fragment = uri.getFragment(); // Implicit grant returns token in fragment
                    if (fragment != null && fragment.contains("access_token=")) {
                        String token = extractFragmentParam(fragment, "access_token");
                        String returnedState = extractFragmentParam(fragment, "state");

                        if (pendingState == null || !pendingState.equals(returnedState)) {
                            Toast.makeText(AuthActivity.this, "Güvenlik doğrulaması başarısız oldu, lütfen tekrar deneyin.", Toast.LENGTH_LONG).show();
                            return true;
                        }

                        // Save token to SharedPreferences
                        getSharedPreferences("SpotifyPrefs", MODE_PRIVATE).edit()
                                .putString("spotify_token", token)
                                .apply();
                                
                        // Sign in anonymously to Firebase
                        com.cynorra.tubespot.data.remote.FirebaseManager.getInstance().getAuth().signInAnonymously()
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    String userId = task.getResult().getUser().getUid();
                                    
                                    new com.cynorra.tubespot.data.repository.SpotifyRepository().syncUserDataToFirebase(
                                        token, userId, new com.cynorra.tubespot.data.repository.SpotifyRepository.SyncCallback() {
                                            @Override
                                            public void onSuccess() {
                                                Toast.makeText(AuthActivity.this, "Giriş ve Senkronizasyon Başarılı!", Toast.LENGTH_SHORT).show();
                                                startActivity(new Intent(AuthActivity.this, MainActivity.class));
                                                finish();
                                            }

                                            @Override
                                            public void onError(String message) {
                                                Toast.makeText(AuthActivity.this, "Senkronizasyon Hatası: " + message, Toast.LENGTH_LONG).show();
                                            }
                                        }
                                    );
                                } else {
                                    Toast.makeText(AuthActivity.this, "Firebase Giriş Hatası!", Toast.LENGTH_SHORT).show();
                                }
                            });
                    }
                    return true;
                }
                return false;
            }
        });

        pendingState = UUID.randomUUID().toString();
        String authUrl = "https://accounts.spotify.com/authorize?client_id=" + CLIENT_ID +
                "&response_type=token&redirect_uri=" + REDIRECT_URI +
                "&scope=" + SCOPES +
                "&state=" + pendingState;

        webView.loadUrl(authUrl);
    }

    private static String extractFragmentParam(String fragment, String key) {
        for (String part : fragment.split("&")) {
            int eq = part.indexOf('=');
            if (eq > 0 && part.substring(0, eq).equals(key)) {
                return part.substring(eq + 1);
            }
        }
        return null;
    }
}
