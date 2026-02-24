package com.example.spielzone;

import java.util.List;

public class GameEvent {
    private String documentId;
    private String hostId;
    private String venueName;
    private String date;
    private String time;
    private String sport;
    private int maxPlayers;
    private List<String> joinedPlayerIds;

    // Empty Constructor for Firebase
    public GameEvent() {}

    // Getters and Setters
    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getVenueName() { return venueName; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getSport() { return sport; }
    public int getMaxPlayers() { return maxPlayers; }
    public List<String> getJoinedPlayerIds() { return joinedPlayerIds; }
}