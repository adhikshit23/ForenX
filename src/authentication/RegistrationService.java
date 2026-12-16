
package authentication;

import database.UserDAO;
import exceptions.InvalidUserException;
import java.sql.SQLException;
import models.User;

public class RegistrationService {

    private static final UserDAO userDAO = new UserDAO();

    // Register a new user
    public static User register(
            String username,
            String password,
            String role)
            throws InvalidUserException, SQLException {

        User user = Register.registerUser(
                username,
                password,
                role
        );

        boolean saved = userDAO.insertUser(user);

        if (!saved) {
            throw new IllegalStateException(
                    "User registration failed."
            );
        }

        System.out.println(
                "User registered successfully. User ID: "
                + user.getUserId()
        );

        return user;
    }

    // Approve a pending user
    public static void approveUser(User user)
            throws SQLException {

        if (user == null) {
            throw new IllegalArgumentException(
                    "User cannot be null."
            );
        }

        if (!"PENDING".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalStateException(
                    "Only pending users can be approved."
            );
        }

        boolean updated = userDAO.updateUserStatus(
                user.getUserId(), "APPROVED"
        );

        if (!updated) {
            throw new IllegalStateException(
                    "User approval failed."
            );
        }

        user.setStatus("APPROVED");

        System.out.println("User approved successfully.");
    }

    // Reject a pending user
    public static void rejectUser(User user)
            throws SQLException {

        if (user == null) {
            throw new IllegalArgumentException(
                    "User cannot be null."
            );
        }

        if (!"PENDING".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalStateException(
                    "Only pending users can be rejected."
            );
        }

        boolean updated = userDAO.updateUserStatus(
                user.getUserId(), "REJECTED"
        );

        if (!updated) {
            throw new IllegalStateException(
                    "User rejection failed."
            );
        }

        user.setStatus("REJECTED");

        System.out.println("User rejected successfully.");
    }
}
