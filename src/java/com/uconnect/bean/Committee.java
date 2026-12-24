package com.uconnect.bean;

import java.sql.Timestamp;

public class Committee implements java.io.Serializable {

    private int committeeId;
    private int clubId;
    private String fullName;
    private String email;
    private String passwordHash;
    private String positionTitle;
    private Timestamp createdAt;

    public Committee() { }

    public int getCommitteeId() {
        return committeeId;
    }

    public int getClubId() {
        return clubId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getPositionTitle() {
        return positionTitle;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCommitteeId(int committeeId) {
        this.committeeId = committeeId;
    }

    public void setClubId(int clubId) {
        this.clubId = clubId;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setPositionTitle(String positionTitle) {
        this.positionTitle = positionTitle;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

}
