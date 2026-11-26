package authentication;

import models.User;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Handles new-user registration for the
 * Secure Digital Evidence & Investigation Management System.
 *
 * Uses an in-memory ArrayList as the user store.
 * When Member 4 implements DatabaseConnection / JDBC,
 * the storage calls here can be swapped to database operations.
 */
public class Register {

    // ── Shared user store (in-memory, to be replaced by DB later) ───────
    private ArrayList<User> userList;
    private Scanner scanner;

    // ── Constructor ─────────────────────────────────────────────────────

    /**
     * Creates a Register handler backed by the given user list.
     *
     * @param userList The shared list that holds all registered users
     * @param scanner  The shared Scanner for console input
     */
    public Register(ArrayList<User> userList, Scanner scanner) {
        this.userList = userList;
        this.scanner = scanner;
    }

    // ── Core registration method (interactive via Scanner) ──────────────

    /**
     * Interactively collects user details from the console and
     * registers a new account if all validations pass.
     */
    public void registerUser() {

        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║        NEW USER REGISTRATION         ║");
        System.out.println("╚══════════════════════════════════════╝");

        // ── Collect name ────────────────────────────────────────────
        System.out.print("Enter Full Name : ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("[ERROR] Name cannot be empty. Registration aborted.");
            return;
        }

        // ── Collect email ───────────────────────────────────────────
        System.out.print("Enter Email     : ");
        String email = scanner.nextLine().trim();
        if (email.isEmpty() || !email.contains("@")) {
            System.out.println("[ERROR] Please enter a valid email address. Registration aborted.");
            return;
        }

        // ── Check for duplicate email ───────────────────────────────
        if (isEmailRegistered(email)) {
            System.out.println("[ERROR] An account with this email already exists.");
            return;
        }

        // ── Collect password ────────────────────────────────────────
        System.out.print("Enter Password  : ");
        String password = scanner.nextLine().trim();
        if (password.length() < 6) {
            System.out.println("[ERROR] Password must be at least 6 characters. Registration aborted.");
            return;
        }

        // ── Confirm password ────────────────────────────────────────
        System.out.print("Confirm Password: ");
        String confirmPassword = scanner.nextLine().trim();
        if (!password.equals(confirmPassword)) {
            System.out.println("[ERROR] Passwords do not match. Registration aborted.");
            return;
        }

        // ── Collect role (Admin not available here – use registerAdmin) ─
        System.out.println("\nSelect Role:");
        System.out.println("  1. Investigator");
        System.out.println("  2. Forensic Expert");
        System.out.print("Enter choice (1/2): ");
        String roleChoice = scanner.nextLine().trim();

        String role;
        switch (roleChoice) {
            case "1":
                role = User.ROLE_INVESTIGATOR;
                break;
            case "2":
                role = User.ROLE_FORENSIC_EXPERT;
                break;
            default:
                System.out.println("[ERROR] Invalid role selection. Registration aborted.");
                return;
        }

        // ── Create and store the new user ───────────────────────────
        User newUser = new User(name, email, password, role);
        userList.add(newUser);

        System.out.println("\n[SUCCESS] Registration complete!");
        System.out.println("  User ID : " + newUser.getUserId());
        System.out.println("  Name    : " + newUser.getName());
        System.out.println("  Email   : " + newUser.getEmail());
        System.out.println("  Role    : " + newUser.getRole());
    }

    // ── Programmatic registration (for other modules / tests) ───────────

    /**
     * Registers a user programmatically (no console I/O).
     *
     * @param name     Full name
     * @param email    Email address
     * @param password Password (min 6 chars)
     * @param role     Admin / Investigator / Forensic Expert
     * @return the newly created User, or null if validation fails
     */
    public User registerUser(String name, String email, String password, String role) {
        // ── Validate required fields ────────────────────────────────
        if (name == null || name.trim().isEmpty()) {
            System.out.println("[ERROR] Name is required.");
            return null;
        }
        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            System.out.println("[ERROR] A valid email is required.");
            return null;
        }
        if (password == null || password.trim().length() < 6) {
            System.out.println("[ERROR] Password must be at least 6 characters.");
            return null;
        }
        if (!User.isValidRole(role)) {
            System.out.println("[ERROR] Invalid role: " + role);
            return null;
        }
        if (isEmailRegistered(email)) {
            System.out.println("[ERROR] Email already registered: " + email);
            return null;
        }

        User newUser = new User(name.trim(), email.trim(), password, role);
        userList.add(newUser);
        System.out.println("[SUCCESS] User registered: " + newUser);
        return newUser;
    }

    // ── Helper methods ──────────────────────────────────────────────────

    /**
     * Checks whether a user with the given email already exists.
     *
     * @param email Email to look up
     * @return true if already registered
     */
    public boolean isEmailRegistered(String email) {
        for (User user : userList) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }

    // ── Admin Registration (requires existing admin credentials) ───────

    /**
     * Interactively registers a new Admin account.
     * Requires an existing admin's email and password for authorisation.
     */
    public void registerAdmin() {

        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║      ADMIN ACCOUNT REGISTRATION      ║");
        System.out.println("╚══════════════════════════════════════╝");

        // ── Verify requesting admin ─────────────────────────────────
        System.out.println("An existing Admin must authorise this registration.");
        System.out.print("Admin Email    : ");
        String adminEmail = scanner.nextLine().trim();
        System.out.print("Admin Password : ");
        String adminPass  = scanner.nextLine().trim();

        User existingAdmin = findUserByEmail(adminEmail);
        if (existingAdmin == null
                || !existingAdmin.getPassword().equals(adminPass)
                || !User.ROLE_ADMIN.equalsIgnoreCase(existingAdmin.getRole())) {
            System.out.println("[ERROR] Admin authorisation failed. Registration aborted.");
            return;
        }

        System.out.println("[OK] Admin identity verified. Proceed with new admin details.\n");

        // ── Collect new admin details ───────────────────────────────
        System.out.print("Enter Full Name : ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("[ERROR] Name cannot be empty. Registration aborted.");
            return;
        }

        System.out.print("Enter Email     : ");
        String email = scanner.nextLine().trim();
        if (email.isEmpty() || !email.contains("@")) {
            System.out.println("[ERROR] Please enter a valid email address. Registration aborted.");
            return;
        }
        if (isEmailRegistered(email)) {
            System.out.println("[ERROR] An account with this email already exists.");
            return;
        }

        System.out.print("Enter Password  : ");
        String password = scanner.nextLine().trim();
        if (password.length() < 6) {
            System.out.println("[ERROR] Password must be at least 6 characters. Registration aborted.");
            return;
        }

        System.out.print("Confirm Password: ");
        String confirmPassword = scanner.nextLine().trim();
        if (!password.equals(confirmPassword)) {
            System.out.println("[ERROR] Passwords do not match. Registration aborted.");
            return;
        }

        // ── Create admin account ────────────────────────────────────
        User newAdmin = new User(name, email, password, User.ROLE_ADMIN);
        userList.add(newAdmin);

        System.out.println("\n[SUCCESS] Admin registration complete!");
        System.out.println("  User ID : " + newAdmin.getUserId());
        System.out.println("  Name    : " + newAdmin.getName());
        System.out.println("  Email   : " + newAdmin.getEmail());
        System.out.println("  Role    : " + newAdmin.getRole());
    }

    // ── Helper methods ──────────────────────────────────────────────────

    /**
     * Finds a user by email in the user list.
     *
     * @param email Email to search for
     * @return the User if found, null otherwise
     */
    private User findUserByEmail(String email) {
        if (email == null) return null;
        for (User user : userList) {
            if (user.getEmail().equalsIgnoreCase(email.trim())) {
                return user;
            }
        }
        return null;
    }

    /**
     * Returns the shared user list (read-only intent; used by Login etc.).
     *
     * @return the ArrayList of registered users
     */
    public ArrayList<User> getUserList() {
        return userList;
    }
}
