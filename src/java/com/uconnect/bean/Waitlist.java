package com.uconnect.bean;

import java.sql.Timestamp;

public class Waitlist implements java.io.Serializable {

    private int waitlistId;
    private int eventId;
    private int studentId;
    private int queuePosition;
    private String waitlistStatus;
    private Timestamp joinedAt;
    private Timestamp promotedAt;

    public Waitlist() { }

    public int getWaitlistId() {
        return waitlistId;
    }

    public int getEventId() {
        return eventId;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getQueuePosition() {
        return queuePosition;
    }

    public String getWaitlistStatus() {
        return waitlistStatus;
    }

    public Timestamp getJoinedAt() {
        return joinedAt;
    }

    public Timestamp getPromotedAt() {
        return promotedAt;
    }

    public void setWaitlistId(int waitlistId) {
        this.waitlistId = waitlistId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public void setQueuePosition(int queuePosition) {
        this.queuePosition = queuePosition;
    }

    public void setWaitlistStatus(String waitlistStatus) {
        this.waitlistStatus = waitlistStatus;
    }

    public void setJoinedAt(Timestamp joinedAt) {
        this.joinedAt = joinedAt;
    }

    public void setPromotedAt(Timestamp promotedAt) {
        this.promotedAt = promotedAt;
    }

}
