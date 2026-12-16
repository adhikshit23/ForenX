
package authentication;

import database.UserDAO;
import java.sql.SQLException;
import models.User;
import security.PasswordManager;

public class LoginService {

    private static final UserDAO userDAO = new UserDAO();

    // Authenticate user using database
    public static boolean login(String username, String password)
            throws SQLException {

        if (username == null || password == null
                || username.isBlank() || password.isBlank()) {
            return false;
        }

        User user = userDAO.getUserByUsername(username.trim());

        if (user == null) {
            return false;
        }

        if (!"APPROVED".equalsIgnoreCase(user.getStatus())) {
            return false;
        }

        if (!PasswordManager.verifyPassword(
                password, user.getPassword())) {
            return false;
        }

        Login.setCurrentUser(user);

        return true;
    }

    // Logout current user
    public static void logout() {
        Login.logout();
    }
}
