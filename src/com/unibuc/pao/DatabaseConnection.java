package com.unibuc.pao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:oracle:thin:@//localhost:1521/RAZVANDB";
    private static final String USER = "system";
    private static final String PASSWORD = "system";

    static {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            //System.out.println("Database connection established");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
