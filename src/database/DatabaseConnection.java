package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    public static Connection getConnection() throws SQLException {
        String password = System.getenv("DB_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new SQLException(
                    "Database password is missing. Set DB_PASSWORD before launching Java.");
        }
        String url = setting("DB_URL", "jdbc:mysql://localhost:3306/digital_evidence_db");
        Properties options = new Properties();
        options.setProperty("user", setting("DB_USER", "root"));
        options.setProperty("password", password);
        options.setProperty("connectTimeout", "5000");
        options.setProperty("socketTimeout", "15000");
        return DriverManager.getConnection(url, options);
    }

    private static String setting(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
