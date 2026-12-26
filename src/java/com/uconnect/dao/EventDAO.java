package com.uconnect.dao;

import com.uconnect.bean.Event;
import com.uconnect.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EventDAO {

    // Helper: convert one ResultSet row into an Event bean
    private Event mapRow(ResultSet rs) throws SQLException {
        Event e = new Event();
        e.setEventId(rs.getInt("event_id"));
        e.setClubId(rs.getInt("club_id"));
        e.setVenueId(rs.getInt("venue_id"));
        e.setCreatedBy(rs.getInt("created_by"));
        e.setTitle(rs.getString("title"));
        e.setDescription(rs.getString("description"));
        e.setEventStart(rs.getTimestamp("event_start"));
        e.setEventEnd(rs.getTimestamp("event_end"));
        e.setCapacity(rs.getInt("capacity"));
        e.setSeatsAvailable(rs.getInt("seats_available"));
        e.setStatus(rs.getString("status"));
        e.setWaitlistEnabled(rs.getBoolean("waitlist_enabled"));
        e.setCreatedAt(rs.getTimestamp("created_at"));
        return e;
    }

    // CREATE: insert a new event
    public boolean insert(Event e) {
        String sql = "INSERT INTO EVENT (club_id, venue_id, created_by, title, description, "
                   + "event_start, event_end, capacity, seats_available, status, waitlist_enabled) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, e.getClubId());
            ps.setInt(2, e.getVenueId());
            ps.setInt(3, e.getCreatedBy());
            ps.setString(4, e.getTitle());
            ps.setString(5, e.getDescription());
            ps.setTimestamp(6, e.getEventStart());
            ps.setTimestamp(7, e.getEventEnd());
            ps.setInt(8, e.getCapacity());
            ps.setInt(9, e.getSeatsAvailable());
            ps.setString(10, e.getStatus());
            ps.setBoolean(11, e.isWaitlistEnabled());

            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    // READ: find one event by ID
    public Event findById(int eventId) {
        String sql = "SELECT * FROM EVENT WHERE event_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, eventId);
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

    // READ: list all events (newest first)
    public List<Event> findAll() {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT * FROM EVENT ORDER BY event_start DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }

    // READ: list events created by a specific committee member
    public List<Event> findByCreator(int committeeId) {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT * FROM EVENT WHERE created_by = ? ORDER BY event_start DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, committeeId);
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

    // UPDATE: edit event details
    public boolean update(Event e) {
        String sql = "UPDATE EVENT SET club_id = ?, venue_id = ?, title = ?, description = ?, "
                   + "event_start = ?, event_end = ?, capacity = ?, seats_available = ?, "
                   + "status = ?, waitlist_enabled = ? WHERE event_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, e.getClubId());
            ps.setInt(2, e.getVenueId());
            ps.setString(3, e.getTitle());
            ps.setString(4, e.getDescription());
            ps.setTimestamp(5, e.getEventStart());
            ps.setTimestamp(6, e.getEventEnd());
            ps.setInt(7, e.getCapacity());
            ps.setInt(8, e.getSeatsAvailable());
            ps.setString(9, e.getStatus());
            ps.setBoolean(10, e.isWaitlistEnabled());
            ps.setInt(11, e.getEventId());

            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    // UPDATE STATUS ONLY (e.g. to CANCELLED, OPEN, FULL, COMPLETED)
    public boolean updateStatus(int eventId, String status) {
        String sql = "UPDATE EVENT SET status = ? WHERE event_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, eventId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    // DELETE: only allowed if the event status is 'CANCELLED'
    public boolean delete(int eventId) {
        String sql = "DELETE FROM EVENT WHERE event_id = ? AND status = 'CANCELLED'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, eventId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }
}