package com.cynorra.tubespot;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Initialize AdMob
        com.google.android.gms.ads.MobileAds.initialize(this, initializationStatus -> {});

        // Simple splash screen delay
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            boolean hasSpotifyToken = getSharedPreferences("SpotifyPrefs", MODE_PRIVATE)
                    .getString("spotify_token", null) != null;
            boolean hasFirebaseSession = com.cynorra.tubespot.data.remote.FirebaseManager.getInstance()
                    .getAuth().getCurrentUser() != null;

            Class<?> destination = (hasSpotifyToken && hasFirebaseSession)
                    ? MainActivity.class
                    : AuthActivity.class;

            startActivity(new Intent(SplashActivity.this, destination));
            finish();
        }, 2000);
    }
}
