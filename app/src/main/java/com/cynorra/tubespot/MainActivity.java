package com.cynorra.tubespot;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.data.remote.SpotifyConfig;
import com.cynorra.tubespot.data.repository.SpotifyAuthRepository;
import com.cynorra.tubespot.data.repository.SpotifyRepository;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    // Bottom nav tab order, used to decide slide direction between tabs.
    private static final int[] TAB_ORDER = {
            R.id.nav_feed, R.id.nav_match, R.id.nav_concert, R.id.nav_collab, R.id.nav_profile
    };

    private static final long CURRENTLY_PLAYING_POLL_INTERVAL_MS = 5_000L; // 5 saniyede bir (anlık hissi için)

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                // No-op either way: push is a nice-to-have, the app works fully without it.
            });

    private final Handler currentlyPlayingHandler = new Handler(Looper.getMainLooper());
    private final Runnable currentlyPlayingPoller = new Runnable() {
        @Override
        public void run() {
            pollCurrentlyPlaying();
            // Without Spotify there is nothing to poll for; repeating would only re-write the
            // country code to Firestore every few seconds.
            if (SpotifyConfig.ENABLED) {
                currentlyPlayingHandler.postDelayed(this, CURRENTLY_PLAYING_POLL_INTERVAL_MS);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);

        requestNotificationPermissionIfNeeded();
        registerFcmToken();
        com.cynorra.tubespot.worker.DailyEngagementWorker.schedulePeriodicWork(this);
        com.cynorra.tubespot.worker.NewMessageWorker.schedulePeriodicWork(this);

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.nav_host_fragment), (v, insets) -> {
            androidx.core.graphics.Insets systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0); // Bottom is handled by BottomNav
            return insets;
        });

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            NavController navController = navHostFragment.getNavController();
            BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
            
            androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(bottomNav, (v, insets) -> {
                androidx.core.graphics.Insets systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
                v.setPadding(0, 0, 0, systemBars.bottom);
                return insets;
            });
            
            setupBottomNavWithAnimations(bottomNav, navController);
        }
    }

    private void setupBottomNavWithAnimations(BottomNavigationView bottomNav, NavController navController) {
        bottomNav.setOnItemSelectedListener(item -> {
            if (navController.getCurrentDestination() != null
                    && item.getItemId() == navController.getCurrentDestination().getId()) {
                return true;
            }

            int currentIndex = indexOf(navController.getCurrentDestination() != null
                    ? navController.getCurrentDestination().getId() : R.id.nav_feed);
            int targetIndex = indexOf(item.getItemId());
            boolean forward = targetIndex >= currentIndex;

            NavOptions navOptions = new NavOptions.Builder()
                    .setLaunchSingleTop(true)
                    .setRestoreState(true)
                    .setPopUpTo(navController.getGraph().getStartDestinationId(), false, true)
                    .setEnterAnim(forward ? R.anim.slide_in_right : R.anim.slide_in_left)
                    .setExitAnim(forward ? R.anim.slide_out_left : R.anim.slide_out_right)
                    .setPopEnterAnim(forward ? R.anim.slide_in_right : R.anim.slide_in_left)
                    .setPopExitAnim(forward ? R.anim.slide_out_left : R.anim.slide_out_right)
                    .build();

            try {
                navController.navigate(item.getItemId(), null, navOptions);
            } catch (IllegalArgumentException e) {
                return false;
            }
            return true;
        });

        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            boolean isTopLevelTab = false;
            for (int id : TAB_ORDER) {
                if (destination.getId() == id) {
                    bottomNav.getMenu().findItem(id).setChecked(true);
                    isTopLevelTab = true;
                    break;
                }
            }
            bottomNav.setVisibility(isTopLevelTab ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentlyPlayingHandler.post(currentlyPlayingPoller);
    }

    @Override
    protected void onPause() {
        super.onPause();
        currentlyPlayingHandler.removeCallbacks(currentlyPlayingPoller);
    }

    /**
     * Refreshes what the current user is listening to on Spotify right now, so the Feed's
     * "currently playing" badge and Match's same-song bonus have real data to work with.
     */
    private void pollCurrentlyPlaying() {
        FirebaseUser currentUser = FirebaseManager.getInstance().getAuth().getCurrentUser();
        if (currentUser == null) {
            return;
        }
        String userId = currentUser.getUid();
        syncCountryCode(userId);
        if (!SpotifyConfig.ENABLED) {
            return;
        }
        new SpotifyAuthRepository().ensureValidAccessToken(this, SpotifyConfig.CLIENT_ID,
                new SpotifyAuthRepository.TokenCallback() {
                    @Override
                    public void onSuccess(String accessToken) {
                        new SpotifyRepository().fetchAndSyncCurrentlyPlaying(accessToken, userId);
                    }

                    @Override
                    public void onError(String message) {
                        // Best-effort background sync; a stale/expired session here isn't user-facing.
                    }
                });
    }

    /**
     * onNewToken only fires when FCM rotates the token, so a user who signs in afterwards
     * (or on a fresh account) would never have one stored; fetch it explicitly.
     */
    private void registerFcmToken() {
        // Channel used by FCM for messages that arrive while the app is in the background.
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            android.app.NotificationManager manager = getSystemService(android.app.NotificationManager.class);
            if (manager != null && manager.getNotificationChannel("tubespot_messages") == null) {
                manager.createNotificationChannel(new android.app.NotificationChannel(
                        "tubespot_messages", getString(R.string.notification_channel_messages),
                        android.app.NotificationManager.IMPORTANCE_HIGH));
            }
        }
        FirebaseUser user = FirebaseManager.getInstance().getAuth().getCurrentUser();
        if (user == null) {
            return;
        }
        com.google.firebase.messaging.FirebaseMessaging.getInstance().getToken()
                .addOnSuccessListener(token -> {
                    java.util.Map<String, Object> update = new java.util.HashMap<>();
                    update.put("fcmToken", token);
                    FirebaseManager.getInstance().getDb().collection("users").document(user.getUid())
                            .set(update, com.google.firebase.firestore.SetOptions.merge());
                });
    }

    /** Stores the user's country so Match can restrict candidates to the same country pool. */
    private void syncCountryCode(String userId) {
        String countryCode = com.cynorra.tubespot.util.CountryUtil.getCountryCode(this);
        if (countryCode.isEmpty()) {
            return;
        }
        java.util.Map<String, Object> update = new java.util.HashMap<>();
        update.put("countryCode", countryCode);
        FirebaseManager.getInstance().getDb().collection("users").document(userId)
                .set(update, com.google.firebase.firestore.SetOptions.merge());
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private static int indexOf(int destinationId) {
        for (int i = 0; i < TAB_ORDER.length; i++) {
            if (TAB_ORDER[i] == destinationId) {
                return i;
            }
        }
        return 0;
    }
}
