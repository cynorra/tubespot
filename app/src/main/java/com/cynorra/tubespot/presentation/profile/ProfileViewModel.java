package com.cynorra.tubespot.presentation.profile;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.cynorra.tubespot.R;
import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.data.remote.SpotifyConfig;
import com.cynorra.tubespot.data.repository.SpotifyRepository;
import com.cynorra.tubespot.domain.model.User;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.List;

public class ProfileViewModel extends AndroidViewModel {
    private final MutableLiveData<User> userLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    private final FirebaseManager firebaseManager = FirebaseManager.getInstance();
    private final SpotifyRepository spotifyRepository = new SpotifyRepository();

    public ProfileViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<User> getUserLiveData() {
        return userLiveData;
    }

    public LiveData<Boolean> getLoadingLiveData() {
        return loadingLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public void loadUserProfile(String userId) {
        loadingLiveData.setValue(true);
        firebaseManager.getDb().collection("users").document(userId)
                .get()
                .addOnSuccessListener(this::onProfileLoaded)
                .addOnFailureListener(e -> {
                    loadingLiveData.setValue(false);
                    errorLiveData.setValue(e.getMessage());
                });
    }

    private void onProfileLoaded(DocumentSnapshot documentSnapshot) {
        loadingLiveData.setValue(false);
        if (!documentSnapshot.exists()) {
            errorLiveData.setValue(getApplication().getString(R.string.error_profile_not_found));
            return;
        }
        String name = documentSnapshot.getString("name");
        String photoUrl = documentSnapshot.getString("photoUrl");
        String role = documentSnapshot.getString("role");
        String instrument = documentSnapshot.getString("instrument");
        @SuppressWarnings("unchecked")
        List<String> topArtists = (List<String>) documentSnapshot.get("topArtists");
        @SuppressWarnings("unchecked")
        List<String> topTracks = (List<String>) documentSnapshot.get("topTracks");
        // Spotify-era leftovers: only trust these while the Spotify integration is on.
        String currentlyPlaying = SpotifyConfig.ENABLED ? documentSnapshot.getString("currentlyPlaying") : null;
        String currentlyPlayingUrl = SpotifyConfig.ENABLED ? documentSnapshot.getString("currentlyPlayingUrl") : null;

        String instagramHandle = documentSnapshot.getString("instagramHandle");
        String tiktokHandle = documentSnapshot.getString("tiktokHandle");
        Boolean isAdmin = documentSnapshot.getBoolean("isAdmin");
        Long pts = documentSnapshot.getLong("points");

        User user = new User(documentSnapshot.getId(), name, photoUrl, role, instrument, topArtists, topTracks);
        user.setCurrentlyPlaying(currentlyPlaying != null ? currentlyPlaying : "");
        user.setCurrentlyPlayingUrl(currentlyPlayingUrl != null ? currentlyPlayingUrl : "");
        user.setInstagramHandle(instagramHandle != null ? instagramHandle : "");
        user.setTiktokHandle(tiktokHandle != null ? tiktokHandle : "");
        user.setAdmin(isAdmin != null && isAdmin);
        user.setPoints(pts != null ? pts.intValue() : 100);
        userLiveData.setValue(user);
    }

    public void syncSpotifyData(String accessToken, String userId) {
        spotifyRepository.syncUserDataToFirebase(accessToken, userId, new SpotifyRepository.SyncCallback() {
            @Override
            public void onSuccess() {
                loadUserProfile(userId);
            }

            @Override
            public void onError(String message) {
                errorLiveData.setValue(message);
            }
        });
    }

    public void updateInstagramHandle(String userId, String handle) {
        firebaseManager.getDb().collection("users").document(userId)
                .update("instagramHandle", handle)
                .addOnSuccessListener(aVoid -> {
                    User current = userLiveData.getValue();
                    if (current != null) {
                        current.setInstagramHandle(handle);
                        userLiveData.setValue(current);
                    }
                })
                .addOnFailureListener(e -> errorLiveData.setValue(e.getMessage()));
    }

    public void updateTiktokHandle(String userId, String handle) {
        firebaseManager.getDb().collection("users").document(userId)
                .update("tiktokHandle", handle)
                .addOnSuccessListener(aVoid -> {
                    User current = userLiveData.getValue();
                    if (current != null) {
                        current.setTiktokHandle(handle);
                        userLiveData.setValue(current);
                    }
                })
                .addOnFailureListener(e -> errorLiveData.setValue(e.getMessage()));
    }
}
