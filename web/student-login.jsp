<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>U-CONNECT - Student Login</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css">
</head>
<body>

    <div class="split-container">

        <!-- Left Panel (Brand / Info) -->
        <div class="left-panel student-bg">
            <div class="brand-badge">U-CONNECT</div>
            <h1>Your seat is waiting.</h1>
            <p>Book workshops and club events in seconds. If an event is full, join the waitlist and we automatically upgrade you the moment a seat opens.</p>
        </div>

        <!-- Right Panel (Login Form) -->
        <div class="right-panel">
            <div class="form-box">
                <h2>Student Login</h2>
                <p class="subtitle">Enter your credentials to access your account.</p>
              
                 <!-- untuk error and succes message -->
                <c:if test="${not empty error}">
                    <p style="color: #dc2626; margin-bottom: 12px; font-weight: 500;">${error}</p>
                </c:if>
                <c:if test="${not empty success}">
                    <p style="color: #16a34a; margin-bottom: 12px; font-weight: 500;">${success}</p>
                </c:if>

                <form action="${pageContext.request.contextPath}/login" method="POST">
                    <input type="hidden" name="role" value="student">

                    <div class="input-group">
                        <label for="username">Username</label>
                        <input type="text" id="username" name="username" placeholder="e.g. student123" required>
                    </div>

                    <div class="input-group">
                        <label for="password">Password</label>
                        <input type="password" id="password" name="password" placeholder="••••••••" required>
                    </div>

                    <button type="submit" class="submit-btn admin-btn">Log in as Student</button>
                </form>

                <div class="footer-links">
                    Are you an admin? <a href="${pageContext.request.contextPath}/admin-login.jsp">Log in here</a><br>
                    New here? <a href="${pageContext.request.contextPath}/register.jsp">Create an account</a>
                </div>
            </div>
        </div>

    </div>

</body>
</html>