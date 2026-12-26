package com.uconnect.dao;

import com.uconnect.bean.Attendance;
import com.uconnect.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    // Helper: convert one ResultSet row into an Attendance bean
    private Attendance mapRow(ResultSet rs) throws SQLException {
        Attendance a = new Attendance();
        a.setAttendanceId(rs.getInt("attendance_id"));
        a.setRegistrationId(rs.getInt("registration_id"));
        a.setAttendanceStatus(rs.getString("attendance_status"));
        a.setMarkedAt(rs.getTimestamp("marked_at"));

        int marker = rs.getInt("marked_by");
        if (rs.wasNull()) {
            a.setMarkedBy(null);
        } else {
            a.setMarkedBy(marker);
        }
        return a;
    }

    // CREATE: insert a new attendance record
    public boolean insert(Attendance a) {
        String sql = "INSERT INTO ATTENDANCE (registration_id, attendance_status, marked_at, marked_by) "
                   + "VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, a.getRegistrationId());
            ps.setString(2, a.getAttendanceStatus());

            if (a.getMarkedAt() != null) {
                ps.setTimestamp(3, a.getMarkedAt());
            } else {
                ps.setNull(3, Types.TIMESTAMP);
            }

            if (a.getMarkedBy() != null) {
                ps.setInt(4, a.getMarkedBy());
            } else {
                ps.setNull(4, Types.INTEGER);
            }

            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    // READ: find one attendance record by attendance_id
    public Attendance findById(int attendanceId) {
        String sql = "SELECT * FROM ATTENDANCE WHERE attendance_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, attendanceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    // READ: find attendance by registration_id (unique per registration)
    public Attendance findByRegistrationId(int registrationId) {
        String sql = "SELECT * FROM ATTENDANCE WHERE registration_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, registrationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    // READ: list all attendance records for a specific event
    public List<Attendance> findByEventId(int eventId) {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT a.* FROM ATTENDANCE a "
                   + "JOIN REGISTRATION r ON a.registration_id = r.registration_id "
                   + "WHERE r.event_id = ? "
                   + "ORDER BY a.attendance_id ASC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }

    // UPDATE: mark attendance ('PENDING', 'ATTENDED', or 'NO_SHOW')
    public boolean markAttendance(int registrationId, String status, int committeeId) {
        String sql = "UPDATE ATTENDANCE SET attendance_status = ?, marked_at = ?, marked_by = ? "
                   + "WHERE registration_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            ps.setInt(3, committeeId);
            ps.setInt(4, registrationId);

            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    // UPDATE: general update using an Attendance bean
    public boolean update(Attendance a) {
        String sql = "UPDATE ATTENDANCE SET attendance_status = ?, marked_at = ?, marked_by = ? "
                   + "WHERE attendance_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, a.getAttendanceStatus());

            if (a.getMarkedAt() != null) {
                ps.setTimestamp(2, a.getMarkedAt());
            } else {
                ps.setNull(2, Types.TIMESTAMP);
            }

            if (a.getMarkedBy() != null) {
                ps.setInt(3, a.getMarkedBy());
            } else {
                ps.setNull(3, Types.INTEGER);
            }

            ps.setInt(4, a.getAttendanceId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    // DELETE: remove an attendance record by ID
    public boolean delete(int attendanceId) {
        String sql = "DELETE FROM ATTENDANCE WHERE attendance_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, attendanceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }
}