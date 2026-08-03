package com.cynorra.tubespot;

import android.os.Bundle;
import android.webkit.WebView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Renders the bundled privacy policy (assets/privacy_policy.html), which is kept in
 * sync with the public copy at docs/privacy-policy.html — the URL entered in Play Console.
 */
public class PrivacyPolicyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_privacy_policy);

        WebView webView = findViewById(R.id.webViewPrivacyPolicy);
        webView.loadUrl("file:///android_asset/privacy_policy.html");
    }
}
