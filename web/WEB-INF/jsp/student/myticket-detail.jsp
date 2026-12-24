<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>U CONNECT - Digital Ticket Pass</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/myticket-detail.css">
</head>
<body>

  <%-- Shared Student Navbar --%>
  <%@include file="/WEB-INF/jsp/includes/student-nav.jspf"%>

  <section class="upcoming-section" style="padding-top: 130px;">
    <div class="upcoming-header">
      <h2 style="font-size: 52px;">Digital Event Pass</h2>
      <p>Present this digital pass at the venue entrance for attendance check-in</p>
      <a href="${pageContext.request.contextPath}/student/tickets"
         style="margin-top: 14px; color: #5b21b6; font-weight: 700; text-decoration: none;">
        &larr; Back to My Tickets
      </a>
    </div>

    <c:choose>
      <c:when test="${not empty ticket}">
        <div class="upcoming-content-layout" style="display: flex; justify-content: center;">

          <%-- Featured Vertical Digital Ticket Card --%>
          <div class="featured-ticket-card">
            <div class="ticket-top">
              <div class="ticket-logo">U CONNECT</div>
              <div class="ticket-badge-triangle">&#9650; <c:out value="${ticket.bookingStatus}"/></div>
            </div>

            <div class="ticket-title-group">
              <span class="ticket-title-line1"><c:out value="${ticket.title}"/></span>
              <span class="ticket-title-line2" style="font-size: 18px; font-weight: 700; letter-spacing: 0; margin-top: 10px; opacity: 0.9;">
                <c:out value="${not empty ticket.clubName ? ticket.clubName : 'Campus Event'}"/>
              </span>
            </div>

            <div class="ticket-info-block">
              <p class="ticket-location">
                <c:out value="${not empty ticket.venueName ? fn:toUpperCase(ticket.venueName) : 'CAMPUS VENUE'}"/>
              </p>
              <p class="ticket-date">
                <fmt:formatDate value="${ticket.eventStart}" pattern="dd MMM yyyy"/>
              </p>
              <p class="ticket-day" style="text-transform: uppercase;">
                <fmt:formatDate value="${ticket.eventStart}" pattern="EEEE"/>
              </p>
              <p class="ticket-time">
                <fmt:formatDate value="${ticket.eventStart}" pattern="hh:mm a"/> ONWARDS
              </p>
              <p style="margin-top: 12px; font-size: 14px; opacity: 0.9;">
                HOLDER: <c:out value="${sessionScope.fullName}"/>
              </p>
            </div>

            <div class="ticket-divider-notch"></div>

            <div class="ticket-bottom">
              <div class="ticket-rsvp-text">
                <span style="font-size: 13px; font-weight: 700; letter-spacing: 1.5px; opacity: 0.85;">TICKET ID</span>
                <span style="font-size: 26px;"><c:out value="${ticket.ticketCode}"/></span>
              </div>
              <div class="ticket-circles">
                <div class="circle-outline"></div>
                <div class="circle-solid"></div>
              </div>
            </div>
          </div>

        </div>
      </c:when>

      <c:otherwise>
        <p style="text-align: center; font-size: 18px;">
          Ticket not found. <a href="${pageContext.request.contextPath}/student/tickets">Return to My Tickets</a>
        </p>
      </c:otherwise>
    </c:choose>
  </section>

</body>
</html>