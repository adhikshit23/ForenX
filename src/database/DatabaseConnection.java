package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/digital_evidence_db";

    private static final String USER = "root";

    public static Connection getConnection() throws SQLException {

        String password = System.getenv("DB_PASSWORD");

        // Check whether database password is configured
        if (password == null || password.isBlank()) {
            throw new SQLException(
                    "Database password is missing. "
                    + "Please set the DB_PASSWORD environment variable."
            );
        }

        // Establish database connection
        return DriverManager.getConnection(
                URL,
                USER,
                password
        );
    }
}