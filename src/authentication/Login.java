package authentication;

import models.User;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Handles user login for the
 * Secure Digital Evidence & Investigation Management System.
 *
 * Verifies credentials against the shared user list
 * and returns the authenticated User on success.
 */
public class Login {

    // ── Shared user store ───────────────────────────────────────────────
    private ArrayList<User> userList;
    private Scanner scanner;

    // ── Maximum login attempts before lockout message ────────────────────
    private static final int MAX_ATTEMPTS = 3;

    // ── Constructor ─────────────────────────────────────────────────────

    /**
     * Creates a Login handler backed by the given user list.
     *
     * @param userList The shared list of registered users
     * @param scanner  The shared Scanner for console input
     */
    public Login(ArrayList<User> userList, Scanner scanner) {
        this.userList = userList;
        this.scanner = scanner;
    }

    // ── Interactive login (console) ─────────────────────────────────────

    /**
     * Interactively prompts for email and password,
     * validates credentials, and returns the authenticated user.
     * Allows up to {@value #MAX_ATTEMPTS} attempts.
     *
     * @return the authenticated User, or null if login fails
     */
    public User loginUser() {

        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║            USER LOGIN                ║");
        System.out.println("╚══════════════════════════════════════╝");

        int attempts = 0;

        while (attempts < MAX_ATTEMPTS) {
            attempts++;

            // ── Collect email ───────────────────────────────────────
            System.out.print("Enter Email    : ");
            String email = scanner.nextLine().trim();
            if (email.isEmpty()) {
                System.out.println("[ERROR] Email cannot be empty.\n");
                continue;
            }

            // ── Collect password ────────────────────────────────────
            System.out.print("Enter Password : ");
            String password = scanner.nextLine().trim();
            if (password.isEmpty()) {
                System.out.println("[ERROR] Password cannot be empty.\n");
                continue;
            }

            // ── Authenticate ────────────────────────────────────────
            User authenticatedUser = authenticate(email, password);

            if (authenticatedUser != null) {
                System.out.println("\n[SUCCESS] Login successful!");
                System.out.println("  Welcome, " + authenticatedUser.getName()
                                 + " (" + authenticatedUser.getRole() + ")");
                return authenticatedUser;
            } else {
                int remaining = MAX_ATTEMPTS - attempts;
                System.out.println("[ERROR] Invalid email or password.");
                if (remaining > 0) {
                    System.out.println("  Attempts remaining: " + remaining + "\n");
                }
            }
        }

        System.out.println("\n[LOCKED] Too many failed attempts. Please try again later.");
        return null;
    }

    // ── Programmatic login (for other modules / tests) ──────────────────

    /**
     * Authenticates a user by email and password (no console I/O).
     *
     * @param email    Email address
     * @param password Plain-text password
     * @return the matching User, or null if credentials are invalid
     */
    public User authenticate(String email, String password) {
        if (email == null || password == null) {
            return null;
        }

        for (User user : userList) {
            if (user.getEmail().equalsIgnoreCase(email.trim())
                    && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    // ── Utility ─────────────────────────────────────────────────────────

    /**
     * Checks whether a user with the given email exists in the store.
     *
     * @param email Email to look up
     * @return true if the user exists
     */
    public boolean userExists(String email) {
        if (email == null) return false;
        for (User user : userList) {
            if (user.getEmail().equalsIgnoreCase(email.trim())) {
                return true;
            }
        }
        return false;
    }
}
