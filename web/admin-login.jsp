<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>U-CONNECT - Staff Login</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login-role.css">
</head>
<body>

    <div class="split-container">

        <!-- Left Brand / Info Panel (Admin Theme) -->
        <div class="left-panel admin-bg">
            <div class="brand-badge">U-CONNECT</div>
            <h1>Manage Events &amp; Attendance.</h1>
            <p>Create new club workshops, oversee seat capacities, review turnouts, and monitor venue utilization effortlessly.</p>
        </div>

        <!-- Right Form Panel -->
        <div class="right-panel">
            <div class="form-box">
                <h2>Staff Login</h2>
                <p class="subtitle">Authorized committee &amp; admin access only.</p>
          
                 <!-- error or succes message -->
                <c:if test="${not empty error}">
                    <p style="color: #dc2626; margin-bottom: 12px; font-weight: 500;">${error}</p>
                </c:if>
                <c:if test="${not empty success}">
                    <p style="color: #16a34a; margin-bottom: 12px; font-weight: 500;">${success}</p>
                </c:if>

                <form id="loginForm" action="${pageContext.request.contextPath}/login" method="POST">

                    <!-- Role picker  -->
                    <div class="role-picker" role="radiogroup" aria-labelledby="roleLegend">
                        <span class="role-legend" id="roleLegend">Log in as</span>
                        <div class="role-options">
                            <input type="radio" name="role" id="role-admin" value="admin" checked>
                            <label for="role-admin" class="role-card">
                                <strong>Admin</strong>
                                <span>View everything, cancel or delete events, manage clubs and venues</span>
                            </label>

                            <input type="radio" name="role" id="role-committee" value="committee">
                            <label for="role-committee" class="role-card">
                                <strong>Committee</strong>
                                <span>Create and edit events, update attendance</span>
                            </label>
                        </div>
                    </div>

                    <div class="input-group">
                        <label for="username">Username</label>
                        <input type="text" id="username" name="username" placeholder="e.g. admin_cs" required>
                    </div>

                    <div class="input-group">
                        <label for="password">Password</label>
                        <input type="password" id="password" name="password" placeholder="••••••••" required>
                    </div>

                    <button type="submit" class="submit-btn admin-btn">Log in</button>
                </form>

                <div class="footer-links">
                    Looking for student portal? <a href="${pageContext.request.contextPath}/student-login.jsp">Log in here</a><br>
                    New here? <a href="${pageContext.request.contextPath}/register.jsp">Create an account</a>
                </div>
            </div>
        </div>

    </div>

</body>
</html>