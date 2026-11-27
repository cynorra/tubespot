package com.cynorra.tubespot.domain.model;

import com.google.firebase.Timestamp;

public class SongSubmission {
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_ACCEPTED = "ACCEPTED";
    public static final String STATUS_REJECTED = "REJECTED";

    private String id;
    private String playlistId;
    private String playlistTitle;
    private String playlistOwnerId;
    private String applicantId;
    private String applicantName;
    private String applicantPhotoUrl;
    private String songTitle;
    private String artistName;
    private String songSpotifyUrl;
    private String previewUrl;
    private String coverUrl;
    private String note;
    private String status; // PENDING, ACCEPTED, REJECTED
    private Timestamp createdAt;

    public SongSubmission() {
    }

    public SongSubmission(String id, String playlistId, String playlistTitle, String playlistOwnerId,
                          String applicantId, String applicantName, String applicantPhotoUrl,
                          String songTitle, String artistName, String songSpotifyUrl, String note) {
        this.id = id;
        this.playlistId = playlistId;
        this.playlistTitle = playlistTitle;
        this.playlistOwnerId = playlistOwnerId;
        this.applicantId = applicantId;
        this.applicantName = applicantName;
        this.applicantPhotoUrl = applicantPhotoUrl;
        this.songTitle = songTitle;
        this.artistName = artistName;
        this.songSpotifyUrl = songSpotifyUrl;
        this.note = note;
        this.status = STATUS_PENDING;
        this.createdAt = Timestamp.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPlaylistId() { return playlistId; }
    public void setPlaylistId(String playlistId) { this.playlistId = playlistId; }

    public String getPlaylistTitle() { return playlistTitle; }
    public void setPlaylistTitle(String playlistTitle) { this.playlistTitle = playlistTitle; }

    public String getPlaylistOwnerId() { return playlistOwnerId; }
    public void setPlaylistOwnerId(String playlistOwnerId) { this.playlistOwnerId = playlistOwnerId; }

    public String getApplicantId() { return applicantId; }
    public void setApplicantId(String applicantId) { this.applicantId = applicantId; }

    public String getApplicantName() { return applicantName; }
    public void setApplicantName(String applicantName) { this.applicantName = applicantName; }

    public String getApplicantPhotoUrl() { return applicantPhotoUrl; }
    public void setApplicantPhotoUrl(String applicantPhotoUrl) { this.applicantPhotoUrl = applicantPhotoUrl; }

    public String getSongTitle() { return songTitle; }
    public void setSongTitle(String songTitle) { this.songTitle = songTitle; }

    public String getArtistName() { return artistName; }
    public void setArtistName(String artistName) { this.artistName = artistName; }

    public String getSongSpotifyUrl() { return songSpotifyUrl; }
    public void setSongSpotifyUrl(String songSpotifyUrl) { this.songSpotifyUrl = songSpotifyUrl; }

    public String getPreviewUrl() { return previewUrl; }
    public void setPreviewUrl(String previewUrl) { this.previewUrl = previewUrl; }

    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
