package com.uconnect.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String DRIVER = "org.apache.derby.jdbc.ClientDriver";
    private static final String URL    = "jdbc:derby://localhost:1527/uconnectdb";
    private static final String USER   = "app";
    private static final String PASS   = "app";

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Derby driver not found. Add derbyclient.jar to the project.", e);
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }
}