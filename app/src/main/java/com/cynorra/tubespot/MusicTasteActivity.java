package com.cynorra.tubespot;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.data.remote.RetrofitClient;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Lets the user pick favourite artists (searched through Deezer's public catalog) and genres by
 * hand. It replaces the Spotify "top artists" import that match scoring used to rely on.
 */
public class MusicTasteActivity extends AppCompatActivity {

    /** Set when opened from the profile screen, which stays underneath and just needs a refresh. */
    public static final String EXTRA_FROM_PROFILE = "from_profile";

    private static final int MIN_ARTISTS = 3;
    private static final int MAX_ARTISTS = 20;
    private static final int MAX_GENRES = 8;
    private static final int SEARCH_LIMIT = 8;
    private static final long SEARCH_DEBOUNCE_MS = 400;

    /** Stored lowercase so they compare equal across users, like the genres Spotify used to give us. */
    private static final List<String> GENRES = Arrays.asList(
            "pop", "rock", "hip hop", "rap", "r&b", "electronic", "dance", "house", "techno",
            "indie", "alternative", "metal", "punk", "jazz", "blues", "classical", "soul",
            "reggae", "latin", "country", "folk", "k-pop", "turkish pop", "arabesque");

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Set<String> selectedArtists = new LinkedHashSet<>();
    private final Set<String> selectedGenres = new LinkedHashSet<>();

    private EditText etDisplayName;
    private LinearLayout llSearchResults;
    private TextView tvSelectedCount;
    private ChipGroup cgSelectedArtists;
    private ChipGroup cgGenres;
    private Button btnSave;

    private Call<JsonObject> pendingSearch;
    private Runnable pendingSearchRunnable;
    private boolean isNewProfile = true;

    /**
     * Sends a signed-in user to the main screen, or to this screen first when they have not
     * picked any artists yet. Falls back to the main screen if the profile cannot be read.
     */
    public static void continueFlow(Activity from) {
        FirebaseUser user = FirebaseManager.getInstance().getAuth().getCurrentUser();
        if (user == null) {
            open(from, AuthActivity.class);
            return;
        }
        FirebaseManager.getInstance().getDb().collection("users").document(user.getUid()).get()
                .addOnSuccessListener(doc -> {
                    List<?> artists = (List<?>) doc.get("topArtists");
                    boolean hasTaste = doc.exists() && artists != null && !artists.isEmpty();
                    open(from, hasTaste ? MainActivity.class : MusicTasteActivity.class);
                })
                .addOnFailureListener(e -> open(from, MainActivity.class));
    }

    private static void open(Activity from, Class<?> destination) {
        // Fresh task so a sign-in started from the profile doesn't leave a stale main screen behind.
        from.startActivity(new Intent(from, destination)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        from.finish();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music_taste);

        etDisplayName = findViewById(R.id.etDisplayName);
        EditText etArtistSearch = findViewById(R.id.etArtistSearch);
        llSearchResults = findViewById(R.id.llSearchResults);
        tvSelectedCount = findViewById(R.id.tvSelectedCount);
        cgSelectedArtists = findViewById(R.id.cgSelectedArtists);
        cgGenres = findViewById(R.id.cgGenres);
        btnSave = findViewById(R.id.btnSaveTaste);

        buildGenreChips();
        refreshSelectedArtists();
        loadExistingProfile();

        etArtistSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                scheduleSearch(s.toString().trim());
            }
        });

        btnSave.setOnClickListener(v -> save());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancelSearch();
    }

    private void loadExistingProfile() {
        FirebaseUser user = FirebaseManager.getInstance().getAuth().getCurrentUser();
        if (user == null) {
            return;
        }
        FirebaseManager.getInstance().getDb().collection("users").document(user.getUid()).get()
                .addOnSuccessListener(this::applyExistingProfile);
    }

    private void applyExistingProfile(DocumentSnapshot doc) {
        if (isFinishing()) {
            return;
        }
        if (!doc.exists()) {
            // Google accounts arrive with a name; use it as the starting point.
            FirebaseUser user = FirebaseManager.getInstance().getAuth().getCurrentUser();
            if (user != null && user.getDisplayName() != null && etDisplayName.getText().length() == 0) {
                etDisplayName.setText(user.getDisplayName());
            }
            return;
        }
        isNewProfile = false;
        String name = doc.getString("name");
        if (name != null && etDisplayName.getText().length() == 0) {
            etDisplayName.setText(name);
        }
        List<?> artists = (List<?>) doc.get("topArtists");
        if (artists != null) {
            for (Object artist : artists) {
                selectedArtists.add(String.valueOf(artist));
            }
        }
        List<?> genres = (List<?>) doc.get("topGenres");
        if (genres != null) {
            for (Object genre : genres) {
                selectedGenres.add(String.valueOf(genre));
            }
        }
        refreshSelectedArtists();
        for (int i = 0; i < cgGenres.getChildCount(); i++) {
            Chip chip = (Chip) cgGenres.getChildAt(i);
            chip.setChecked(selectedGenres.contains(String.valueOf(chip.getTag())));
        }
    }

    private void buildGenreChips() {
        for (String genre : GENRES) {
            Chip chip = new Chip(this);
            chip.setText(genre);
            chip.setTag(genre);
            chip.setCheckable(true);
            chip.setOnCheckedChangeListener((button, checked) -> {
                if (!checked) {
                    selectedGenres.remove(genre);
                } else if (!selectedGenres.contains(genre) && selectedGenres.size() >= MAX_GENRES) {
                    button.setChecked(false);
                } else {
                    selectedGenres.add(genre);
                }
            });
            cgGenres.addView(chip);
        }
    }

    private void scheduleSearch(String query) {
        cancelSearch();
        if (query.length() < 2) {
            llSearchResults.removeAllViews();
            return;
        }
        pendingSearchRunnable = () -> search(query);
        handler.postDelayed(pendingSearchRunnable, SEARCH_DEBOUNCE_MS);
    }

    private void cancelSearch() {
        if (pendingSearchRunnable != null) {
            handler.removeCallbacks(pendingSearchRunnable);
            pendingSearchRunnable = null;
        }
        if (pendingSearch != null) {
            pendingSearch.cancel();
            pendingSearch = null;
        }
    }

    private void search(String query) {
        pendingSearch = RetrofitClient.getDeezerApi().searchArtists(query, SEARCH_LIMIT);
        pendingSearch.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (isFinishing() || call.isCanceled()) {
                    return;
                }
                if (!response.isSuccessful() || response.body() == null || !response.body().has("data")) {
                    Toast.makeText(MusicTasteActivity.this, R.string.taste_search_failed, Toast.LENGTH_SHORT).show();
                    return;
                }
                showResults(response.body().getAsJsonArray("data"));
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                if (isFinishing() || call.isCanceled()) {
                    return;
                }
                Toast.makeText(MusicTasteActivity.this, R.string.taste_search_failed, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showResults(JsonArray data) {
        llSearchResults.removeAllViews();
        for (int i = 0; i < data.size(); i++) {
            JsonObject artist = data.get(i).getAsJsonObject();
            if (!artist.has("name") || artist.get("name").isJsonNull()) {
                continue;
            }
            String name = artist.get("name").getAsString();
            TextView row = new TextView(this);
            row.setText(name);
            row.setTextColor(getColor(R.color.white));
            row.setTextSize(16);
            int pad = (int) (12 * getResources().getDisplayMetrics().density);
            row.setPadding(pad, pad, pad, pad);
            row.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            row.setOnClickListener(v -> addArtist(name));
            llSearchResults.addView(row);
        }
    }

    private void addArtist(String name) {
        if (selectedArtists.size() >= MAX_ARTISTS) {
            return;
        }
        selectedArtists.add(name);
        refreshSelectedArtists();
    }

    private void refreshSelectedArtists() {
        cgSelectedArtists.removeAllViews();
        for (String name : selectedArtists) {
            Chip chip = new Chip(this);
            chip.setText(name);
            chip.setCloseIconVisible(true);
            chip.setOnCloseIconClickListener(v -> {
                selectedArtists.remove(name);
                refreshSelectedArtists();
            });
            cgSelectedArtists.addView(chip);
        }
        tvSelectedCount.setText(getString(R.string.taste_selected_count, selectedArtists.size(), MAX_ARTISTS));
    }

    private void save() {
        if (selectedArtists.size() < MIN_ARTISTS) {
            Toast.makeText(this, getString(R.string.taste_min_artists, MIN_ARTISTS), Toast.LENGTH_SHORT).show();
            return;
        }
        FirebaseUser user = FirebaseManager.getInstance().getAuth().getCurrentUser();
        if (user == null) {
            open(this, AuthActivity.class);
            return;
        }

        String name = etDisplayName.getText().toString().trim();
        Map<String, Object> data = new HashMap<>();
        if (!name.isEmpty()) {
            data.put("name", name);
        } else if (isNewProfile) {
            String googleName = user.getDisplayName();
            data.put("name", googleName != null ? googleName : getString(R.string.default_user_name));
        }
        data.put("topArtists", new ArrayList<>(selectedArtists));
        data.put("topGenres", new ArrayList<>(selectedGenres));
        // Match scoring skips users whose track list is null, so keep it present even though
        // tracks are no longer collected.
        data.put("topTracks", new ArrayList<String>());
        if (isNewProfile) {
            data.put("photoUrl", user.getPhotoUrl() != null ? user.getPhotoUrl().toString() : "");
            data.put("role", "Listener");
            data.put("instrument", "Yok");
        }

        btnSave.setEnabled(false);
        FirebaseManager.getInstance().getDb().collection("users").document(user.getUid())
                .set(data, SetOptions.merge())
                .addOnSuccessListener(v -> {
                    if (isNewProfile) {
                        com.cynorra.tubespot.util.AnalyticsUtil.logEvent(this,
                                com.cynorra.tubespot.util.AnalyticsUtil.EVENT_PROFILE_COMPLETED);
                    }
                    if (getIntent().getBooleanExtra(EXTRA_FROM_PROFILE, false)) {
                        finish();
                    } else {
                        open(this, MainActivity.class);
                    }
                })
                .addOnFailureListener(e -> {
                    btnSave.setEnabled(true);
                    Toast.makeText(this, getString(R.string.error_sync_failed, e.getMessage()), Toast.LENGTH_LONG).show();
                });
    }
}
