<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>U-CONNECT - Create Account</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css">
</head>
<body>

    <div class="container">

        <div class="right-panel">
            <div class="form-box">
                <h2>Create an Account</h2>
                <p class="subtitle">Enter your details to create a new account.</p>

                <c:if test="${not empty error}">
                    <p style="color: #dc2626; margin-bottom: 12px; font-weight: 500;">${error}</p>
                </c:if>

                <form id="registerForm" action="${pageContext.request.contextPath}/register" method="POST">

                    <div class="input-group">
                        <label for="account-type">Account Type</label>
                        <select id="account-type" name="role" required>
                            <option value="student">Student</option>
                            <option value="committee">Committee</option>
                            <option value="admin">Admin</option>
                        </select>
                    </div>

                    <div class="input-group">
                        <label for="fullname">Full Name</label>
                        <input type="text" id="fullname" name="fullname" value="${param.fullname}" required>
                    </div>

                    <div class="input-group">
                        <label for="username">Username</label>
                        <input type="text" id="username" name="username" value="${param.username}" required>
                    </div>

                    <div class="input-group">
                        <label for="email">Email</label>
                        <input type="email" id="email" name="email" value="${param.email}" required>
                    </div>

                    <div class="input-group">
                        <label for="password">Password</label>
                        <input type="password" id="password" name="password" required>
                    </div>

                    <div class="input-group">
                        <label for="confirm">Confirm Password</label>
                        <input type="password" id="confirm" name="confirmPassword" required>
                    </div>

                    <button type="submit" class="submit-btn admin-btn">Create Account</button>
                </form>

                <div class="footer-links">
                    Already have an account?
                    <a href="${pageContext.request.contextPath}/student-login.jsp">Student Login</a> |
                    <a href="${pageContext.request.contextPath}/admin-login.jsp">Staff Login</a>
                </div>
            </div>
        </div>

    </div>

</body>
</html>