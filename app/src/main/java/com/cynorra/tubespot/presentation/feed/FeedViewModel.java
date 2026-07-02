package com.cynorra.tubespot.presentation.feed;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.cynorra.tubespot.domain.model.User;

import java.util.List;

public class FeedViewModel extends ViewModel {
    private MutableLiveData<List<User>> usersLiveData = new MutableLiveData<>();

    public LiveData<List<User>> getUsersLiveData() {
        return usersLiveData;
    }

    public void loadUsers() {
        String currentUserId = com.cynorra.tubespot.data.remote.FirebaseManager.getInstance().getAuth().getCurrentUser() != null 
                ? com.cynorra.tubespot.data.remote.FirebaseManager.getInstance().getAuth().getCurrentUser().getUid() : "";
        
        com.cynorra.tubespot.data.remote.FirebaseManager.getInstance().getDb().collection("users")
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
                            
                            userList.add(new User(doc.getId(), name, photoUrl, role, instrument, topArtists, topTracks));
                        }
                    }
                    usersLiveData.setValue(userList);
                });
    }
}
