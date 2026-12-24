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

public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String fullname = request.getParameter("fullname");
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        // 1. Validate required fields
        if (isBlank(fullname) || isBlank(username) || isBlank(email) || isBlank(password)) {
            request.setAttribute("error", "All fields are required.");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
            return;
        }

        // 2. Check password match
        if (!password.equals(confirmPassword)) {
            request.setAttribute("error", "Passwords do not match.");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
            return;
        }

        String hashedPassword = PasswordUtil.hashPassword(password);

        try (Connection conn = DBConnection.getConnection()) {

            // 3. Check if email or student_no (username) already exists
            String checkSql = "SELECT COUNT(*) FROM STUDENT WHERE email = ? OR student_no = ?";
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setString(1, email.trim());
                checkPs.setString(2, username.trim());
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        request.setAttribute("error", "Email or Username is already registered.");
                        request.getRequestDispatcher("/register.jsp").forward(request, response);
                        return;
                    }
                }
            }

            // 4. Insert new student (username disimpan dalam student_no)
            String insertSql = "INSERT INTO STUDENT (student_no, full_name, email, password_hash, program, phone) "
                    + "VALUES (?, ?, ?, ?, '', '')";
            try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                insertPs.setString(1, username.trim());
                insertPs.setString(2, fullname.trim());
                insertPs.setString(3, email.trim());
                insertPs.setString(4, hashedPassword);
                insertPs.executeUpdate();
            }

            // 5. Forward ke student-login.jsp dengan mesej ${success}
            request.setAttribute("success", "Registration successful! Please log in.");
            request.getRequestDispatcher("/student-login.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "System error: " + e.getMessage());
            request.getRequestDispatcher("/register.jsp").forward(request, response);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}