package com.cynorra.tubespot.data.repository;

import androidx.core.util.Consumer;

import com.cynorra.tubespot.domain.model.Concert;
import com.cynorra.tubespot.domain.model.Message;
import com.cynorra.tubespot.domain.model.User;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirebaseRepository {

    /** Bounds unfiltered collection reads so a single screen load can't scan the whole table. */
    private static final long DEFAULT_QUERY_LIMIT = 100;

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
                .limit(DEFAULT_QUERY_LIMIT)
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
        com.google.firebase.auth.FirebaseUser currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
        String currentUserId = currentUser != null ? currentUser.getUid() : "";
        db.collection("users")
                .limit(DEFAULT_QUERY_LIMIT)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<User> list = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            if (document.getId().equals(currentUserId)) {
                                continue;
                            }
                            try {
                                String id = document.getId();
                                String name = document.getString("name");
                                if (name == null || name.trim().isEmpty()) {
                                    continue; // half-created profile (no name yet)
                                }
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

    public interface MessagesListener {
        void onMessagesChanged(List<Message> messages);

        void onError(Exception error);
    }

    /** Real-time listener for a chat's messages, oldest first. Caller must remove() it when done. */
    public ListenerRegistration listenMessages(String chatId, MessagesListener listener) {
        if (db == null) {
            listener.onMessagesChanged(new ArrayList<>());
            return null;
        }
        return db.collection("chats").document(chatId).collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        listener.onError(error);
                        return;
                    }
                    List<Message> messages = new ArrayList<>();
                    if (snapshots != null) {
                        for (QueryDocumentSnapshot doc : snapshots) {
                            Message message = doc.toObject(Message.class);
                            message.setId(doc.getId());
                            messages.add(message);
                        }
                    }
                    listener.onMessagesChanged(messages);
                });
    }

    public void sendMessage(String chatId, String currentUserId, String otherUserId, String text, Consumer<Exception> onError) {
        if (db == null) {
            return;
        }
        Map<String, Object> chatUpdate = new HashMap<>();
        chatUpdate.put("participants", Arrays.asList(currentUserId, otherUserId));
        chatUpdate.put("lastMessage", text);
        chatUpdate.put("updatedAt", FieldValue.serverTimestamp());

        Map<String, Object> messageDoc = new HashMap<>();
        messageDoc.put("senderId", currentUserId);
        messageDoc.put("text", text);
        messageDoc.put("createdAt", FieldValue.serverTimestamp());

        db.collection("chats").document(chatId)
                .set(chatUpdate, SetOptions.merge())
                .addOnSuccessListener(unused -> db.collection("chats").document(chatId)
                        .collection("messages")
                        .add(messageDoc)
                        .addOnFailureListener(e -> {
                            if (onError != null) onError.accept(e);
                        }))
                .addOnFailureListener(e -> {
                    if (onError != null) onError.accept(e);
                });
    }
}
