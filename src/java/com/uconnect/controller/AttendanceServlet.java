package com.uconnect.controller;

import com.uconnect.bean.Attendance;
import com.uconnect.bean.Event;
import com.uconnect.dao.AttendanceDAO;
import com.uconnect.dao.EventDAO;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "AttendanceServlet", urlPatterns = {"/attendance"})
public class AttendanceServlet extends HttpServlet {

    private final AttendanceDAO attendanceDAO = new AttendanceDAO();
    private final EventDAO eventDAO = new EventDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Always load events list so the page can show an event dropdown/selector
        List<Event> events = eventDAO.findAll();
        request.setAttribute("events", events);

        String eventIdParam = request.getParameter("eventId");
        if (eventIdParam != null && !eventIdParam.trim().isEmpty()) {
            try {
                int eventId = Integer.parseInt(eventIdParam.trim());
                Event selectedEvent = eventDAO.findById(eventId);
                List<Attendance> attendanceList = attendanceDAO.findByEventId(eventId);

                request.setAttribute("selectedEvent", selectedEvent);
                request.setAttribute("attendanceList", attendanceList);
            } catch (NumberFormatException ex) {
                request.setAttribute("error", "Invalid event ID.");
            }
        }

        request.getRequestDispatcher("/WEB-INF/jsp/committee/attendance.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        String eventIdParam = request.getParameter("eventId");
        HttpSession session = request.getSession(false);

        // Fallback to committeeId 1 if session attribute isn't set during testing
        int committeeId = 1;
        if (session != null && session.getAttribute("userId") != null) {
            committeeId = (Integer) session.getAttribute("userId");
        }

        try {
            if ("mark".equals(action)) {
                int registrationId = Integer.parseInt(request.getParameter("registrationId"));
                String status = request.getParameter("status"); // PENDING, ATTENDED, or NO_SHOW

                // Validate status against the DB CHECK constraint
                if ("PENDING".equals(status) || "ATTENDED".equals(status) || "NO_SHOW".equals(status)) {
                    boolean ok = attendanceDAO.markAttendance(registrationId, status, committeeId);
                    if (!ok && session != null) {
                        session.setAttribute("error", "Failed to update attendance record.");
                    }
                } else if (session != null) {
                    session.setAttribute("error", "Invalid attendance status.");
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            if (session != null) {
                session.setAttribute("error", "Error updating attendance: " + ex.getMessage());
            }
        }

        // Redirect back to the same event's attendance page
        String redirectUrl = request.getContextPath() + "/attendance";
        if (eventIdParam != null && !eventIdParam.trim().isEmpty()) {
            redirectUrl += "?eventId=" + eventIdParam.trim();
        }
        response.sendRedirect(redirectUrl);
    }
}