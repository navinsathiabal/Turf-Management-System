package com.example.spielzone;

public class Venue {
    // These names must match your Firestore fields EXACTLY
    private String name;
    private String sport;
    private String price;
    private String image;
    private String documentId; // We will use this later for booking

    // Empty constructor is required for Firebase
    public Venue() {}

    public Venue(String name, String sport, String price, String image) {
        this.name = name;
        this.sport = sport;
        this.price = price;
        this.image = image;
    }

    // Getters
    public String getName() { return name; }
    public String getSport() { return sport; }
    public String getPrice() { return price; }
    public String getImage() { return image; }

    // Helper to store the ID
    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }
}