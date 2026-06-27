package com.cynorra.tubespot.presentation.feed;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.cynorra.tubespot.data.model.User;
import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class FeedViewModel extends ViewModel {
    private final MutableLiveData<List<User>> usersLiveData = new MutableLiveData<>();
    private final FirebaseManager firebaseManager = FirebaseManager.getInstance();

    public LiveData<List<User>> getUsersLiveData() {
        return usersLiveData;
    }

    public void loadUsers() {
        firebaseManager.getDb().collection("users")
                .limit(20)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<User> userList = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        User user = doc.toObject(User.class);
                        if (user != null) {
                            userList.add(user);
                        }
                    }
                    usersLiveData.setValue(userList);
                })
                .addOnFailureListener(e -> {
                    // Handle error (e.g. log or show message)
                });
    }
}
