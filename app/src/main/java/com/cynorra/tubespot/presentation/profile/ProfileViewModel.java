package com.cynorra.tubespot.presentation.profile;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.cynorra.tubespot.R;
import com.cynorra.tubespot.data.remote.FirebaseManager;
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
        String currentlyPlaying = documentSnapshot.getString("currentlyPlaying");
        String currentlyPlayingUrl = documentSnapshot.getString("currentlyPlayingUrl");

        User user = new User(documentSnapshot.getId(), name, photoUrl, role, instrument, topArtists, topTracks);
        user.setCurrentlyPlaying(currentlyPlaying != null ? currentlyPlaying : "");
        user.setCurrentlyPlayingUrl(currentlyPlayingUrl != null ? currentlyPlayingUrl : "");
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
}
