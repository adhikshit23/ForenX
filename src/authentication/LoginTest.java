package authentication;

import java.sql.SQLException;
import models.User;

public class LoginTest {

    public static void main(String[] args) {

        System.out.println("--- LOGIN TEST ---");

        boolean result;
        try {
            result = LoginService.login(
                    "auth_test_user",
                    "Test@12345"
            );
        } catch (SQLException e) {
            System.err.println("Database Error: " + e.getMessage());
            return;
        }

        System.out.println("Login Successful: " + result);

        if (result) {
            User user = Login.getCurrentUser();

            System.out.println("Logged In User: " + user.getUsername());
            System.out.println("User Role: " + user.getRole());
        }

        LoginService.logout();

        System.out.println("User Logged Out: " + !Login.isLoggedIn());
    }
}