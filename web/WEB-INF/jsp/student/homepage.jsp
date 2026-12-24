<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>U CONNECT - Home</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/homepage.css">
</head>
<body>

  <!-- Shared Student Navbar -->
  <%@include file="/WEB-INF/jsp/includes/student-nav.jspf"%>

  <!-- Hero Section with Background Video -->
  <div class="hero-video-container">
    <video autoplay muted loop playsinline class="bg-video">
      <source src="${pageContext.request.contextPath}/pic/move.mp4" type="video/mp4">
    </video>

    <!-- Dark Overlay -->
    <div class="video-overlay"></div>

    <!-- Hero Content -->
    <div class="hero-content">
      <h1>U CONNECT IS TO PROVIDE A SEAMLESS CONNECTION BETWEEN STUDENTS AND EVENT TICKETING</h1>
      <div class="hero-buttons">
        <a href="${pageContext.request.contextPath}/student/events" class="btn-main">Join Event</a>
      </div>
    </div>
  </div>

  <!-- Upcoming Events Section -->
  <section class="upcoming-section">
    <div class="upcoming-header">
      <div>
        <h2>Upcoming Events</h2>
        <p>Explore upcoming workshops, programs, and campus activities</p>
      </div>
    </div>

    <div class="upcoming-events-square-box">
      <div class="square-box-header"></div>

      <div class="event-list-stack">
        <c:choose>
          <c:when test="${not empty upcomingEvents}">
            <c:forEach var="ev" items="${upcomingEvents}" begin="0" end="3">
              <a href="${pageContext.request.contextPath}/student/event-detail?id=${ev.eventId}" class="square-event-item">
                <!-- LEFT: Purple Puzzle-Style Date Box -->
                <div class="date-box">
                  <span class="date-day"><fmt:formatDate value="${ev.eventDate}" pattern="dd"/></span>
                  <span class="date-month"><fmt:formatDate value="${ev.eventDate}" pattern="MMM"/></span>
                </div>

                <!-- RIGHT: Event Info Details -->
                <div class="item-content-right">
                  <div class="item-top-row">
                    <span class="item-badge"><c:out value="${ev.clubName}"/></span>
                    <span class="item-seats">
                      <c:choose>
                        <c:when test="${ev.availableSeats > 0}">
                          ${ev.availableSeats} seats left
                        </c:when>
                        <c:otherwise>
                          Full (Waitlist)
                        </c:otherwise>
                      </c:choose>
                    </span>
                  </div>
                  <h4 class="item-title"><c:out value="${ev.title}"/></h4>
                  <p class="item-meta">${ev.eventTime} | <c:out value="${ev.venueName}"/></p>
                </div>
              </a>
            </c:forEach>
          </c:when>
          <c:otherwise>
            <p style="padding: 20px; text-align: center;">No upcoming events right now. Check back soon!</p>
          </c:otherwise>
        </c:choose>

        <a href="${pageContext.request.contextPath}/student/events" class="view-all-link">View All</a>
      </div>
    </div>
  </section>

  <!-- Full-Width Transition Bar -->
  <div class="transition-divider-bar">
    <div class="transition-inner">
      <span>STAY CONNECTED WITH US</span>
    </div>
  </div>

  <!-- Full-Width Editorial About Section -->
  <section class="editorial-about-section">
    <div class="editorial-container">
      <div class="editorial-left">
        <h2 class="editorial-title">
          A seamless gateway<br>
          —by students, for campus
        </h2>
      </div>

      <div class="editorial-right">
        <p class="editorial-lead">
          We believe campus event ticketing should be effortless. U CONNECT eliminates paper registration hurdles, manual check-ins, and fragmented announcements into one single digital hub.
        </p>

        <div class="editorial-points">
          <div class="point-row">
            <span class="point-num">01</span>
            <div class="point-text">
              <h4>Instant Mobile Passes</h4>
              <p>Generate digital tickets directly into your student portal with automated seat allocation.</p>
            </div>
          </div>

          <div class="point-row">
            <span class="point-num">02</span>
            <div class="point-text">
              <h4>Smart Waitlist Upgrades</h4>
              <p>When an event reaches full capacity, cancellations trigger automatic upgrades for queued students.</p>
            </div>
          </div>

          <div class="point-row">
            <span class="point-num">03</span>
            <div class="point-text">
              <h4>Real-Time Club Insights</h4>
              <p>Empowering organizers and university admins with venue utilization and turnout metrics.</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </section>

  <!-- MY TICKET FEATURES SECTION -->
  <section class="ticket-features-section">
    <div class="tf-heading reveal-up">
      <h2>Organize your ticket</h2>
      <p>Everything about your event passes, in one place.</p>
    </div>

    <div class="tf-layout">
      <!-- LEFT CARDS -->
      <div class="tf-col">
        <div class="tf-card reveal-up">
          <span class="tf-num">01</span>
          <h4>All Tickets in One Place</h4>
          <p>See every ticket you have registered for, neatly listed with date, time and venue.</p>
        </div>
        <div class="tf-card tf-offset reveal-up">
          <span class="tf-num">02</span>
          <h4>Full Ticket History</h4>
          <p>Look back at past events you attended and keep a record of your campus activity.</p>
        </div>
      </div>

      <!-- CENTER: ROTATING TEXT + CIRCLE PICTURE -->
      <div class="tf-center reveal-up">
        <svg class="tf-ring" viewBox="0 0 400 400" aria-hidden="true">
          <defs>
            <path id="ringPath" d="M 200,200 m -170,0 a 170,170 0 1,1 340,0 a 170,170 0 1,1 -340,0"/>
          </defs>
          <text>
            <textPath href="#ringPath" textLength="1055" lengthAdjust="spacing">
              U CONNECT • U CONNECT • U CONNECT • U CONNECT •
            </textPath>
          </text>
        </svg>
        <img src="${pageContext.request.contextPath}/pic/about.jpg" alt="U CONNECT" class="tf-photo">
      </div>

      <!-- RIGHT CARDS -->
      <div class="tf-col">
        <div class="tf-card reveal-up">
          <span class="tf-num">03</span>
          <h4>Digital Pass</h4>
          <p>Open your pass on your phone and show it at the entrance. No printing needed.</p>
        </div>
        <div class="tf-card reveal-up">
          <span class="tf-num">04</span>
          <h4>Manage &amp; Cancel Easily</h4>
          <p>Cancel a booking anytime and free your seat for the next student on the waitlist.</p>
        </div>
      </div>
    </div>

    <div class="tf-btn-wrap">
      <a href="${pageContext.request.contextPath}/student/tickets" class="tf-btn">Go to My Ticket</a>
    </div>
  </section>

  <!-- Footer -->
  <footer id="contact" class="footer">
    <div class="container"><small>&copy; 2026 U CONNECT. All rights reserved.</small></div>
  </footer>

  <script src="${pageContext.request.contextPath}/js/headeranimation.js" type="text/javascript"></script>

</body>
</html>