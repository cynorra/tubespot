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

    public User(String id, String name, String photoUrl, String role, String instrument, List<String> topArtists, List<String> topTracks) {
        this.id = id;
        this.name = name;
        this.photoUrl = photoUrl;
        this.role = role;
        this.instrument = instrument;
        this.topArtists = topArtists;
        this.topTracks = topTracks;
        this.currentlyPlaying = "";
    }

    public void setCurrentlyPlaying(String currentlyPlaying) {
        this.currentlyPlaying = currentlyPlaying;
    }

    public String getCurrentlyPlaying() {
        return currentlyPlaying;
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
}
