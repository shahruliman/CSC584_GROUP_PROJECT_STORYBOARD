package com.uconnect.bean;

import java.sql.Timestamp;

public class Admin implements java.io.Serializable {

    private int adminId;
    private String fullName;
    private String email;
    private String passwordHash;
    private Timestamp createdAt;

    public Admin() { }

    public int getAdminId() {
        return adminId;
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

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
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

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

}
