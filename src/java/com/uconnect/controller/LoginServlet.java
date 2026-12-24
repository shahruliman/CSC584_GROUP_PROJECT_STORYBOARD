package com.uconnect.controller;

import com.uconnect.util.DBConnection;
import java.io.IOException;
import java.security.MessageDigest;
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

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (email == null || password == null || email.trim().isEmpty() || password.isEmpty()) {
            request.setAttribute("error", "Please enter your email and password.");
            request.getRequestDispatcher("/student-login.jsp").forward(request, response);
            return;
        }

        String hashedPassword = hashSHA256(password);

        try (Connection conn = DBConnection.getConnection()) {

            // 1. Check in ADMIN table
            if (checkUser(conn, "SELECT admin_id, full_name, email FROM ADMIN WHERE email = ? AND password_hash = ?",
                    email.trim(), hashedPassword, "ADMIN", request)) {
                response.sendRedirect(request.getContextPath() + "/admin/dashboard.jsp");
                return;
            }

            // 2. Check in COMMITTEE table
            if (checkUser(conn, "SELECT committee_id, full_name, email FROM COMMITTEE WHERE email = ? AND password_hash = ?",
                    email.trim(), hashedPassword, "COMMITTEE", request)) {
                response.sendRedirect(request.getContextPath() + "/committee/dashboard.jsp");
                return;
            }

            // 3. Check in STUDENT table
            if (checkUser(conn, "SELECT student_id, full_name, email FROM STUDENT WHERE email = ? AND password_hash = ?",
                    email.trim(), hashedPassword, "STUDENT", request)) {
                response.sendRedirect(request.getContextPath() + "/student/dashboard.jsp");
                return;
            }

            // If no match found in any of the three tables
            request.setAttribute("error", "Invalid email or password.");
            request.getRequestDispatcher("/student-login.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "System error: " + e.getMessage());
            request.getRequestDispatcher("/student-login.jsp").forward(request, response);
        }
    }

    private boolean checkUser(Connection conn, String sql, String email, String hashedPassword,
                              String role, HttpServletRequest request) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, hashedPassword);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    HttpSession session = request.getSession(true);
                    session.setAttribute("userId", rs.getInt(1));
                    session.setAttribute("fullName", rs.getString("full_name"));
                    session.setAttribute("email", rs.getString("email"));
                    session.setAttribute("role", role);
                    session.setAttribute("user", rs.getString("email")); // Used by AuthFilter
                    return true;
                }
            }
        }
        return false;
    }

    private String hashSHA256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}