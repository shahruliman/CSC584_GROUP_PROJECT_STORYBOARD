package com.uconnect.bean;

public class Venue implements java.io.Serializable {

    private int venueId;
    private String venueName;
    private int capacity;
    private String locationDesc;

    public Venue() { }

    public int getVenueId() {
        return venueId;
    }

    public String getVenueName() {
        return venueName;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getLocationDesc() {
        return locationDesc;
    }

    public void setVenueId(int venueId) {
        this.venueId = venueId;
    }

    public void setVenueName(String venueName) {
        this.venueName = venueName;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public void setLocationDesc(String locationDesc) {
        this.locationDesc = locationDesc;
    }

}
