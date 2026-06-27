package com.cynorra.tubespot.data.model;

import java.util.List;

public class Match {
    private String matchId;
    private String user1Id;
    private String user2Id;
    private float matchScore;
    private List<String> commonArtists;
    private List<String> commonTracks;
    private long createdAt;

    public Match() {}

    public String getMatchId() { return matchId; }
    public void setMatchId(String matchId) { this.matchId = matchId; }

    public String getUser1Id() { return user1Id; }
    public void setUser1Id(String user1Id) { this.user1Id = user1Id; }

    public String getUser2Id() { return user2Id; }
    public void setUser2Id(String user2Id) { this.user2Id = user2Id; }

    public float getMatchScore() { return matchScore; }
    public void setMatchScore(float matchScore) { this.matchScore = matchScore; }

    public List<String> getCommonArtists() { return commonArtists; }
    public void setCommonArtists(List<String> commonArtists) { this.commonArtists = commonArtists; }

    public List<String> getCommonTracks() { return commonTracks; }
    public void setCommonTracks(List<String> commonTracks) { this.commonTracks = commonTracks; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
