package com.uconnect.controller;

import com.uconnect.util.DBConnection;
import com.uconnect.util.PasswordUtil;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || password == null || username.trim().isEmpty() || password.isEmpty()) {
            request.setAttribute("error", "Please enter your username and password.");
            request.getRequestDispatcher("/student-login.jsp").forward(request, response);
            return;
        }

        String loginId = username.trim();
        String hashedPassword = PasswordUtil.hashPassword(password);

        try (Connection conn = DBConnection.getConnection()) {

            // 1. Check in ADMIN table
            if (checkUser(conn, "SELECT admin_id, full_name, email FROM ADMIN WHERE email = ? AND password_hash = ?",
                    loginId, hashedPassword, "ADMIN", request)) {
                response.sendRedirect(request.getContextPath() + "/html/admin-dashboard.html");
                return;
            }

            // 2. Check in COMMITTEE table
            if (checkUser(conn, "SELECT committee_id, full_name, email FROM COMMITTEE WHERE email = ? AND password_hash = ?",
                    loginId, hashedPassword, "COMMITTEE", request)) {
                response.sendRedirect(request.getContextPath() + "/html/committee-dashboard.html");
                return;
            }

            // 3. Check in STUDENT table (boleh login guna username/student_no ATAU email)
            if (checkStudent(conn, loginId, hashedPassword, request)) {
                request.getRequestDispatcher("/WEB-INF/jsp/student/homepage.jsp").forward(request, response);
                return;
            }

            request.setAttribute("error", "Invalid username or password.");
            request.getRequestDispatcher("/student-login.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "System error: " + e.getMessage());
            request.getRequestDispatcher("/student-login.jsp").forward(request, response);
        }
    }

    private boolean checkStudent(Connection conn, String loginId, String hashedPassword,
                                 HttpServletRequest request) throws Exception {
        String sql = "SELECT student_id, full_name, email FROM STUDENT "
                + "WHERE (email = ? OR student_no = ?) AND password_hash = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loginId);
            ps.setString(2, loginId);
            ps.setString(3, hashedPassword);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    setSession(request, rs, "STUDENT");
                    return true;
                }
            }
        }
        return false;
    }

    private boolean checkUser(Connection conn, String sql, String loginId, String hashedPassword,
                              String role, HttpServletRequest request) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loginId);
            ps.setString(2, hashedPassword);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    setSession(request, rs, role);
                    return true;
                }
            }
        }
        return false;
    }

    private void setSession(HttpServletRequest request, ResultSet rs, String role) throws Exception {
        HttpSession session = request.getSession(true);
        session.setAttribute("userId", rs.getInt(1));
        session.setAttribute("fullName", rs.getString("full_name"));
        session.setAttribute("email", rs.getString("email"));
        session.setAttribute("role", role);
        session.setAttribute("user", rs.getString("email"));
    }
}