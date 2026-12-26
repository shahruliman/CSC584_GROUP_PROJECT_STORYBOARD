package com.uconnect.controller;

import com.uconnect.bean.Event;
import com.uconnect.dao.EventDAO;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "ManageEventServlet", urlPatterns = {"/manage-events"})
public class ManageEventServlet extends HttpServlet {

    private final EventDAO eventDAO = new EventDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        switch (action) {
            case "edit":
                int editId = Integer.parseInt(request.getParameter("id"));
                Event eventToEdit = eventDAO.findById(editId);
                request.setAttribute("event", eventToEdit);
                request.getRequestDispatcher("/WEB-INF/jsp/committee/edit-event.jsp")
                       .forward(request, response);
                break;

            case "create":
                request.getRequestDispatcher("/WEB-INF/jsp/committee/create-event.jsp")
                       .forward(request, response);
                break;

            case "list":
            default:
                List<Event> events = eventDAO.findAll();
                request.setAttribute("events", events);
                request.getRequestDispatcher("/WEB-INF/jsp/committee/manage-events.jsp")
                       .forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) {
            response.sendRedirect(request.getContextPath() + "/manage-events");
            return;
        }

        HttpSession session = request.getSession(false);

        try {
            switch (action) {
                case "create": {
                    Event e = new Event();
                    e.setClubId(Integer.parseInt(request.getParameter("clubId")));
                    e.setVenueId(Integer.parseInt(request.getParameter("venueId")));

                    // Fallback to committeeId 1 if session attribute isn't set during testing
                    int createdBy = 1;
                    if (session != null && session.getAttribute("userId") != null) {
                        createdBy = (Integer) session.getAttribute("userId");
                    }
                    e.setCreatedBy(createdBy);

                    e.setTitle(request.getParameter("title"));
                    e.setDescription(request.getParameter("description"));
                    e.setEventStart(parseTimestamp(request.getParameter("eventStart")));
                    e.setEventEnd(parseTimestamp(request.getParameter("eventEnd")));

                    int capacity = Integer.parseInt(request.getParameter("capacity"));
                    e.setCapacity(capacity);
                    e.setSeatsAvailable(capacity);

                    String status = request.getParameter("status");
                    e.setStatus(status != null && !status.isEmpty() ? status : "OPEN");
                    e.setWaitlistEnabled("true".equalsIgnoreCase(request.getParameter("waitlistEnabled"))
                            || "on".equalsIgnoreCase(request.getParameter("waitlistEnabled")));

                    eventDAO.insert(e);
                    break;
                }

                case "update": {
                    int eventId = Integer.parseInt(request.getParameter("eventId"));
                    Event e = eventDAO.findById(eventId);
                    if (e != null) {
                        e.setClubId(Integer.parseInt(request.getParameter("clubId")));
                        e.setVenueId(Integer.parseInt(request.getParameter("venueId")));
                        e.setTitle(request.getParameter("title"));
                        e.setDescription(request.getParameter("description"));
                        e.setEventStart(parseTimestamp(request.getParameter("eventStart")));
                        e.setEventEnd(parseTimestamp(request.getParameter("eventEnd")));
                        e.setCapacity(Integer.parseInt(request.getParameter("capacity")));
                        e.setSeatsAvailable(Integer.parseInt(request.getParameter("seatsAvailable")));
                        e.setStatus(request.getParameter("status"));
                        e.setWaitlistEnabled("true".equalsIgnoreCase(request.getParameter("waitlistEnabled"))
                                || "on".equalsIgnoreCase(request.getParameter("waitlistEnabled")));

                        eventDAO.update(e);
                    }
                    break;
                }

                case "cancel": {
                    int eventId = Integer.parseInt(request.getParameter("eventId"));
                    eventDAO.updateStatus(eventId, "CANCELLED");
                    break;
                }

                case "delete": {
                    int eventId = Integer.parseInt(request.getParameter("eventId"));
                    boolean deleted = eventDAO.delete(eventId);
                    if (!deleted && session != null) {
                        session.setAttribute("error", "Only CANCELLED events can be deleted.");
                    }
                    break;
                }

                default:
                    break;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            if (session != null) {
                session.setAttribute("error", "Error processing event request: " + ex.getMessage());
            }
        }

        response.sendRedirect(request.getContextPath() + "/manage-events");
    }

    // Helper: handles both HTML5 datetime-local ("2026-12-27T10:00") and SQL ("2026-12-27 10:00:00")
    private Timestamp parseTimestamp(String input) {
        if (input == null || input.trim().isEmpty()) {
            return null;
        }
        String formatted = input.trim().replace("T", " ");
        if (formatted.length() == 16) {
            formatted += ":00";
        }
        return Timestamp.valueOf(formatted);
    }
}