package com.cynorra.tubespot.data.model;

import java.util.List;

public class Campaign {
    private String campaignId;
    private String artistId;
    private String trackUrl;
    private List<String> targetGenres;
    private float budget;
    private int clicks;
    private long createdAt;

    public Campaign() {}

    public String getCampaignId() { return campaignId; }
    public void setCampaignId(String campaignId) { this.campaignId = campaignId; }

    public String getArtistId() { return artistId; }
    public void setArtistId(String artistId) { this.artistId = artistId; }

    public String getTrackUrl() { return trackUrl; }
    public void setTrackUrl(String trackUrl) { this.trackUrl = trackUrl; }

    public List<String> getTargetGenres() { return targetGenres; }
    public void setTargetGenres(List<String> targetGenres) { this.targetGenres = targetGenres; }

    public float getBudget() { return budget; }
    public void setBudget(float budget) { this.budget = budget; }

    public int getClicks() { return clicks; }
    public void setClicks(int clicks) { this.clicks = clicks; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
