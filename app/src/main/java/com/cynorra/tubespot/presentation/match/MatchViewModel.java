package com.cynorra.tubespot.presentation.match;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.domain.model.Match;
import com.cynorra.tubespot.domain.model.User;
import com.cynorra.tubespot.domain.usecase.CalculateMatchScoreUseCase;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MatchViewModel extends ViewModel {

    /** Candidate pool size for a single matching pass; keeps the read bounded and cheap. */
    private static final long MAX_CANDIDATES = 100;

    private final MutableLiveData<List<Match>> matchesLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    private final CalculateMatchScoreUseCase calculateMatchScoreUseCase = new CalculateMatchScoreUseCase();

    public LiveData<List<Match>> getMatchesLiveData() {
        return matchesLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public void loadMatches() {
        com.google.firebase.auth.FirebaseUser firebaseUser = FirebaseManager.getInstance().getAuth().getCurrentUser();
        if (firebaseUser == null) {
            errorLiveData.setValue("Oturum bulunamadı.");
            return;
        }
        String currentUserId = firebaseUser.getUid();
        FirebaseFirestore db = FirebaseManager.getInstance().getDb();

        db.collection("users").document(currentUserId).get()
                .addOnSuccessListener(currentDoc -> {
                    if (!currentDoc.exists()) {
                        errorLiveData.setValue("Kullanıcı profili bulunamadı.");
                        return;
                    }
                    User currentUser = mapUser(currentDoc);

                    db.collection("users").limit(MAX_CANDIDATES).get()
                            .addOnSuccessListener(queryDocumentSnapshots -> {
                                List<User> others = new ArrayList<>();
                                for (DocumentSnapshot doc : queryDocumentSnapshots) {
                                    if (!doc.getId().equals(currentUserId)) {
                                        others.add(mapUser(doc));
                                    }
                                }
                                matchesLiveData.setValue(buildMatches(currentUser, others));
                            })
                            .addOnFailureListener(e -> errorLiveData.setValue(e.getMessage()));
                })
                .addOnFailureListener(e -> errorLiveData.setValue(e.getMessage()));
    }

    private List<Match> buildMatches(User currentUser, List<User> others) {
        List<Match> matchList = new ArrayList<>();
        for (User other : others) {
            float score = calculateMatchScoreUseCase.execute(currentUser, other);

            boolean sameSong = currentUser.getCurrentlyPlaying() != null
                    && !currentUser.getCurrentlyPlaying().isEmpty()
                    && currentUser.getCurrentlyPlaying().equals(other.getCurrentlyPlaying());
            if (sameSong) {
                score = 1.0f;
            }

            if (score > 0) {
                matchList.add(new Match(
                        other.getId(),
                        other,
                        (int) (score * 100),
                        sameSong ? "Şu an aynı şarkıyı dinliyorsunuz!" : "Son mesaj..."
                ));
            }
        }
        Collections.sort(matchList, (m1, m2) -> Integer.compare(m2.getMatchScorePercentage(), m1.getMatchScorePercentage()));
        return matchList;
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
        String currentlyPlaying = doc.getString("currentlyPlaying");

        User user = new User(doc.getId(), name, photoUrl, role, instrument, topArtists, topTracks);
        user.setCurrentlyPlaying(currentlyPlaying != null ? currentlyPlaying : "");
        return user;
    }
}
