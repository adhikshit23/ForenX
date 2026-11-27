package authentication;

import database.UserDAO;
import models.User;
import security.PasswordManager;

public class LoginService {

    private static final UserDAO userDAO = new UserDAO();

    // Authenticate user using database
    public static boolean login(String username, String password) {

        if (username == null || password == null
                || username.isBlank() || password.isBlank()) {
            return false;
        }

        // Fetch user from database
        User user = userDAO.getUserByUsername(username);

        if (user == null) {
            return false;
        }

        // Only approved users can login
        if (!"APPROVED".equalsIgnoreCase(user.getStatus())) {
            return false;
        }

        // Verify password
        if (!PasswordManager.verifyPassword(
                password, user.getPassword())) {
            return false;
        }

        // Create login session
        Login.setCurrentUser(user);

        return true;
    }

    // Logout current user
    public static void logout() {
        Login.logout();
    }
}