package com.cynorra.tubespot;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.cynorra.tubespot.data.local.GuestSession;
import com.cynorra.tubespot.data.local.TokenStore;
import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.data.remote.SpotifyConfig;
import com.cynorra.tubespot.data.repository.SpotifyAuthRepository;
import com.google.android.gms.ads.MobileAds;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;

public class SplashActivity extends AppCompatActivity {

    private static final long MIN_SPLASH_DELAY_MS = 1200L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        com.cynorra.tubespot.util.ReferralManager.handleDeepLink(this, getIntent().getData());
        com.cynorra.tubespot.util.ReferralManager.captureInstallReferrer(this);

        com.cynorra.tubespot.util.ConsentManager.applyAnalytics(this);
        com.cynorra.tubespot.util.ModerationUtil.load(this);
        animateBrandEntrance();
        initializeConsentAndAds();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (!isFinishing() && !isDestroyed()) {
                com.cynorra.tubespot.util.ConsentManager.requireAccepted(this, this::resolveStartDestination);
            }
        }, MIN_SPLASH_DELAY_MS);
    }

    private void animateBrandEntrance() {
        TextView brand = findViewById(R.id.tvSplashBrand);
        brand.setAlpha(0f);
        brand.setScaleX(0.8f);
        brand.setScaleY(0.8f);
        brand.setTranslationY(24f);
        brand.animate()
                .alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                .setDuration(500L)
                .setInterpolator(new DecelerateInterpolator())
                .setListener(null)
                .start();
    }

    /**
     * Spotify/AdMob's terms require GDPR/UK consent to be gathered before requesting ads.
     * Ad initialization only proceeds once the UMP SDK confirms it's safe to request ads
     * (either consent was granted, or the user is outside a region that requires it).
     */
    private void initializeConsentAndAds() {
        ConsentRequestParameters params = new ConsentRequestParameters.Builder().build();

        ConsentInformation consentInformation = UserMessagingPlatform.getConsentInformation(this);
        consentInformation.requestConsentInfoUpdate(this, params,
                () -> UserMessagingPlatform.loadAndShowConsentFormIfRequired(this, formError ->
                        initializeAdsIfAllowed(consentInformation)),
                requestConsentError -> initializeAdsIfAllowed(consentInformation));
    }

    private void initializeAdsIfAllowed(ConsentInformation consentInformation) {
        if (consentInformation.canRequestAds()) {
            MobileAds.initialize(this, initializationStatus -> {});
        }
    }

    private void resolveStartDestination() {
        boolean hasFirebaseSession = FirebaseManager.getInstance().getAuth().getCurrentUser() != null;
        TokenStore tokenStore = TokenStore.getInstance(this);

        if (!SpotifyConfig.ENABLED) {
            if (!hasFirebaseSession) {
                goTo(AuthActivity.class);
                return;
            }
            if (FirebaseManager.getInstance().getAuth().getCurrentUser().isAnonymous()) {
                // Anonymous sessions from before guest limits existed also get a fresh window.
                GuestSession.startIfNeeded(this);
                // Without Google configured the sign-in screen could not offer a way out, so don't lock guests out.
                if (GuestSession.isExpired(this) && AuthActivity.googleWebClientId(this) != null) {
                    startActivity(new Intent(this, AuthActivity.class)
                            .putExtra(AuthActivity.EXTRA_GUEST_EXPIRED, true));
                    finish();
                    return;
                }
            }
            MusicTasteActivity.continueFlow(this);
            return;
        }

        if (!hasFirebaseSession || (!tokenStore.isAccessTokenValid() && !tokenStore.hasRefreshToken())) {
            goTo(AuthActivity.class);
            return;
        }

        if (tokenStore.isAccessTokenValid()) {
            goTo(MainActivity.class);
            return;
        }

        // Access token expired but we still have a refresh token: try a silent refresh
        // before forcing the user through the login screen again.
        new SpotifyAuthRepository().refreshAccessToken(this, SpotifyConfig.CLIENT_ID, new SpotifyAuthRepository.TokenCallback() {
            @Override
            public void onSuccess(String accessToken) {
                goTo(MainActivity.class);
            }

            @Override
            public void onError(String message) {
                goTo(AuthActivity.class);
            }
        });
    }

    private void goTo(Class<?> destination) {
        startActivity(new Intent(SplashActivity.this, destination));
        finish();
    }
}
