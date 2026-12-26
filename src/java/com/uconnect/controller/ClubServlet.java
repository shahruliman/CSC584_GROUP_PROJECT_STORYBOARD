package com.uconnect.controller;

import com.uconnect.bean.Club;
import com.uconnect.util.DBConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "ClubServlet", urlPatterns = {"/clubs"})
public class ClubServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        if ("edit".equals(action)) {
            int clubId = Integer.parseInt(request.getParameter("id"));
            request.setAttribute("club", findById(clubId));
        }

        request.setAttribute("clubs", findAll());
        request.getRequestDispatcher("/WEB-INF/jsp/committee/clubs.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        HttpSession session = request.getSession(false);

        try {
            if ("create".equals(action)) {
                Club c = new Club();
                c.setClubName(request.getParameter("clubName"));
                c.setDescription(request.getParameter("description"));
                c.setCategory(request.getParameter("category"));

                if (!insert(c) && session != null) {
                    session.setAttribute("error", "Failed to create club (name may already exist).");
                }
            } else if ("update".equals(action)) {
                Club c = new Club();
                c.setClubId(Integer.parseInt(request.getParameter("clubId")));
                c.setClubName(request.getParameter("clubName"));
                c.setDescription(request.getParameter("description"));
                c.setCategory(request.getParameter("category"));

                if (!update(c) && session != null) {
                    session.setAttribute("error", "Failed to update club.");
                }
            } else if ("delete".equals(action)) {
                int clubId = Integer.parseInt(request.getParameter("clubId"));
                if (!delete(clubId) && session != null) {
                    session.setAttribute("error", "Cannot delete club (it may still be linked to existing events).");
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            if (session != null) {
                session.setAttribute("error", "Error processing club request: " + ex.getMessage());
            }
        }

        response.sendRedirect(request.getContextPath() + "/clubs");
    }

    // --- Helper JDBC methods (matching Club.java & CLUB table) ---

    private Club mapRow(ResultSet rs) throws SQLException {
        Club c = new Club();
        c.setClubId(rs.getInt("club_id"));
        c.setClubName(rs.getString("club_name"));
        c.setDescription(rs.getString("description"));
        c.setCategory(rs.getString("category"));
        c.setCreatedAt(rs.getTimestamp("created_at"));
        return c;
    }

    private List<Club> findAll() {
        List<Club> list = new ArrayList<>();
        String sql = "SELECT * FROM CLUB ORDER BY club_name ASC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }

    private Club findById(int clubId) {
        String sql = "SELECT * FROM CLUB WHERE club_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, clubId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    private boolean insert(Club c) {
        String sql = "INSERT INTO CLUB (club_name, description, category) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, c.getClubName());
            ps.setString(2, c.getDescription());
            ps.setString(3, c.getCategory());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    private boolean update(Club c) {
        String sql = "UPDATE CLUB SET club_name = ?, description = ?, category = ? WHERE club_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, c.getClubName());
            ps.setString(2, c.getDescription());
            ps.setString(3, c.getCategory());
            ps.setInt(4, c.getClubId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    private boolean delete(int clubId) {
        String sql = "DELETE FROM CLUB WHERE club_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, clubId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }
}