package com.cynorra.tubespot.presentation.match;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.cynorra.tubespot.domain.model.Match;

import java.util.List;

public class MatchViewModel extends ViewModel {
    private MutableLiveData<List<Match>> matchesLiveData = new MutableLiveData<>();
    private MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public LiveData<List<Match>> getMatchesLiveData() {
        return matchesLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public void loadMatches() {
        String currentUserId = com.cynorra.tubespot.data.remote.FirebaseManager.getInstance().getAuth().getCurrentUser() != null 
                ? com.cynorra.tubespot.data.remote.FirebaseManager.getInstance().getAuth().getCurrentUser().getUid() : "";
        
        com.cynorra.tubespot.data.remote.FirebaseManager.getInstance().getDb().collection("users")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    com.cynorra.tubespot.domain.model.User currentUser = null;
                    List<com.cynorra.tubespot.domain.model.User> others = new java.util.ArrayList<>();
                    
                    // First find current user and map others
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                        String name = doc.getString("name");
                        String photoUrl = doc.getString("photoUrl");
                        String role = doc.getString("role");
                        String instrument = doc.getString("instrument");
                        List<String> topArtists = (List<String>) doc.get("topArtists");
                        List<String> topTracks = (List<String>) doc.get("topTracks");
                        String currentlyPlaying = doc.getString("currentlyPlaying");
                        
                        com.cynorra.tubespot.domain.model.User u = new com.cynorra.tubespot.domain.model.User(
                                doc.getId(), name, photoUrl, role, instrument, topArtists, topTracks);
                        u.setCurrentlyPlaying(currentlyPlaying != null ? currentlyPlaying : "");

                        if (doc.getId().equals(currentUserId)) {
                            currentUser = u;
                        } else {
                            others.add(u);
                        }
                    }

                    if (currentUser == null) return;
                    
                    // Perform matching
                    List<Match> matchList = new java.util.ArrayList<>();
                    com.cynorra.tubespot.domain.usecase.CalculateMatchScoreUseCase useCase = new com.cynorra.tubespot.domain.usecase.CalculateMatchScoreUseCase();
                    
                    for (com.cynorra.tubespot.domain.model.User other : others) {
                        float score = useCase.execute(currentUser, other);
                        
                        // Same song bonus!
                        boolean sameSong = !currentUser.getCurrentlyPlaying().isEmpty() && 
                                           currentUser.getCurrentlyPlaying().equals(other.getCurrentlyPlaying());
                        if (sameSong) {
                            score = 1.0f;
                        }
                        
                        if (score > 0) {
                            Match match = new Match(
                                    other.getId(),
                                    other,
                                    (int)(score * 100),
                                    sameSong ? "Şu an aynı şarkıyı dinliyorsunuz!" : "Son mesaj..."
                            );
                            matchList.add(match);
                        }
                    }
                    
                    // Sort descending
                    java.util.Collections.sort(matchList, (m1, m2) -> Integer.compare(m2.getMatchScorePercentage(), m1.getMatchScorePercentage()));
                    
                    matchesLiveData.setValue(matchList);
                })
                .addOnFailureListener(e -> errorLiveData.setValue(e.getMessage()));
    }
}
