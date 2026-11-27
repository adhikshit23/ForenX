package authentication;

import models.User;

public class Login {

    private static User currentUser;

    // Set the currently logged-in user
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    // Get the currently logged-in user
    public static User getCurrentUser() {
        return currentUser;
    }

    // Check whether a user is currently logged in
    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    // Get the role of the currently logged-in user
    public static String getCurrentUserRole() {
        if (currentUser == null) {
            return null;
        }

        return currentUser.getRole();
    }

    // Logout the current user
    public static void logout() {
        currentUser = null;
    }
}