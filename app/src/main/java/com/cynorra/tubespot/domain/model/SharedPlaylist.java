package com.cynorra.tubespot.domain.model;

import com.google.firebase.Timestamp;

public class SharedPlaylist {
    private String id;
    private String title;
    private String description;
    private String spotifyUrl;
    private String coverImageUrl;
    private String creatorId;
    private String creatorName;
    private String creatorPhotoUrl;
    private String genre;
    private int playCount;
    private int submissionCount;
    private Timestamp createdAt;

    // Required for Firebase deserialization
    public SharedPlaylist() {
    }

    public SharedPlaylist(String id, String title, String description, String spotifyUrl,
                          String coverImageUrl, String creatorId, String creatorName,
                          String creatorPhotoUrl, String genre) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.spotifyUrl = spotifyUrl;
        this.coverImageUrl = coverImageUrl;
        this.creatorId = creatorId;
        this.creatorName = creatorName;
        this.creatorPhotoUrl = creatorPhotoUrl;
        this.genre = genre;
        this.playCount = 0;
        this.submissionCount = 0;
        this.createdAt = Timestamp.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSpotifyUrl() { return spotifyUrl; }
    public void setSpotifyUrl(String spotifyUrl) { this.spotifyUrl = spotifyUrl; }

    public String getCoverImageUrl() { return coverImageUrl; }
    public void setCoverImageUrl(String coverImageUrl) { this.coverImageUrl = coverImageUrl; }

    public String getCreatorId() { return creatorId; }
    public void setCreatorId(String creatorId) { this.creatorId = creatorId; }

    public String getCreatorName() { return creatorName; }
    public void setCreatorName(String creatorName) { this.creatorName = creatorName; }

    public String getCreatorPhotoUrl() { return creatorPhotoUrl; }
    public void setCreatorPhotoUrl(String creatorPhotoUrl) { this.creatorPhotoUrl = creatorPhotoUrl; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getPlayCount() { return playCount; }
    public void setPlayCount(int playCount) { this.playCount = playCount; }

    public int getSubmissionCount() { return submissionCount; }
    public void setSubmissionCount(int submissionCount) { this.submissionCount = submissionCount; }

    // Counters are maintained server-side by Cloud Functions (functions/index.js); clients never write them.
    private int likeCount;
    private int commentCount;
    private int followerCount;

    public int getLikeCount() { return likeCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }

    public int getCommentCount() { return commentCount; }
    public void setCommentCount(int commentCount) { this.commentCount = commentCount; }

    public int getFollowerCount() { return followerCount; }
    public void setFollowerCount(int followerCount) { this.followerCount = followerCount; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
