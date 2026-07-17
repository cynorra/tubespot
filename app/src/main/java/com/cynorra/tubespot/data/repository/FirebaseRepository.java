package com.cynorra.tubespot.data.repository;

import androidx.core.util.Consumer;
import com.cynorra.tubespot.domain.model.Concert;
import com.cynorra.tubespot.domain.model.User;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class FirebaseRepository {
    private FirebaseFirestore db;

    public FirebaseRepository() {
        try {
            db = FirebaseFirestore.getInstance();
        } catch (Exception e) {
            db = null; // For tests or if not initialized
        }
    }

    public void fetchConcerts(Consumer<List<Concert>> onSuccess, Consumer<Exception> onError) {
        if (db == null) {
            onSuccess.accept(new ArrayList<>());
            return;
        }
        db.collection("concerts")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Concert> list = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            try {
                                String id = document.getId();
                                String name = document.getString("name");
                                String artistName = document.getString("artistName");
                                String venue = document.getString("venue");
                                String date = document.getString("date");
                                String imageUrl = document.getString("imageUrl");
                                list.add(new Concert(id, name, artistName, venue, date, imageUrl));
                            } catch (Exception ignored) { }
                        }
                        onSuccess.accept(list);
                    } else {
                        if (onError != null) onError.accept(task.getException());
                    }
                });
    }

    public void fetchCollabs(Consumer<List<User>> onSuccess, Consumer<Exception> onError) {
        if (db == null) {
            onSuccess.accept(new ArrayList<>());
            return;
        }
        db.collection("users")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<User> list = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            try {
                                String id = document.getId();
                                String name = document.getString("name");
                                String photoUrl = document.getString("photoUrl");
                                String role = document.getString("role");
                                String instrument = document.getString("instrument");
                                List<String> topArtists = (List<String>) document.get("topArtists");
                                List<String> topTracks = (List<String>) document.get("topTracks");
                                list.add(new User(id, name, photoUrl, role, instrument, topArtists, topTracks));
                            } catch (Exception ignored) { }
                        }
                        onSuccess.accept(list);
                    } else {
                        if (onError != null) onError.accept(task.getException());
                    }
                });
    }
}
