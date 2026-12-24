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
            session.setAttribute("error", "Sesi pelajar tidak sah. Sila log masuk semula.");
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
                    session.setAttribute("success", "Tempahan berjaya dibatalkan.");
                } else {
                    session.setAttribute("error", "Gagal membatalkan tempahan.");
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
                    session.setAttribute("success", "Tempahan berjaya disahkan! Semak tiket anda di My Tickets.");
                    break;
                case "WAITLIST":
                    session.setAttribute("success", "Event penuh. Anda telah dimasukkan ke dalam senarai menunggu (Waitlist).");
                    break;
                case "FULL":
                    session.setAttribute("error", "Maaf, event ini telah penuh dan tiada waitlist.");
                    break;
                case "ALREADY_REGISTERED":
                    session.setAttribute("error", "Anda sudah pun menempah event ini.");
                    break;
                case "ALREADY_WAITLISTED":
                    session.setAttribute("error", "Anda sudah berada dalam waitlist bagi event ini.");
                    break;
                default:
                    session.setAttribute("error", "Ralat semasa memproses tempahan. Sila cuba lagi.");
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