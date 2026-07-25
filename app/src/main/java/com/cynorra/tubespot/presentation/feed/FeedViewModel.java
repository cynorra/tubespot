package com.cynorra.tubespot.presentation.feed;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.cynorra.tubespot.domain.model.User;

import java.util.List;

public class FeedViewModel extends ViewModel {
    private MutableLiveData<List<User>> usersLiveData = new MutableLiveData<>();
    private MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>();
    private MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public LiveData<List<User>> getUsersLiveData() {
        return usersLiveData;
    }

    public LiveData<Boolean> getLoadingLiveData() {
        return loadingLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public void loadUsers() {
        String currentUserId = com.cynorra.tubespot.data.remote.FirebaseManager.getInstance().getAuth().getCurrentUser() != null
                ? com.cynorra.tubespot.data.remote.FirebaseManager.getInstance().getAuth().getCurrentUser().getUid() : "";

        loadingLiveData.setValue(true);
        com.cynorra.tubespot.data.remote.FirebaseManager.getInstance().getDb().collection("users")
                .limit(100)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<User> userList = new java.util.ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                        if (!doc.getId().equals(currentUserId)) {
                            String name = doc.getString("name");
                            String photoUrl = doc.getString("photoUrl");
                            String role = doc.getString("role");
                            String instrument = doc.getString("instrument");
                            List<String> topArtists = (List<String>) doc.get("topArtists");
                            List<String> topTracks = (List<String>) doc.get("topTracks");
                            String currentlyPlaying = doc.getString("currentlyPlaying");
                            String currentlyPlayingUrl = doc.getString("currentlyPlayingUrl");

                            User user = new User(doc.getId(), name, photoUrl, role, instrument, topArtists, topTracks);
                            user.setCurrentlyPlaying(currentlyPlaying != null ? currentlyPlaying : "");
                            user.setCurrentlyPlayingUrl(currentlyPlayingUrl != null ? currentlyPlayingUrl : "");
                            userList.add(user);
                        }
                    }
                    loadingLiveData.setValue(false);
                    usersLiveData.setValue(userList);
                })
                .addOnFailureListener(e -> {
                    loadingLiveData.setValue(false);
                    errorLiveData.setValue(e.getMessage());
                });
    }
}
