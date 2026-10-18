package com.cynorra.tubespot.domain.model;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

public class Post {
    private String id;
    private String authorId;
    private String authorName;
    private String authorPhotoUrl;
    private String content;
    private String countryCode;
    private boolean isAdmin;
    @ServerTimestamp
    private Date timestamp;

    public Post() {} // Needed for Firebase

    public Post(String authorId, String authorName, String authorPhotoUrl, String content, String countryCode, boolean isAdmin) {
        this.authorId = authorId;
        this.authorName = authorName;
        this.authorPhotoUrl = authorPhotoUrl;
        this.content = content;
        this.countryCode = countryCode;
        this.isAdmin = isAdmin;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAuthorId() { return authorId; }
    public String getAuthorName() { return authorName; }
    public String getAuthorPhotoUrl() { return authorPhotoUrl; }
    public String getContent() { return content; }
    public String getCountryCode() { return countryCode; }
    public boolean isAdmin() { return isAdmin; }
    public Date getTimestamp() { return timestamp; }

    // Setters for Firestore's POJO mapping (fields are private; "admin" matches the stored property).
    public void setAuthorId(String authorId) { this.authorId = authorId; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
    public void setAuthorPhotoUrl(String authorPhotoUrl) { this.authorPhotoUrl = authorPhotoUrl; }
    public void setContent(String content) { this.content = content; }
    public void setCountryCode(String countryCode) { this.countryCode = countryCode; }
    public void setAdmin(boolean admin) { this.isAdmin = admin; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
}
