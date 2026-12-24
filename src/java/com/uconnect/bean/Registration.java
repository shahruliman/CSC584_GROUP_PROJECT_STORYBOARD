package com.uconnect.bean;

import java.sql.Timestamp;

public class Registration implements java.io.Serializable {

    private int registrationId;
    private int eventId;
    private int studentId;
    private Integer waitlistId;
    private String bookingStatus;
    private String ticketCode;
    private Timestamp registeredAt;
    private Timestamp cancelledAt;

    public Registration() { }

    public int getRegistrationId() {
        return registrationId;
    }

    public int getEventId() {
        return eventId;
    }

    public int getStudentId() {
        return studentId;
    }

    public Integer getWaitlistId() {
        return waitlistId;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public Timestamp getRegisteredAt() {
        return registeredAt;
    }

    public Timestamp getCancelledAt() {
        return cancelledAt;
    }

    public void setRegistrationId(int registrationId) {
        this.registrationId = registrationId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public void setWaitlistId(Integer waitlistId) {
        this.waitlistId = waitlistId;
    }

    public void setBookingStatus(String bookingStatus) {
        this.bookingStatus = bookingStatus;
    }

    public void setTicketCode(String ticketCode) {
        this.ticketCode = ticketCode;
    }

    public void setRegisteredAt(Timestamp registeredAt) {
        this.registeredAt = registeredAt;
    }

    public void setCancelledAt(Timestamp cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

}
