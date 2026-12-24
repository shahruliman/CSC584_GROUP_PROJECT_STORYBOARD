package com.uconnect.bean;

import java.sql.Timestamp;

public class Event implements java.io.Serializable {

    private int eventId;
    private int clubId;
    private int venueId;
    private int createdBy;
    private String title;
    private String description;
    private Timestamp eventStart;
    private Timestamp eventEnd;
    private int capacity;
    private int seatsAvailable;
    private String status;
    private boolean waitlistEnabled;
    private Timestamp createdAt;

    public Event() { }

    public int getEventId() {
        return eventId;
    }

    public int getClubId() {
        return clubId;
    }

    public int getVenueId() {
        return venueId;
    }

    public int getCreatedBy() {
        return createdBy;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Timestamp getEventStart() {
        return eventStart;
    }

    public Timestamp getEventEnd() {
        return eventEnd;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getSeatsAvailable() {
        return seatsAvailable;
    }

    public String getStatus() {
        return status;
    }

    public boolean isWaitlistEnabled() {
        return waitlistEnabled;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public void setClubId(int clubId) {
        this.clubId = clubId;
    }

    public void setVenueId(int venueId) {
        this.venueId = venueId;
    }

    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setEventStart(Timestamp eventStart) {
        this.eventStart = eventStart;
    }

    public void setEventEnd(Timestamp eventEnd) {
        this.eventEnd = eventEnd;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public void setSeatsAvailable(int seatsAvailable) {
        this.seatsAvailable = seatsAvailable;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setWaitlistEnabled(boolean waitlistEnabled) {
        this.waitlistEnabled = waitlistEnabled;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

}
