package com.cynorra.tubespot.data.model;

import java.util.List;

public class Concert {
    private String concertId;
    private String name;
    private String venue;
    private long date;
    private String city;
    private List<String> attendees;

    public Concert() {}

    public String getConcertId() { return concertId; }
    public void setConcertId(String concertId) { this.concertId = concertId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public List<String> getAttendees() { return attendees; }
    public void setAttendees(List<String> attendees) { this.attendees = attendees; }
}
