package com.cynorra.tubespot.domain.usecase;

import com.cynorra.tubespot.domain.model.User;

public class CalculateMatchScoreUseCase {

    public float execute(User currentUser, User otherUser) {
        if (currentUser == null || otherUser == null) return 0f;
        if (currentUser.getTopArtists() == null || otherUser.getTopArtists() == null) return 0f;
        if (currentUser.getTopTracks() == null || otherUser.getTopTracks() == null) return 0f;

        int commonArtists = 0;
        int commonTracks = 0;

        for (String artist : currentUser.getTopArtists()) {
            if (otherUser.getTopArtists().contains(artist)) {
                commonArtists++;
            }
        }

        for (String track : currentUser.getTopTracks()) {
            if (otherUser.getTopTracks().contains(track)) {
                commonTracks++;
            }
        }

        // Artist ağırlığı daha yüksek
        float score = (commonArtists * 2f + commonTracks * 1f) / 30f;
        return Math.min(score, 1.0f); // max 1.0
    }
}
