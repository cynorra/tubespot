package com.cynorra.tubespot.data.model;

import java.util.List;

public class User {
    private String spotifyId;
    private String displayName;
    private String photoUrl;
    private List<String> topArtists;
    private List<String> topTracks;
    private String currentlyPlaying;
    private String role;
    private String instrument;
    private List<String> genre;
    private boolean collabOpen;
    private long createdAt;
    private long lastSeen;

    public User() {}

    public String getSpotifyId() { return spotifyId; }
    public void setSpotifyId(String spotifyId) { this.spotifyId = spotifyId; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public List<String> getTopArtists() { return topArtists; }
    public void setTopArtists(List<String> topArtists) { this.topArtists = topArtists; }

    public List<String> getTopTracks() { return topTracks; }
    public void setTopTracks(List<String> topTracks) { this.topTracks = topTracks; }

    public String getCurrentlyPlaying() { return currentlyPlaying; }
    public void setCurrentlyPlaying(String currentlyPlaying) { this.currentlyPlaying = currentlyPlaying; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getInstrument() { return instrument; }
    public void setInstrument(String instrument) { this.instrument = instrument; }

    public List<String> getGenre() { return genre; }
    public void setGenre(List<String> genre) { this.genre = genre; }

    public boolean isCollabOpen() { return collabOpen; }
    public void setCollabOpen(boolean collabOpen) { this.collabOpen = collabOpen; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getLastSeen() { return lastSeen; }
    public void setLastSeen(long lastSeen) { this.lastSeen = lastSeen; }
}
