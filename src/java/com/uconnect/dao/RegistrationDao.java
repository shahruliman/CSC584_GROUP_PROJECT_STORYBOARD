package com.uconnect.dao;

import com.uconnect.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

public class RegistrationDao {

    public String bookEvent(int eventId, int studentId) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Check if student already has an active registration
            String checkRegSql = "SELECT REGISTRATION_ID FROM REGISTRATION "
                    + "WHERE EVENT_ID = ? AND STUDENT_ID = ? AND BOOKING_STATUS = 'CONFIRMED'";
            try (PreparedStatement ps = conn.prepareStatement(checkRegSql)) {
                ps.setInt(1, eventId);
                ps.setInt(2, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        conn.rollback();
                        return "ALREADY_REGISTERED";
                    }
                }
            }

            // 2. Check if student is already waiting in WAITLIST
            String checkWaitSql = "SELECT WAITLIST_ID FROM WAITLIST "
                    + "WHERE EVENT_ID = ? AND STUDENT_ID = ? AND WAITLIST_STATUS = 'WAITING'";
            try (PreparedStatement ps = conn.prepareStatement(checkWaitSql)) {
                ps.setInt(1, eventId);
                ps.setInt(2, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        conn.rollback();
                        return "ALREADY_WAITLISTED";
                    }
                }
            }

            // 3. Get event seats & waitlist setting
            int seatsAvailable = 0;
            boolean waitlistEnabled = false;
            String eventSql = "SELECT SEATS_AVAILABLE, WAITLIST_ENABLED FROM EVENT WHERE EVENT_ID = ?";
            try (PreparedStatement ps = conn.prepareStatement(eventSql)) {
                ps.setInt(1, eventId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        seatsAvailable = rs.getInt("SEATS_AVAILABLE");
                        String wlFlag = rs.getString("WAITLIST_ENABLED");
                        waitlistEnabled = "Y".equalsIgnoreCase(wlFlag)
                                || "TRUE".equalsIgnoreCase(wlFlag)
                                || "1".equals(wlFlag);
                    } else {
                        conn.rollback();
                        return "NOT_FOUND";
                    }
                }
            }

            // 4. If seats available -> deduct seat & insert into REGISTRATION
            if (seatsAvailable > 0) {
                String updateSeatSql = "UPDATE EVENT SET SEATS_AVAILABLE = SEATS_AVAILABLE - 1 "
                        + "WHERE EVENT_ID = ? AND SEATS_AVAILABLE > 0";
                int updated;
                try (PreparedStatement ps = conn.prepareStatement(updateSeatSql)) {
                    ps.setInt(1, eventId);
                    updated = ps.executeUpdate();
                }

                if (updated > 0) {
                    String ticketCode = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                    String insertRegSql = "INSERT INTO REGISTRATION "
                            + "(EVENT_ID, STUDENT_ID, BOOKING_STATUS, TICKET_CODE, REGISTERED_AT) "
                            + "VALUES (?, ?, 'CONFIRMED', ?, CURRENT_TIMESTAMP)";
                    try (PreparedStatement ps = conn.prepareStatement(insertRegSql)) {
                        ps.setInt(1, eventId);
                        ps.setInt(2, studentId);
                        ps.setString(3, ticketCode);
                        ps.executeUpdate();
                    }

                    conn.commit();
                    return "BOOKED";
                }
            }

            // 5. If full -> add to WAITLIST if enabled
            if (waitlistEnabled) {
                int nextPos = 1;
                String posSql = "SELECT COALESCE(MAX(QUEUE_POSITION), 0) + 1 AS NEXT_POS "
                        + "FROM WAITLIST WHERE EVENT_ID = ? AND WAITLIST_STATUS = 'WAITING'";
                try (PreparedStatement ps = conn.prepareStatement(posSql)) {
                    ps.setInt(1, eventId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            nextPos = rs.getInt("NEXT_POS");
                        }
                    }
                }

                String insertWaitSql = "INSERT INTO WAITLIST "
                        + "(EVENT_ID, STUDENT_ID, QUEUE_POSITION, WAITLIST_STATUS, JOINED_AT) "
                        + "VALUES (?, ?, ?, 'WAITING', CURRENT_TIMESTAMP)";
                try (PreparedStatement ps = conn.prepareStatement(insertWaitSql)) {
                    ps.setInt(1, eventId);
                    ps.setInt(2, studentId);
                    ps.setInt(3, nextPos);
                    ps.executeUpdate();
                }

                conn.commit();
                return "WAITLIST";
            } else {
                conn.rollback();
                return "FULL";
            }

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return "ERROR";
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) { ex.printStackTrace(); }
            }
        }
    }

    
    public boolean cancelRegistration(int registrationId, int studentId) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Find the active registration
            int eventId = -1;
            String findSql = "SELECT EVENT_ID FROM REGISTRATION "
                    + "WHERE REGISTRATION_ID = ? AND STUDENT_ID = ? AND BOOKING_STATUS = 'CONFIRMED'";
            try (PreparedStatement ps = conn.prepareStatement(findSql)) {
                ps.setInt(1, registrationId);
                ps.setInt(2, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        eventId = rs.getInt("EVENT_ID");
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            }

            // 2. Mark registration as CANCELLED
            String cancelSql = "UPDATE REGISTRATION "
                    + "SET BOOKING_STATUS = 'CANCELLED', CANCELLED_AT = CURRENT_TIMESTAMP "
                    + "WHERE REGISTRATION_ID = ?";
            try (PreparedStatement ps = conn.prepareStatement(cancelSql)) {
                ps.setInt(1, registrationId);
                ps.executeUpdate();
            }

            // 3. Check if someone is waiting in WAITLIST (oldest/lowest queue position first)
            int waitlistId = -1;
            int nextStudentId = -1;
            String nextWaitSql = "SELECT WAITLIST_ID, STUDENT_ID FROM WAITLIST "
                    + "WHERE EVENT_ID = ? AND WAITLIST_STATUS = 'WAITING' "
                    + "ORDER BY QUEUE_POSITION ASC, JOINED_AT ASC "
                    + "FETCH FIRST 1 ROWS ONLY";
            try (PreparedStatement ps = conn.prepareStatement(nextWaitSql)) {
                ps.setInt(1, eventId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        waitlistId = rs.getInt("WAITLIST_ID");
                        nextStudentId = rs.getInt("STUDENT_ID");
                    }
                }
            }

            if (waitlistId != -1) {
                // 4a. Auto-promote waitlist student -> update WAITLIST
                String promoteSql = "UPDATE WAITLIST "
                        + "SET WAITLIST_STATUS = 'PROMOTED', PROMOTED_AT = CURRENT_TIMESTAMP "
                        + "WHERE WAITLIST_ID = ?";
                try (PreparedStatement ps = conn.prepareStatement(promoteSql)) {
                    ps.setInt(1, waitlistId);
                    ps.executeUpdate();
                }

                // 4b. Create confirmed REGISTRATION for promoted student (seat stays deducted)
                String ticketCode = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                String insertRegSql = "INSERT INTO REGISTRATION "
                        + "(EVENT_ID, STUDENT_ID, WAITLIST_ID, BOOKING_STATUS, TICKET_CODE, REGISTERED_AT) "
                        + "VALUES (?, ?, ?, 'CONFIRMED', ?, CURRENT_TIMESTAMP)";
                try (PreparedStatement ps = conn.prepareStatement(insertRegSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, eventId);
                    ps.setInt(2, nextStudentId);
                    ps.setInt(3, waitlistId);
                    ps.setString(4, ticketCode);
                    ps.executeUpdate();
                }
            } else {
                // 5. No waitlist -> return seat back to EVENT
                String restoreSeatSql = "UPDATE EVENT SET SEATS_AVAILABLE = SEATS_AVAILABLE + 1 WHERE EVENT_ID = ?";
                try (PreparedStatement ps = conn.prepareStatement(restoreSeatSql)) {
                    ps.setInt(1, eventId);
                    ps.executeUpdate();
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) { ex.printStackTrace(); }
            }
        }
    }
}