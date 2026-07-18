package com.cynorra.tubespot;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    // Bottom nav tab order, used to decide slide direction between tabs.
    private static final int[] TAB_ORDER = {
            R.id.nav_feed, R.id.nav_match, R.id.nav_concert, R.id.nav_collab, R.id.nav_profile
    };

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                // No-op either way: push is a nice-to-have, the app works fully without it.
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);

        requestNotificationPermissionIfNeeded();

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
