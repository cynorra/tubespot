package com.cynorra.tubespot.domain.model;

public class Concert {
    private String id;
    private String name;
    private String artistName;
    private String venue;
    private String date;
    private String imageUrl;

    public Concert(String id, String name, String artistName, String venue, String date, String imageUrl) {
        this.id = id;
        this.name = name;
        this.artistName = artistName;
        this.venue = venue;
        this.date = date;
        this.imageUrl = imageUrl;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getArtistName() { return artistName; }
    public String getVenue() { return venue; }
    public String getDate() { return date; }
    public String getImageUrl() { return imageUrl; }
}
