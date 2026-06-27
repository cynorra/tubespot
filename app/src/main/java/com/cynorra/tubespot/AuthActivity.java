package com.cynorra.tubespot;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AuthActivity extends AppCompatActivity {

    private WebView webView;
    private static final String CLIENT_ID = "REPLACE_WITH_YOUR_SPOTIFY_CLIENT_ID";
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
                    String accessToken = uri.getFragment(); // Implicit grant returns token in fragment
                    if (accessToken != null && accessToken.contains("access_token=")) {
                        String token = accessToken.split("access_token=")[1].split("&")[0];
                        
                        // Save token to SharedPreferences
                        getSharedPreferences("SpotifyPrefs", MODE_PRIVATE).edit()
                                .putString("spotify_token", token)
                                .apply();
                                
                        // Sign in anonymously to Firebase
                        com.cynorra.tubespot.data.remote.FirebaseManager.getInstance().getAuth().signInAnonymously()
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    String userId = task.getResult().getUser().getUid();
                                    // Save initial user data
                                    java.util.Map<String, Object> userData = new java.util.HashMap<>();
                                    userData.put("createdAt", com.google.firebase.firestore.FieldValue.serverTimestamp());
                                    userData.put("spotifyToken", token); // for reference
                                    com.cynorra.tubespot.data.remote.FirebaseManager.getInstance().getDb()
                                        .collection("users").document(userId).set(userData, com.google.firebase.firestore.SetOptions.merge());
                                        
                                    Toast.makeText(AuthActivity.this, "Giriş Başarılı!", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(AuthActivity.this, MainActivity.class));
                                    finish();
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

        String authUrl = "https://accounts.spotify.com/authorize?client_id=" + CLIENT_ID +
                "&response_type=token&redirect_uri=" + REDIRECT_URI +
                "&scope=" + SCOPES;
        
        webView.loadUrl(authUrl);
    }
}
