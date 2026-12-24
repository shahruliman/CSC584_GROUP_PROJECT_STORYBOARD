package com.uconnect.bean;

import java.sql.Timestamp;

public class Attendance implements java.io.Serializable {

    private int attendanceId;
    private int registrationId;
    private String attendanceStatus;
    private Timestamp markedAt;
    private Integer markedBy;

    public Attendance() { }

    public int getAttendanceId() {
        return attendanceId;
    }

    public int getRegistrationId() {
        return registrationId;
    }

    public String getAttendanceStatus() {
        return attendanceStatus;
    }

    public Timestamp getMarkedAt() {
        return markedAt;
    }

    public Integer getMarkedBy() {
        return markedBy;
    }

    public void setAttendanceId(int attendanceId) {
        this.attendanceId = attendanceId;
    }

    public void setRegistrationId(int registrationId) {
        this.registrationId = registrationId;
    }

    public void setAttendanceStatus(String attendanceStatus) {
        this.attendanceStatus = attendanceStatus;
    }

    public void setMarkedAt(Timestamp markedAt) {
        this.markedAt = markedAt;
    }

    public void setMarkedBy(Integer markedBy) {
        this.markedBy = markedBy;
    }

}
