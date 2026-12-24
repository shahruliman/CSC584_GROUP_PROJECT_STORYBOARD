package com.uconnect.controller;

import com.uconnect.util.DBConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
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

@WebServlet(name = "StudentHomeServlet", urlPatterns = {"/student/home"})
public class StudentHomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/student-login.jsp");
            return;
        }

        List<Map<String, Object>> upcomingEvents = new ArrayList<>();
        String sql = "SELECT e.EVENT_ID, e.TITLE, e.EVENT_START, e.SEATS_AVAILABLE, "
                + "c.CLUB_NAME, v.VENUE_NAME "
                + "FROM EVENT e "
                + "LEFT JOIN CLUB c ON e.CLUB_ID = c.CLUB_ID "
                + "LEFT JOIN VENUE v ON e.VENUE_ID = v.VENUE_ID "
                + "WHERE e.STATUS IN ('OPEN', 'FULL') "
                + "ORDER BY e.EVENT_START ASC "
                + "FETCH FIRST 4 ROWS ONLY";

        SimpleDateFormat timeFmt = new SimpleDateFormat("hh:mm a");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> ev = new HashMap<>();
                Timestamp startTs = rs.getTimestamp("EVENT_START");
                ev.put("eventId", rs.getInt("EVENT_ID"));
                ev.put("title", rs.getString("TITLE"));
                ev.put("eventDate", startTs);
                ev.put("eventTime", startTs != null ? timeFmt.format(startTs) : "");
                ev.put("availableSeats", rs.getInt("SEATS_AVAILABLE"));
                ev.put("clubName", rs.getString("CLUB_NAME"));
                ev.put("venueName", rs.getString("VENUE_NAME"));
                upcomingEvents.add(ev);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        request.setAttribute("upcomingEvents", upcomingEvents);
        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/jsp/student/homepage.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
