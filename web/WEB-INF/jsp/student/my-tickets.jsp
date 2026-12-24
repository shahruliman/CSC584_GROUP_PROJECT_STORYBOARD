<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>U CONNECT - My Ticket</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/event.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/myticket.css">
</head>
<body>

  <%-- Shared Student Navbar --%>
  <%@include file="/WEB-INF/jsp/includes/student-nav.jspf"%>

  <main class="tp-container">

    <h1>My Tickets</h1>
    <p class="tp-sub">Manage your event tickets, waitlist queue, and history</p>

    <%-- Flash Success / Error Messages --%>
    <c:if test="${not empty sessionScope.success}">
      <div style="padding: 14px 20px; margin-bottom: 24px; border-radius: 12px; background: #dcfce7; color: #166534; font-weight: 700;">
        <c:out value="${sessionScope.success}"/>
      </div>
      <c:remove var="success" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.error}">
      <div style="padding: 14px 20px; margin-bottom: 24px; border-radius: 12px; background: #fee2e2; color: #991b1b; font-weight: 700;">
        <c:out value="${sessionScope.error}"/>
      </div>
      <c:remove var="error" scope="session"/>
    </c:if>

    <%-- Summary Stat Cards --%>
    <div class="stats">
      <div class="stat-card">
        <span class="stat-num">${fn:length(tickets)}</span>
        <span class="stat-label">Upcoming</span>
      </div>
      <div class="stat-card">
        <span class="stat-num">${not empty attendedCount ? attendedCount : 0}</span>
        <span class="stat-label">Attended</span>
      </div>
      <div class="stat-card">
        <span class="stat-num">${not empty cancelledCount ? cancelledCount : 0}</span>
        <span class="stat-label">Cancelled</span>
      </div>
      <div class="stat-card">
        <span class="stat-num">${fn:length(waitlist)}</span>
        <span class="stat-label">Waitlist</span>
      </div>
    </div>

    <%-- UPCOMING CONFIRMED TICKETS --%>
    <section class="tp-section">
      <h2>Upcoming Tickets</h2>

      <c:choose>
        <c:when test="${not empty tickets}">
          <div class="tp-list">
            <c:forEach var="tk" items="${tickets}">
              <article class="tk">
                <div class="tk-top">
                  <span class="ticket-badge">
                    <c:out value="${not empty tk.clubName ? tk.clubName : tk.bookingStatus}"/>
                  </span>
                  <h3 class="tk-title"><c:out value="${tk.title}"/></h3>
                </div>
                <div class="tk-divider"></div>
                <div class="tk-bottom">
                  <div>
                    <span class="tk-label">Date &amp; time</span>
                    <span class="tk-value">
                      <fmt:formatDate value="${tk.eventStart}" pattern="EEE, d MMM yyyy 'at' HH:mm"/>
                    </span>
                  </div>
                  <div>
                    <span class="tk-label">Venue</span>
                    <span class="tk-value">
                      <c:out value="${not empty tk.venueName ? tk.venueName : 'Campus Venue'}"/>
                    </span>
                  </div>
                  <div>
                    <span class="tk-label">Ticket ID</span>
                    <span class="tk-value"><c:out value="${tk.ticketCode}"/></span>
                  </div>
                  <div class="tk-actions">
                    <a href="${pageContext.request.contextPath}/student/ticket-detail?id=${tk.registrationId}"
                       class="btn-mini" style="text-decoration: none;">View</a>

                    <form action="${pageContext.request.contextPath}/student/book" method="POST"
                          style="margin: 0;"
                          onsubmit="return confirm('Cancel this ticket? If another student is on the waitlist, they will be promoted automatically.');">
                      <input type="hidden" name="action" value="cancel">
                      <input type="hidden" name="registrationId" value="${tk.registrationId}">
                      <button type="submit" class="btn-mini outline">Cancel</button>
                    </form>
                  </div>
                </div>
              </article>
            </c:forEach>
          </div>
        </c:when>
        <c:otherwise>
          <p class="empty">
            No confirmed tickets yet. <a href="${pageContext.request.contextPath}/student/events">Browse events</a>
          </p>
        </c:otherwise>
      </c:choose>
    </section>

    <%-- WAITLIST QUEUE SECTION --%>
    <c:if test="${not empty waitlist}">
      <section class="tp-section">
        <h2>Waitlist Queue</h2>
        <p class="tp-sub">You will be automatically upgraded to a confirmed ticket when a seat opens</p>

        <div class="tp-list">
          <c:forEach var="wl" items="${waitlist}">
            <article class="tk">
              <div class="tk-top">
                <span class="ticket-badge">WAITLIST &bull; QUEUE #${wl.queuePosition}</span>
                <h3 class="tk-title"><c:out value="${wl.title}"/></h3>
              </div>
              <div class="tk-divider"></div>
              <div class="tk-bottom">
                <div>
                  <span class="tk-label">Date &amp; time</span>
                  <span class="tk-value">
                    <fmt:formatDate value="${wl.eventStart}" pattern="EEE, d MMM yyyy 'at' HH:mm"/>
                  </span>
                </div>
                <div>
                  <span class="tk-label">Venue</span>
                  <span class="tk-value">
                    <c:out value="${not empty wl.venueName ? wl.venueName : 'Campus Venue'}"/>
                  </span>
                </div>
                <div>
                  <span class="tk-label">Status</span>
                  <span class="tk-value" style="color: #7c3aed;"><c:out value="${wl.waitlistStatus}"/></span>
                </div>
              </div>
            </article>
          </c:forEach>
        </div>
      </section>
    </c:if>

    <%-- TICKET HISTORY TABLE --%>
    <section class="tp-section">
      <div class="section-head">
        <div>
          <h2>Ticket History</h2>
          <p class="tp-sub">Your past and cancelled tickets</p>
        </div>
        <select class="status-select" id="historyFilter" onchange="filterHistory()">
          <option value="all">All status</option>
          <option value="attended">Attended</option>
          <option value="missed">Missed</option>
          <option value="cancelled">Cancelled</option>
        </select>
      </div>

      <div class="glass-panel table-wrap">
        <c:choose>
          <c:when test="${not empty history}">
            <table class="history-table" id="historyTable">
              <thead>
                <tr>
                  <th>Ticket ID</th>
                  <th>Event</th>
                  <th>Club</th>
                  <th>Date</th>
                  <th>Venue</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="h" items="${history}">
                  <tr data-status="${h.pillClass}">
                    <td><c:out value="${h.ticketCode}"/></td>
                    <td><c:out value="${h.title}"/></td>
                    <td><c:out value="${not empty h.clubName ? h.clubName : '-'}"/></td>
                    <td><fmt:formatDate value="${h.eventStart}" pattern="EEE, d MMM yyyy"/></td>
                    <td><c:out value="${not empty h.venueName ? h.venueName : '-'}"/></td>
                    <td><span class="pill ${h.pillClass}"><c:out value="${h.historyStatus}"/></span></td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </c:when>
          <c:otherwise>
            <p class="empty" style="margin: 0;">No past or cancelled tickets yet.</p>
          </c:otherwise>
        </c:choose>
      </div>
    </section>

  </main>

  <footer id="contact" class="footer">
    <div class="container"><small>&copy; 2026 U CONNECT. All rights reserved.</small></div>
  </footer>

  <script>
    function filterHistory() {
      var val = document.getElementById('historyFilter').value;
      var rows = document.querySelectorAll('#historyTable tbody tr');
      for (var i = 0; i < rows.length; i++) {
        var st = rows[i].getAttribute('data-status');
        rows[i].style.display = (val === 'all' || st === val) ? '' : 'none';
      }
    }
  </script>

</body>
</html>