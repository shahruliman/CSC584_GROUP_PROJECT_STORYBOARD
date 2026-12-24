package com.uconnect.controller;

import com.uconnect.dao.RegistrationDAO;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "BookingServlet", urlPatterns = {"/student/book"})
public class BookingServlet extends HttpServlet {

    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/student-login.jsp");
            return;
        }

        // Ambil studentId dari session (sesuaikan nama attribute jika berbeza dalam LoginServlet)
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
        String action = request.getParameter("action");

        if ("cancel".equalsIgnoreCase(action)) {
            String regIdParam = request.getParameter("registrationId");
            if (regIdParam != null && !regIdParam.isEmpty()) {
                int registrationId = Integer.parseInt(regIdParam);
                boolean cancelled = registrationDAO.cancelRegistration(registrationId, studentId);
                if (cancelled) {
                    session.setAttribute("success", "Ticket cancelled successfully.");
                } else {
                    session.setAttribute("error", "Failed to cancel ticket.");
                }
            }
            response.sendRedirect(request.getContextPath() + "/student/my-tickets");
            return;
        }

        // Default action: book event
        String eventIdParam = request.getParameter("eventId");
        if (eventIdParam != null && !eventIdParam.isEmpty()) {
            int eventId = Integer.parseInt(eventIdParam);
            String result = registrationDAO.bookEvent(eventId, studentId);

            switch (result) {
                case "BOOKED":
                    session.setAttribute("success", "Booking confirmed! Check your pass in My Tickets.");
                    break;
                case "WAITLIST":
                    session.setAttribute("success", "Event is full. You have been added to the waitlist.");
                    break;
                case "FULL":
                    session.setAttribute("error", "Sorry, this event is full and waitlist is disabled.");
                    break;
                case "ALREADY_REGISTERED":
                    session.setAttribute("error", "You have already booked a ticket for this event.");
                    break;
                case "ALREADY_WAITLISTED":
                    session.setAttribute("error", "You are already on the waitlist for this event.");
                    break;
                default:
                    session.setAttribute("error", "An error occurred while processing your booking. Please try again.");
                    break;
            }
        }

        response.sendRedirect(request.getContextPath() + "/student/events");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/student/events");
    }
}