package com.uconnect.controller;

import com.uconnect.util.DBConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "EventServlet", urlPatterns = {"/student/events", "/student/event-detail"})
public class EventServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/student-login.jsp");
            return;
        }

        // 1. If ?id=... is passed, load ONE event and open event-detail.jsp
        String idParam = request.getParameter("id");
        if (idParam != null && !idParam.trim().isEmpty()) {
            String detailSql = "SELECT e.EVENT_ID, e.TITLE, e.DESCRIPTION, e.EVENT_START, e.EVENT_END, "
                    + "e.CAPACITY, e.SEATS_AVAILABLE, e.STATUS, e.WAITLIST_ENABLED, "
                    + "c.CLUB_NAME, v.VENUE_NAME "
                    + "FROM EVENT e "
                    + "LEFT JOIN CLUB c ON e.CLUB_ID = c.CLUB_ID "
                    + "LEFT JOIN VENUE v ON e.VENUE_ID = v.VENUE_ID "
                    + "WHERE e.EVENT_ID = ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(detailSql)) {
                ps.setInt(1, Integer.parseInt(idParam.trim()));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        request.setAttribute("event", mapEventRow(rs));
                    }
                }
            } catch (NumberFormatException | SQLException e) {
                e.printStackTrace();
            }

            RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/jsp/student/event-detail.jsp");
            rd.forward(request, response);
            return;
        }

        // 2. Otherwise, load ALL events for events.jsp
        List<Map<String, Object>> eventList = new ArrayList<>();
        String listSql = "SELECT e.EVENT_ID, e.TITLE, e.DESCRIPTION, e.EVENT_START, e.EVENT_END, "
                + "e.CAPACITY, e.SEATS_AVAILABLE, e.STATUS, e.WAITLIST_ENABLED, "
                + "c.CLUB_NAME, v.VENUE_NAME "
                + "FROM EVENT e "
                + "LEFT JOIN CLUB c ON e.CLUB_ID = c.CLUB_ID "
                + "LEFT JOIN VENUE v ON e.VENUE_ID = v.VENUE_ID "
                + "WHERE e.STATUS <> 'DRAFT' "
                + "ORDER BY e.EVENT_START ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(listSql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                eventList.add(mapEventRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Failed to load events.");
        }

        request.setAttribute("events", eventList);
        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/jsp/student/events.jsp");
        rd.forward(request, response);
    }

    private Map<String, Object> mapEventRow(ResultSet rs) throws SQLException {
        Map<String, Object> ev = new HashMap<>();
        ev.put("eventId", rs.getInt("EVENT_ID"));
        ev.put("title", rs.getString("TITLE"));
        ev.put("description", rs.getString("DESCRIPTION"));
        ev.put("eventStart", rs.getTimestamp("EVENT_START"));
        ev.put("eventEnd", rs.getTimestamp("EVENT_END"));
        ev.put("capacity", rs.getInt("CAPACITY"));
        ev.put("seatsAvailable", rs.getInt("SEATS_AVAILABLE"));
        ev.put("status", rs.getString("STATUS"));
        ev.put("waitlistEnabled", rs.getBoolean("WAITLIST_ENABLED"));
        ev.put("clubName", rs.getString("CLUB_NAME"));
        ev.put("venueName", rs.getString("VENUE_NAME"));
        return ev;
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}