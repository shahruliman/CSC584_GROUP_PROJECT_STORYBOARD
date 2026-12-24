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

@WebServlet(name = "MyTicketServlet", urlPatterns = {"/student/my-tickets", "/student/tickets", "/student/ticket-detail"})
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
            session.setAttribute("error", "Invalid student session. Please log in again.");
            response.sendRedirect(request.getContextPath() + "/student-login.jsp");
            return;
        }

        int studentId = Integer.parseInt(studentIdObj.toString());

        // 1. If ?id=... is passed (/student/ticket-detail?id=1), load ONE ticket pass
        String idParam = request.getParameter("id");
        if (idParam != null && !idParam.trim().isEmpty()) {
            String singleSql = "SELECT r.REGISTRATION_ID, r.EVENT_ID, r.TICKET_CODE, r.BOOKING_STATUS, r.REGISTERED_AT, "
                    + "e.TITLE, e.EVENT_START, e.EVENT_END, c.CLUB_NAME, v.VENUE_NAME "
                    + "FROM REGISTRATION r "
                    + "JOIN EVENT e ON r.EVENT_ID = e.EVENT_ID "
                    + "LEFT JOIN CLUB c ON e.CLUB_ID = c.CLUB_ID "
                    + "LEFT JOIN VENUE v ON e.VENUE_ID = v.VENUE_ID "
                    + "WHERE r.REGISTRATION_ID = ? AND r.STUDENT_ID = ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(singleSql)) {
                ps.setInt(1, Integer.parseInt(idParam.trim()));
                ps.setInt(2, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Map<String, Object> row = new HashMap<>();
                        row.put("registrationId", rs.getInt("REGISTRATION_ID"));
                        row.put("eventId", rs.getInt("EVENT_ID"));
                        row.put("ticketCode", rs.getString("TICKET_CODE"));
                        row.put("bookingStatus", rs.getString("BOOKING_STATUS"));
                        row.put("registeredAt", rs.getTimestamp("REGISTERED_AT"));
                        row.put("title", rs.getString("TITLE"));
                        row.put("eventStart", rs.getTimestamp("EVENT_START"));
                        row.put("eventEnd", rs.getTimestamp("EVENT_END"));
                        row.put("clubName", rs.getString("CLUB_NAME"));
                        row.put("venueName", rs.getString("VENUE_NAME"));
                        request.setAttribute("ticket", row);
                    }
                }
            } catch (NumberFormatException | SQLException e) {
                e.printStackTrace();
            }

            RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/jsp/student/myticket-detail.jsp");
            rd.forward(request, response);
            return;
        }

        // 2. Otherwise, load all tickets, waitlist, and history for my-tickets.jsp
        List<Map<String, Object>> confirmedTickets = new ArrayList<>();
        List<Map<String, Object>> waitlistEntries = new ArrayList<>();
        List<Map<String, Object>> historyEntries = new ArrayList<>();
        int attendedCount = 0;
        int cancelledCount = 0;

        String ticketSql = "SELECT r.REGISTRATION_ID, r.EVENT_ID, r.TICKET_CODE, r.BOOKING_STATUS, r.REGISTERED_AT, "
                + "e.TITLE, e.EVENT_START, e.EVENT_END, e.STATUS AS EVENT_STATUS, "
                + "c.CLUB_NAME, v.VENUE_NAME, a.ATTENDANCE_STATUS "
                + "FROM REGISTRATION r "
                + "JOIN EVENT e ON r.EVENT_ID = e.EVENT_ID "
                + "LEFT JOIN CLUB c ON e.CLUB_ID = c.CLUB_ID "
                + "LEFT JOIN VENUE v ON e.VENUE_ID = v.VENUE_ID "
                + "LEFT JOIN ATTENDANCE a ON r.REGISTRATION_ID = a.REGISTRATION_ID "
                + "WHERE r.STUDENT_ID = ? "
                + "ORDER BY e.EVENT_START DESC";

        String waitlistSql = "SELECT w.WAITLIST_ID, w.EVENT_ID, w.QUEUE_POSITION, w.WAITLIST_STATUS, w.JOINED_AT, "
                + "e.TITLE, e.EVENT_START, e.EVENT_END, c.CLUB_NAME, v.VENUE_NAME "
                + "FROM WAITLIST w "
                + "JOIN EVENT e ON w.EVENT_ID = e.EVENT_ID "
                + "LEFT JOIN CLUB c ON e.CLUB_ID = c.CLUB_ID "
                + "LEFT JOIN VENUE v ON e.VENUE_ID = v.VENUE_ID "
                + "WHERE w.STUDENT_ID = ? AND w.WAITLIST_STATUS = 'WAITING' "
                + "ORDER BY w.JOINED_AT ASC";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(ticketSql)) {
                ps.setInt(1, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> row = new HashMap<>();
                        String bookingStatus = rs.getString("BOOKING_STATUS");
                        String eventStatus = rs.getString("EVENT_STATUS");
                        String attStatus = rs.getString("ATTENDANCE_STATUS");

                        row.put("registrationId", rs.getInt("REGISTRATION_ID"));
                        row.put("eventId", rs.getInt("EVENT_ID"));
                        row.put("ticketCode", rs.getString("TICKET_CODE"));
                        row.put("bookingStatus", bookingStatus);
                        row.put("registeredAt", rs.getTimestamp("REGISTERED_AT"));
                        row.put("title", rs.getString("TITLE"));
                        row.put("eventStart", rs.getTimestamp("EVENT_START"));
                        row.put("eventEnd", rs.getTimestamp("EVENT_END"));
                        row.put("clubName", rs.getString("CLUB_NAME"));
                        row.put("venueName", rs.getString("VENUE_NAME"));

                        if ("CANCELLED".equalsIgnoreCase(bookingStatus)) {
                            cancelledCount++;
                            row.put("historyStatus", "Cancelled");
                            row.put("pillClass", "cancelled");
                            historyEntries.add(row);
                        } else if ("ATTENDED".equalsIgnoreCase(attStatus)) {
                            attendedCount++;
                            row.put("historyStatus", "Attended");
                            row.put("pillClass", "attended");
                            historyEntries.add(row);
                        } else if ("NO_SHOW".equalsIgnoreCase(attStatus)) {
                            row.put("historyStatus", "Missed");
                            row.put("pillClass", "missed");
                            historyEntries.add(row);
                        } else if ("COMPLETED".equalsIgnoreCase(eventStatus) || "CANCELLED".equalsIgnoreCase(eventStatus)) {
                            row.put("historyStatus", eventStatus);
                            row.put("pillClass", "CANCELLED".equalsIgnoreCase(eventStatus) ? "cancelled" : "confirmed");
                            historyEntries.add(row);
                        } else {
                            confirmedTickets.add(row);
                        }
                    }
                }
            }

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
                        row.put("clubName", rs.getString("CLUB_NAME"));
                        row.put("venueName", rs.getString("VENUE_NAME"));
                        waitlistEntries.add(row);
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Failed to load your tickets and waitlist.");
        }

        request.setAttribute("tickets", confirmedTickets);
        request.setAttribute("waitlist", waitlistEntries);
        request.setAttribute("history", historyEntries);
        request.setAttribute("attendedCount", attendedCount);
        request.setAttribute("cancelledCount", cancelledCount);

        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/jsp/student/my-tickets.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}