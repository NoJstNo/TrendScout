package trendscout;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
        "jdbc:mysql://localhost:3306/trendscout_db";

    private static final String USER = "root";

    private static final String PASSWORD = "p@ssword";

    public static Connection getConnection() {

        try {
            Connection connection =
                DriverManager.getConnection(URL, USER, PASSWORD);

            System.out.println("Connected to TrendScout database!");
            return connection;

        } catch (SQLException e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
            return null;
        }
    }
}