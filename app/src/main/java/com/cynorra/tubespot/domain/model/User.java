package com.cynorra.tubespot.domain.model;

import java.util.List;

public class User {
    private String id;
    private String name;
    private String photoUrl;
    private String role; // Listener, Musician, AI_Artist
    private String instrument;
    private List<String> topArtists;
    private List<String> topTracks;
    private List<String> topGenres;
    private String currentlyPlaying;
    private String currentlyPlayingUrl;
    private String instagramHandle;
    private String tiktokHandle;
    private boolean isAdmin;

    public User(String id, String name, String photoUrl, String role, String instrument, List<String> topArtists, List<String> topTracks) {
        this.id = id;
        this.name = name;
        this.photoUrl = photoUrl;
        this.role = role;
        this.instrument = instrument;
        this.topArtists = topArtists;
        this.topTracks = topTracks;
        this.currentlyPlaying = "";
        this.currentlyPlayingUrl = "";
        this.instagramHandle = "";
        this.tiktokHandle = "";
        this.isAdmin = false;
    }

    public void setCurrentlyPlaying(String currentlyPlaying) {
        this.currentlyPlaying = currentlyPlaying;
    }

    public String getCurrentlyPlaying() {
        return currentlyPlaying;
    }

    public void setCurrentlyPlayingUrl(String currentlyPlayingUrl) {
        this.currentlyPlayingUrl = currentlyPlayingUrl;
    }

    public String getCurrentlyPlayingUrl() {
        return currentlyPlayingUrl;
    }

    public void setTopGenres(List<String> topGenres) {
        this.topGenres = topGenres;
    }

    public List<String> getTopGenres() {
        return topGenres;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhotoUrl() { return photoUrl; }
    public String getRole() { return role; }
    public String getInstrument() { return instrument; }
    public List<String> getTopArtists() { return topArtists; }
    public List<String> getTopTracks() { return topTracks; }

    public void setInstagramHandle(String instagramHandle) { this.instagramHandle = instagramHandle; }
    public String getInstagramHandle() { return instagramHandle; }

    public void setTiktokHandle(String tiktokHandle) { this.tiktokHandle = tiktokHandle; }
    public String getTiktokHandle() { return tiktokHandle; }

    public void setAdmin(boolean isAdmin) { this.isAdmin = isAdmin; }
    public boolean isAdmin() { return isAdmin; }

    private int points = 100;
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
}
