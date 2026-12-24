package com.uconnect.controller;

import com.uconnect.util.PasswordUtil;
import java.io.IOException;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

      
        if (name == null || name.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            request.setAttribute("errMessage", "All fields are required.");
            RequestDispatcher rd = request.getRequestDispatcher("/student-register.jsp");
            rd.forward(request, response);
            return;
        }

       
        String hashedPassword = PasswordUtil.hashPassword(password);

        request.setAttribute("successMessage", "Registration received! Please log in.");
        RequestDispatcher rd = request.getRequestDispatcher("/student-login.jsp");
        rd.forward(request, response);
    }
}