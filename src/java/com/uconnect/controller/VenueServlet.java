package com.uconnect.controller;

import com.uconnect.bean.Venue;
import com.uconnect.util.DBConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "VenueServlet", urlPatterns = {"/venues"})
public class VenueServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        if ("edit".equals(action)) {
            int venueId = Integer.parseInt(request.getParameter("id"));
            request.setAttribute("venue", findById(venueId));
        }

        request.setAttribute("venues", findAll());
        request.getRequestDispatcher("/WEB-INF/jsp/committee/venues.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        HttpSession session = request.getSession(false);

        try {
            if ("create".equals(action)) {
                int capacity = Integer.parseInt(request.getParameter("capacity"));
                if (capacity <= 0) {
                    if (session != null) {
                        session.setAttribute("error", "Capacity must be greater than 0.");
                    }
                } else {
                    Venue v = new Venue();
                    v.setVenueName(request.getParameter("venueName"));
                    v.setCapacity(capacity);
                    v.setLocationDesc(request.getParameter("locationDesc"));

                    if (!insert(v) && session != null) {
                        session.setAttribute("error", "Failed to create venue (name may already exist).");
                    }
                }
            } else if ("update".equals(action)) {
                int capacity = Integer.parseInt(request.getParameter("capacity"));
                if (capacity <= 0) {
                    if (session != null) {
                        session.setAttribute("error", "Capacity must be greater than 0.");
                    }
                } else {
                    Venue v = new Venue();
                    v.setVenueId(Integer.parseInt(request.getParameter("venueId")));
                    v.setVenueName(request.getParameter("venueName"));
                    v.setCapacity(capacity);
                    v.setLocationDesc(request.getParameter("locationDesc"));

                    if (!update(v) && session != null) {
                        session.setAttribute("error", "Failed to update venue.");
                    }
                }
            } else if ("delete".equals(action)) {
                int venueId = Integer.parseInt(request.getParameter("venueId"));
                if (!delete(venueId) && session != null) {
                    session.setAttribute("error", "Cannot delete venue (it may still be linked to existing events).");
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            if (session != null) {
                session.setAttribute("error", "Error processing venue request: " + ex.getMessage());
            }
        }

        response.sendRedirect(request.getContextPath() + "/venues");
    }

    // --- Helper JDBC methods (matching Venue.java & VENUE table) ---

    private Venue mapRow(ResultSet rs) throws SQLException {
        Venue v = new Venue();
        v.setVenueId(rs.getInt("venue_id"));
        v.setVenueName(rs.getString("venue_name"));
        v.setCapacity(rs.getInt("capacity"));
        v.setLocationDesc(rs.getString("location_desc"));
        return v;
    }

    private List<Venue> findAll() {
        List<Venue> list = new ArrayList<>();
        String sql = "SELECT * FROM VENUE ORDER BY venue_name ASC";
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

    private Venue findById(int venueId) {
        String sql = "SELECT * FROM VENUE WHERE venue_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, venueId);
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

    private boolean insert(Venue v) {
        String sql = "INSERT INTO VENUE (venue_name, capacity, location_desc) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, v.getVenueName());
            ps.setInt(2, v.getCapacity());
            ps.setString(3, v.getLocationDesc());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    private boolean update(Venue v) {
        String sql = "UPDATE VENUE SET venue_name = ?, capacity = ?, location_desc = ? WHERE venue_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, v.getVenueName());
            ps.setInt(2, v.getCapacity());
            ps.setString(3, v.getLocationDesc());
            ps.setInt(4, v.getVenueId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    private boolean delete(int venueId) {
        String sql = "DELETE FROM VENUE WHERE venue_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, venueId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }
}