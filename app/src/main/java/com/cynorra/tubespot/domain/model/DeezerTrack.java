package com.cynorra.tubespot.domain.model;

public class DeezerTrack {
    public final String id;
    public final String title;
    public final String artist;
    public final String coverUrl;
    public final String previewUrl;
    public final String externalUrl;

    public DeezerTrack(String id, String title, String artist,
                       String coverUrl, String previewUrl, String externalUrl) {
        this.id = id != null ? id : "";
        this.title = title != null ? title : "";
        this.artist = artist != null ? artist : "";
        this.coverUrl = coverUrl != null ? coverUrl : "";
        this.previewUrl = previewUrl != null ? previewUrl : "";
        this.externalUrl = externalUrl != null ? externalUrl : "";
    }

    public String displayLabel() {
        return artist.isEmpty() ? title : (title + " - " + artist);
    }
}
