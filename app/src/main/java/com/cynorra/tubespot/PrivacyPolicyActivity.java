package com.cynorra.tubespot;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Renders the bundled privacy policy (assets/privacy_policy.html), which is kept in
 * sync with the public copy at docs/privacy-policy.html — the URL entered in Play Console.
 */
public class PrivacyPolicyActivity extends AppCompatActivity {

    /** Asset to show: privacy_policy.html (default) or terms.html. */
    public static final String EXTRA_PAGE = "page";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_privacy_policy);

        WebView webView = findViewById(R.id.webViewPrivacyPolicy);
        // Bundled pages stay in this WebView; mailto and web links open in their own apps.
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if ("file".equals(request.getUrl().getScheme())) {
                    return false;
                }
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, request.getUrl()));
                } catch (ActivityNotFoundException ignored) {
                    // No e-mail or browser app: the address is visible in the text.
                }
                return true;
            }
        });
        boolean terms = "terms.html".equals(getIntent().getStringExtra(EXTRA_PAGE));
        webView.loadUrl("file:///android_asset/" + (terms ? "terms.html" : "privacy_policy.html"));
    }
}
