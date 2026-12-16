package authentication;

import exceptions.InvalidUserException;
import models.User;
import security.PasswordManager;

public class Register {

    public static User registerUser(
            String username,
            String password,
            String role) throws InvalidUserException {

        if (username == null || username.trim().isEmpty()) {
            throw new InvalidUserException(
                    "Username cannot be empty."
            );
        }

        if (password == null || password.length() < 6) {
            throw new InvalidUserException(
                    "Password must contain at least 6 characters."
            );
        }

        if (role == null || role.trim().isEmpty()) {
            throw new InvalidUserException(
                    "Role cannot be empty."
            );
        }

        role = role.trim().toUpperCase();

        if (!role.equals("INVESTIGATOR")
                && !role.equals("FORENSIC_EXPERT")) {

            throw new InvalidUserException(
                    "Invalid role."
            );
        }

        String passwordHash =
                PasswordManager.hashPassword(password);

        String status = "PENDING";

        return new User(
                username.trim(),
                passwordHash,
                role,
                status
        );
    }
}