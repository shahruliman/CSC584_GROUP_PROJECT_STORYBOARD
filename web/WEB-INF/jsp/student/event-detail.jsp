<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>U CONNECT - Event Details</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/eventdetail.css">
</head>
<body>

  <%-- Shared Student Navbar --%>
  <%@include file="/WEB-INF/jsp/includes/student-nav.jspf"%>

  <main class="events-container">

    <c:choose>
      <c:when test="${not empty event}">
        <div class="event-details-single-card">

          <a href="${pageContext.request.contextPath}/student/events"
             style="text-decoration: none; color: #5b21b6; font-weight: 700; margin-bottom: 18px; display: inline-block;">
            &larr; Back to Events
          </a>

          <%-- Club Badge --%>
          <span class="ticket-badge">
            <c:out value="${not empty event.clubName ? event.clubName : event.status}"/>
          </span>

          <%-- Event Title --%>
          <h1 class="event-hero-title"><c:out value="${event.title}"/></h1>

          <%-- Event Description --%>
          <p class="event-long-description">
            <c:out value="${not empty event.description ? event.description : 'Join this campus session via U-CONNECT.'}"/>
          </p>

          <%-- Info Box: Date/Time, Venue, Seat Availability --%>
          <div class="event-info-section">
            <div class="info-item">
              <span class="info-label">Date &amp; Time</span>
              <span class="info-value">
                <fmt:formatDate value="${event.eventStart}" pattern="EEE, d MMM yyyy 'at' HH:mm"/>
              </span>
            </div>

            <div class="info-item">
              <span class="info-label">Venue</span>
              <span class="info-value">
                <c:out value="${not empty event.venueName ? event.venueName : 'Campus Venue'}"/>
              </span>
            </div>

            <div class="info-item">
              <span class="info-label">Availability</span>
              <span class="info-value">
                <c:choose>
                  <c:when test="${event.seatsAvailable > 0}">
                    ${event.seatsAvailable} / ${event.capacity} seats left
                  </c:when>
                  <c:when test="${event.waitlistEnabled}">
                    Full (Waitlist Open)
                  </c:when>
                  <c:otherwise>
                    Full (Closed)
                  </c:otherwise>
                </c:choose>
              </span>
            </div>
          </div>

          <%-- Registration Form -> posts eventId to BookingServlet (/student/book) --%>
          <c:choose>
            <c:when test="${event.status == 'CANCELLED' || event.status == 'COMPLETED'}">
              <button type="button" class="btn-register-now" disabled style="opacity: 0.55; cursor: not-allowed;">
                Event ${event.status}
              </button>
            </c:when>
            <c:when test="${event.seatsAvailable > 0}">
              <form action="${pageContext.request.contextPath}/student/book" method="POST" class="registration-form">
                <input type="hidden" name="eventId" value="${event.eventId}">
                <button type="submit" class="btn-register-now">Register Now</button>
              </form>
              <p class="waitlist-notice">Instant confirmation. Waitlist will automatically trigger if capacity fills up.</p>
            </c:when>
            <c:when test="${event.waitlistEnabled}">
              <form action="${pageContext.request.contextPath}/student/book" method="POST" class="registration-form">
                <input type="hidden" name="eventId" value="${event.eventId}">
                <button type="submit" class="btn-register-now">Join Waitlist</button>
              </form>
              <p class="waitlist-notice">All seats are currently taken. Join the waitlist to get auto-upgraded if a seat opens.</p>
            </c:when>
            <c:otherwise>
              <button type="button" class="btn-register-now" disabled style="opacity: 0.55; cursor: not-allowed;">
                Registration Full
              </button>
            </c:otherwise>
          </c:choose>

        </div>
      </c:when>

      <c:otherwise>
        <p>Event not found. <a href="${pageContext.request.contextPath}/student/events">Return to Events</a></p>
      </c:otherwise>
    </c:choose>

  </main>

  <footer id="contact" class="footer">
    <div class="container"><small>&copy; 2026 U CONNECT. All rights reserved.</small></div>
  </footer>

</body>
</html>