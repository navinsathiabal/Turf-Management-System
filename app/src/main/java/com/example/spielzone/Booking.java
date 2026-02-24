package com.example.spielzone;

public class Booking {
    private String venueName;
    private String date;
    private String time;
    private String venueId;
    private String userId;
    private long timestamp; // Helps us sort by newest first

    // Empty Constructor for Firebase
    public Booking() {}

    public String getVenueName() { return venueName; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public long getTimestamp() { return timestamp; }
}