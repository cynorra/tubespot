package com.cynorra.tubespot.presentation.profile;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.cynorra.tubespot.data.model.User;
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
                    User user = documentSnapshot.toObject(User.class);
                    userLiveData.setValue(user);
                });
    }

    public void syncSpotifyData(String accessToken, String userId) {
        spotifyRepository.syncSpotifyDataToFirebase(accessToken, userId);
    }
}
