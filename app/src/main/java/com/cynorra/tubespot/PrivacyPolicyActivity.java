package com.cynorra.tubespot;

import android.os.Bundle;
import android.webkit.WebView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Renders the bundled privacy policy draft (assets/privacy_policy.html).
 * Before a Play Store release this content must be published at a public URL
 * and both this screen and the Play Console listing updated to point at it.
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
