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

@WebServlet(name = "MyTicketServlet", urlPatterns = {"/student/my-tickets"})
public class MyTicketServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/student-login.jsp");
            return;
        }

        Object studentIdObj = session.getAttribute("userId");
        if (studentIdObj == null) {
            studentIdObj = session.getAttribute("studentId");
        }

        if (studentIdObj == null) {
            session.setAttribute("error", "Sesi pelajar tidak sah. Sila log masuk semula.");
            response.sendRedirect(request.getContextPath() + "/student-login.jsp");
            return;
        }

        int studentId = Integer.parseInt(studentIdObj.toString());

        List> confirmedTickets = new ArrayList<>();
        List> waitlistEntries = new ArrayList<>();

        String ticketSql = "SELECT r.REGISTRATION_ID, r.EVENT_ID, r.TICKET_CODE, r.BOOKING_STATUS, r.REGISTERED_AT, "
                + "e.TITLE, e.EVENT_START, e.EVENT_END "
                + "FROM REGISTRATION r "
                + "JOIN EVENT e ON r.EVENT_ID = e.EVENT_ID "
                + "WHERE r.STUDENT_ID = ? AND r.BOOKING_STATUS = 'CONFIRMED' "
                + "ORDER BY e.EVENT_START ASC";

        String waitlistSql = "SELECT w.WAITLIST_ID, w.EVENT_ID, w.QUEUE_POSITION, w.WAITLIST_STATUS, w.JOINED_AT, "
                + "e.TITLE, e.EVENT_START, e.EVENT_END "
                + "FROM WAITLIST w "
                + "JOIN EVENT e ON w.EVENT_ID = e.EVENT_ID "
                + "WHERE w.STUDENT_ID = ? AND w.WAITLIST_STATUS = 'WAITING' "
                + "ORDER BY w.JOINED_AT ASC";

        try (Connection conn = DBConnection.getConnection()) {
            // 1. Ambil tiket yang sudah disahkan
            try (PreparedStatement ps = conn.prepareStatement(ticketSql)) {
                ps.setInt(1, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> row = new HashMap<>();
                        row.put("registrationId", rs.getInt("REGISTRATION_ID"));
                        row.put("eventId", rs.getInt("EVENT_ID"));
                        row.put("ticketCode", rs.getString("TICKET_CODE"));
                        row.put("bookingStatus", rs.getString("BOOKING_STATUS"));
                        row.put("registeredAt", rs.getTimestamp("REGISTERED_AT"));
                        row.put("title", rs.getString("TITLE"));
                        row.put("eventStart", rs.getTimestamp("EVENT_START"));
                        row.put("eventEnd", rs.getTimestamp("EVENT_END"));
                        confirmedTickets.add(row);
                    }
                }
            }

            // 2. Ambil senarai menunggu (Waitlist)
            try (PreparedStatement ps = conn.prepareStatement(waitlistSql)) {
                ps.setInt(1, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> row = new HashMap<>();
                        row.put("waitlistId", rs.getInt("WAITLIST_ID"));
                        row.put("eventId", rs.getInt("EVENT_ID"));
                        row.put("queuePosition", rs.getInt("QUEUE_POSITION"));
                        row.put("waitlistStatus", rs.getString("WAITLIST_STATUS"));
                        row.put("joinedAt", rs.getTimestamp("JOINED_AT"));
                        row.put("title", rs.getString("TITLE"));
                        row.put("eventStart", rs.getTimestamp("EVENT_START"));
                        row.put("eventEnd", rs.getTimestamp("EVENT_END"));
                        waitlistEntries.add(row);
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Gagal memuatkan tiket dan senarai menunggu anda.");
        }

        request.setAttribute("tickets", confirmedTickets);
        request.setAttribute("waitlist", waitlistEntries);

        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/jsp/student/my-tickets.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}