package com.uconnect.controller;

import com.uconnect.util.DBConnection;
import com.uconnect.util.PasswordUtil;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String studentNo = request.getParameter("student_no");
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String program = request.getParameter("program");
        String phone = request.getParameter("phone");

        // 1. Validate required fields
        if (isBlank(name) || isBlank(email) || isBlank(password)) {
            request.setAttribute("errMessage", "All fields are required.");
            RequestDispatcher rd = request.getRequestDispatcher("/student-register.jsp");
            rd.forward(request, response);
            return;
        }

        // Auto-generate student_no if form does not send it yet
        if (isBlank(studentNo)) {
            studentNo = "STU" + (System.currentTimeMillis() % 10000000L);
        }

        // 2. Hash password using existing PasswordUtil
        String hashedPassword = PasswordUtil.hashPassword(password);

        try (Connection conn = DBConnection.getConnection()) {

            // 3. Check if email or student_no already exists
            String checkSql = "SELECT COUNT(*) FROM STUDENT WHERE email = ? OR student_no = ?";
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setString(1, email.trim());
                checkPs.setString(2, studentNo.trim());
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        request.setAttribute("errMessage", "Email or Student ID is already registered.");
                        RequestDispatcher rd = request.getRequestDispatcher("/student-register.jsp");
                        rd.forward(request, response);
                        return;
                    }
                }
            }

            // 4. Insert new student into STUDENT table (student_id auto-generates)
            String insertSql = "INSERT INTO STUDENT (student_no, full_name, email, password_hash, program, phone) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                insertPs.setString(1, studentNo.trim());
                insertPs.setString(2, name.trim());
                insertPs.setString(3, email.trim());
                insertPs.setString(4, hashedPassword);
                insertPs.setString(5, program != null ? program.trim() : "");
                insertPs.setString(6, phone != null ? phone.trim() : "");
                insertPs.executeUpdate();
            }

            // 5. Redirect to login page with success message
            request.setAttribute("successMessage", "Registration successful! Please log in.");
            RequestDispatcher rd = request.getRequestDispatcher("/student-login.jsp");
            rd.forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errMessage", "System error: " + e.getMessage());
            RequestDispatcher rd = request.getRequestDispatcher("/student-register.jsp");
            rd.forward(request, response);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}