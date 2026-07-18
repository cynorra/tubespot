package com.cynorra.tubespot;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.cynorra.tubespot.data.local.TokenStore;
import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.data.repository.SpotifyAuthRepository;
import com.google.android.gms.ads.MobileAds;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;

public class SplashActivity extends AppCompatActivity {

    private static final String CLIENT_ID = "049362f3e6c04e2ca26af07cd2d6174f";
    private static final long MIN_SPLASH_DELAY_MS = 1200L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        initializeConsentAndAds();

        new Handler(Looper.getMainLooper()).postDelayed(this::resolveStartDestination, MIN_SPLASH_DELAY_MS);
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
        new SpotifyAuthRepository().refreshAccessToken(this, CLIENT_ID, new SpotifyAuthRepository.TokenCallback() {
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
