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
                        // TODO: Save token to SharedPreferences or Firebase
                        Toast.makeText(AuthActivity.this, "Giriş Başarılı!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(AuthActivity.this, MainActivity.class));
                        finish();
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
