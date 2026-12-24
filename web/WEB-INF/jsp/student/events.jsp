<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>U CONNECT - Events</title>
  

  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/event.css">
</head>
<body>

 
  <%@include file="/WEB-INF/jsp/includes/student-nav.jspf"%>

  <main class="events-container">

    <!-- Dynamic event counter using JSTL fn:length -->
    <h1>Events</h1>
    <p id="eventCounter">${fn:length(events)} events found</p>

    <!-- Flash Banners (shown after booking/waitlisting, then removed from session) -->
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

    <!-- Search & Filter Bar -->
    <div class="search-filter-bar">
      <input type="text" id="searchInput" placeholder="Search by title, club or venue">

      <select id="clubFilter">
        <option value="">All clubs</option>
      </select>

      <button type="button" class="btn-search" onclick="filterEvents()">Search</button>
      <button type="button" class="btn-reset" onclick="resetFilter()">Reset</button>
    </div>

    <%-- Event Cards Loop --%>
    <div class="events-list" id="eventsList">
      <c:choose>
        <c:when test="${not empty events}">
          <c:forEach var="ev" items="${events}">
            <a href="${pageContext.request.contextPath}/student/event-detail?id=${ev.eventId}"
               class="ticket-card"
               data-title="${fn:toLowerCase(ev.title)}"
               data-club="${fn:escapeXml(ev.clubName)}"
               data-venue="${fn:toLowerCase(ev.venueName)}">
              <div>
                <span class="ticket-badge">
                  <c:out value="${not empty ev.clubName ? ev.clubName : ev.status}"/>
                </span>
                <h3 class="ticket-title"><c:out value="${ev.title}"/></h3>
              </div>

              <div class="ticket-details">
                <p class="ticket-datetime">
                  <fmt:formatDate value="${ev.eventStart}" pattern="EEE, d MMM yyyy 'at' HH:mm"/>
                </p>
                <p class="ticket-venue">
                  <c:out value="${not empty ev.venueName ? ev.venueName : 'Campus Venue'}"/>
                </p>
                <p class="ticket-seats">
                  <c:choose>
                    <c:when test="${ev.seatsAvailable > 0}">
                      ${ev.seatsAvailable} seats left
                    </c:when>
                    <c:otherwise>
                      Full (Waitlist)
                    </c:otherwise>
                  </c:choose>
                </p>
              </div>
            </a>
          </c:forEach>
        </c:when>
        <c:otherwise>
          <p>No events available right now.</p>
        </c:otherwise>
      </c:choose>
    </div>

  </main>

  <footer id="contact" class="footer">
    <div class="container"><small>&copy; 2026 U CONNECT. All rights reserved.</small></div>
  </footer>

  <!-- Client-side Search & Club Filter -->
  <script>
    (function () {
      var cards = document.querySelectorAll('#eventsList .ticket-card');
      var select = document.getElementById('clubFilter');
      var clubs = {};
      for (var i = 0; i < cards.length; i++) {
        var c = cards[i].getAttribute('data-club');
        if (c && !clubs[c]) {
          clubs[c] = true;
          var opt = document.createElement('option');
          opt.value = c;
          opt.textContent = c;
          select.appendChild(opt);
        }
      }
    })();

    function filterEvents() {
      var q = document.getElementById('searchInput').value.toLowerCase().trim();
      var club = document.getElementById('clubFilter').value;
      var cards = document.querySelectorAll('#eventsList .ticket-card');
      var visible = 0;
      for (var i = 0; i < cards.length; i++) {
        var matchText = !q
          || (cards[i].getAttribute('data-title') || '').indexOf(q) !== -1
          || (cards[i].getAttribute('data-club') || '').toLowerCase().indexOf(q) !== -1
          || (cards[i].getAttribute('data-venue') || '').indexOf(q) !== -1;
        var matchClub = !club || cards[i].getAttribute('data-club') === club;
        cards[i].style.display = (matchText && matchClub) ? '' : 'none';
        if (matchText && matchClub) visible++;
      }
      document.getElementById('eventCounter').textContent = visible + ' events found';
    }

    function resetFilter() {
      document.getElementById('searchInput').value = '';
      document.getElementById('clubFilter').value = '';
      filterEvents();
    }
  </script>

</body>
</html>