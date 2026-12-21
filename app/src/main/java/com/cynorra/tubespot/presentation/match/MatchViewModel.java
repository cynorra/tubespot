package com.cynorra.tubespot.presentation.match;

import android.app.Application;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.cynorra.tubespot.R;
import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.data.remote.SpotifyConfig;
import com.cynorra.tubespot.domain.model.Match;
import com.cynorra.tubespot.domain.model.User;
import com.cynorra.tubespot.domain.usecase.CalculateMatchScoreUseCase;
import com.cynorra.tubespot.util.AnalyticsUtil;
import com.cynorra.tubespot.util.CountryUtil;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MatchViewModel extends AndroidViewModel {

    /** Candidate pool size for a single matching pass; keeps the read bounded and cheap. */
    private static final long MAX_CANDIDATES = 100;

    private final MutableLiveData<List<MatchListItem>> matchesLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    private final CalculateMatchScoreUseCase calculateMatchScoreUseCase = new CalculateMatchScoreUseCase();

    public MatchViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<MatchListItem>> getMatchesLiveData() {
        return matchesLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public void loadMatches() {
        com.google.firebase.auth.FirebaseUser firebaseUser = FirebaseManager.getInstance().getAuth().getCurrentUser();
        if (firebaseUser == null) {
            errorLiveData.setValue(getApplication().getString(R.string.error_session_not_found));
            return;
        }
        String currentUserId = firebaseUser.getUid();
        FirebaseFirestore db = FirebaseManager.getInstance().getDb();

        db.collection("users").document(currentUserId).get()
                .addOnSuccessListener(currentDoc -> {
                    if (!currentDoc.exists()) {
                        errorLiveData.setValue(getApplication().getString(R.string.error_user_profile_not_found));
                        return;
                    }
                    User currentUser = mapUser(currentDoc);

                    // Candidates come from the user's own country pool, so a flood of users from
                    // another market can't crowd out local matches within the candidate cap.
                    String countryCode = currentDoc.getString("countryCode");
                    if (countryCode == null || countryCode.isEmpty()) {
                        countryCode = CountryUtil.getCountryCode(getApplication());
                    }
                    final String resolvedCountry = countryCode != null ? countryCode : "";
                    Query candidates = db.collection("users");
                    if (!resolvedCountry.isEmpty()) {
                        candidates = candidates.whereEqualTo("countryCode", resolvedCountry);
                    }
                    candidates.limit(MAX_CANDIDATES).get()
                            .addOnSuccessListener(queryDocumentSnapshots -> {
                                List<User> others = new ArrayList<>();
                                for (DocumentSnapshot doc : queryDocumentSnapshots) {
                                    String otherName = doc.getString("name");
                                    boolean hasProfile = otherName != null && !otherName.trim().isEmpty();
                                    if (hasProfile && !doc.getId().equals(currentUserId)) {
                                        others.add(mapUser(doc));
                                    }
                                }
                                if (others.size() < 3 && !resolvedCountry.isEmpty()) {
                                    // Global fallback so new markets never see an empty Match screen
                                    db.collection("users").limit(MAX_CANDIDATES).get()
                                            .addOnSuccessListener(globalSnap -> {
                                                List<User> globalOthers = new ArrayList<>();
                                                for (DocumentSnapshot doc : globalSnap) {
                                                    String otherName = doc.getString("name");
                                                    boolean hasProfile = otherName != null && !otherName.trim().isEmpty();
                                                    if (hasProfile && !doc.getId().equals(currentUserId)) {
                                                        globalOthers.add(mapUser(doc));
                                                    }
                                                }
                                                deliverMatches(currentUser, globalOthers);
                                            })
                                            .addOnFailureListener(e -> deliverMatches(currentUser, others));
                                } else {
                                    deliverMatches(currentUser, others);
                                }
                            })
                            .addOnFailureListener(e -> errorLiveData.setValue(e.getMessage()));
                })
                .addOnFailureListener(e -> errorLiveData.setValue(e.getMessage()));
    }

    private void deliverMatches(User currentUser, List<User> others) {
        List<MatchListItem> matches = buildMatches(currentUser, others);
        boolean hasMatch = false;
        for (MatchListItem item : matches) {
            if (item.getType() == MatchListItem.Type.MATCH) {
                hasMatch = true;
                break;
            }
        }
        if (hasMatch) {
            Bundle params = new Bundle();
            params.putInt("match_count", matches.size());
            AnalyticsUtil.logEvent(getApplication(), AnalyticsUtil.EVENT_MATCH_FOUND, params);
        }
        matchesLiveData.setValue(matches);
    }

    /**
     * Splits candidates into two dedicated sections instead of one flat ranked list: people
     * currently playing the exact same track, and people who share top genres (falling back to
     * the general artist/track score while a user's genre data hasn't synced yet).
     */
    private List<MatchListItem> buildMatches(User currentUser, List<User> others) {
        List<Match> sameSongMatches = new ArrayList<>();
        List<Match> genreMatches = new ArrayList<>();

        for (User other : others) {
            if (com.cynorra.tubespot.util.ModerationUtil.isBlocked(other.getId())) {
                continue;
            }
            float score = calculateMatchScoreUseCase.execute(currentUser, other);

            boolean sameSong = currentUser.getCurrentlyPlaying() != null
                    && !currentUser.getCurrentlyPlaying().isEmpty()
                    && currentUser.getCurrentlyPlaying().equals(other.getCurrentlyPlaying());

            if (sameSong) {
                sameSongMatches.add(new Match(other.getId(), other, 100,
                        getApplication().getString(R.string.currently_playing_same)));
                continue;
            }

            String commonGenre = calculateMatchScoreUseCase.findTopCommonGenre(currentUser, other);
            if (commonGenre != null) {
                genreMatches.add(new Match(other.getId(), other, (int) (score * 100),
                        getApplication().getString(R.string.match_reason_similar_genre, commonGenre)));
            } else if (score > 0) {
                genreMatches.add(new Match(other.getId(), other, (int) (score * 100),
                        getApplication().getString(R.string.last_message)));
            }
        }

        Collections.sort(sameSongMatches, (m1, m2) -> Integer.compare(m2.getMatchScorePercentage(), m1.getMatchScorePercentage()));
        Collections.sort(genreMatches, (m1, m2) -> Integer.compare(m2.getMatchScorePercentage(), m1.getMatchScorePercentage()));

        List<MatchListItem> items = new ArrayList<>();
        if (!sameSongMatches.isEmpty()) {
            items.add(MatchListItem.header(getApplication().getString(R.string.match_section_same_song)));
            for (Match match : sameSongMatches) {
                items.add(MatchListItem.match(match));
            }
        }

        if (!genreMatches.isEmpty()) {
            // Highlight top match as "Music Twin of the Week" if score >= 70%
            Match topMatch = genreMatches.get(0);
            if (topMatch.getMatchScorePercentage() >= 70) {
                items.add(MatchListItem.header(getApplication().getString(R.string.match_section_music_twin)));
                items.add(MatchListItem.match(topMatch));
                genreMatches.remove(0);
            }
            if (!genreMatches.isEmpty()) {
                items.add(MatchListItem.header(getApplication().getString(R.string.match_section_similar_genre)));
                for (Match match : genreMatches) {
                    items.add(MatchListItem.match(match));
                }
            }
        }
        return items;
    }

    private static User mapUser(DocumentSnapshot doc) {
        String name = doc.getString("name");
        String photoUrl = doc.getString("photoUrl");
        String role = doc.getString("role");
        String instrument = doc.getString("instrument");
        @SuppressWarnings("unchecked")
        List<String> topArtists = (List<String>) doc.get("topArtists");
        @SuppressWarnings("unchecked")
        List<String> topTracks = (List<String>) doc.get("topTracks");
        @SuppressWarnings("unchecked")
        List<String> topGenres = (List<String>) doc.get("topGenres");
        // Spotify-era leftovers: only trust these while the Spotify integration is on.
        String currentlyPlaying = SpotifyConfig.ENABLED ? doc.getString("currentlyPlaying") : null;
        String currentlyPlayingUrl = SpotifyConfig.ENABLED ? doc.getString("currentlyPlayingUrl") : null;
        String instagramHandle = doc.getString("instagramHandle");
        String tiktokHandle = doc.getString("tiktokHandle");

        User user = new User(doc.getId(), name, photoUrl, role, instrument, topArtists, topTracks);
        user.setCurrentlyPlaying(currentlyPlaying != null ? currentlyPlaying : "");
        user.setCurrentlyPlayingUrl(currentlyPlayingUrl != null ? currentlyPlayingUrl : "");
        user.setInstagramHandle(instagramHandle != null ? instagramHandle : "");
        user.setTiktokHandle(tiktokHandle != null ? tiktokHandle : "");
        user.setTopGenres(topGenres);
        return user;
    }
}
