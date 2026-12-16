
package authentication;

import database.UserDAO;
import java.sql.SQLException;
import models.User;
import security.PasswordManager;

public class AdminSetup {

    public static void main(String[] args) {

        String username = "project_admin";
        String password = "Admin@12345";

        String hashedPassword =
                PasswordManager.hashPassword(password);

        User admin = new User(
                username,
                hashedPassword,
                "ADMIN",
                "APPROVED"
        );

        UserDAO userDAO = new UserDAO();

        try {
            boolean result = userDAO.insertUser(admin);

            if (result) {
                System.out.println("Admin account created successfully!");
                System.out.println("Username: " + username);
            } else {
                System.out.println("Admin account creation failed.");
            }

        } catch (SQLException e) {
            System.err.println("Database Error: " + e.getMessage());
        }
    }
}
