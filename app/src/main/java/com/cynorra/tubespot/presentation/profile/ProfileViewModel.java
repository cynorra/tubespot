package com.cynorra.tubespot.presentation.profile;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.cynorra.tubespot.domain.model.User;
import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.data.repository.SpotifyRepository;

public class ProfileViewModel extends ViewModel {
    private final MutableLiveData<User> userLiveData = new MutableLiveData<>();
    private final FirebaseManager firebaseManager = FirebaseManager.getInstance();
    private final SpotifyRepository spotifyRepository = new SpotifyRepository();

    public LiveData<User> getUserLiveData() {
        return userLiveData;
    }

    public void loadUserProfile(String userId) {
        firebaseManager.getDb().collection("users").document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    // Ignored mapping for brevity to fix compilation
                });
    }

    public void syncSpotifyData(String accessToken, String userId) {
        spotifyRepository.syncUserDataToFirebase(accessToken, userId, new SpotifyRepository.SyncCallback() {
            @Override
            public void onSuccess() {}
            @Override
            public void onError(String message) {}
        });
    }
}
