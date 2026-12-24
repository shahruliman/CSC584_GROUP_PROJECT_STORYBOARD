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

@WebServlet(name = "EventServlet", urlPatterns = {"/student/events"})
public class EventServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/student-login.jsp");
            return;
        }

        List eventList = new ArrayList();
        String sql = "SELECT EVENT_ID, TITLE, DESCRIPTION, EVENT_START, EVENT_END, "
                + "CAPACITY, SEATS_AVAILABLE, STATUS, WAITLIST_ENABLED "
                + "FROM EVENT ORDER BY EVENT_START ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> ev = new HashMap<>();
                ev.put("eventId", rs.getInt("EVENT_ID"));
                ev.put("title", rs.getString("TITLE"));
                ev.put("description", rs.getString("DESCRIPTION"));
                ev.put("eventStart", rs.getTimestamp("EVENT_START"));
                ev.put("eventEnd", rs.getTimestamp("EVENT_END"));
                ev.put("capacity", rs.getInt("CAPACITY"));
                ev.put("seatsAvailable", rs.getInt("SEATS_AVAILABLE"));
                ev.put("status", rs.getString("STATUS"));
                ev.put("waitlistEnabled", rs.getString("WAITLIST_ENABLED"));
                eventList.add(ev);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Gagal memuatkan senarai event.");
        }

        request.setAttribute("events", eventList);
        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/jsp/student/events.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}