package models;

/**
 * User model class for the Secure Digital Evidence & Investigation Management System.
 * Stores user information with proper encapsulation.
 * Roles: Admin, Investigator, Forensic Expert.
 */
public class User {

    // ── Private fields (encapsulation) ──────────────────────────────────
    private int userId;
    private String name;
    private String email;
    private String password;
    private String role; // "Admin", "Investigator", "Forensic Expert"

    // ── Static counter for auto-generating user IDs ─────────────────────
    private static int idCounter = 1000;

    // ── Valid roles ─────────────────────────────────────────────────────
    public static final String ROLE_ADMIN = "Admin";
    public static final String ROLE_INVESTIGATOR = "Investigator";
    public static final String ROLE_FORENSIC_EXPERT = "Forensic Expert";

    // ── Constructors ────────────────────────────────────────────────────

    /** Default constructor. */
    public User() {
        this.userId = ++idCounter;
    }

    /**
     * Parameterised constructor – creates a user with all details.
     *
     * @param name     Full name of the user
     * @param email    Email address (used as the login identifier)
     * @param password Plain-text password (hashed before storage in production)
     * @param role     One of Admin / Investigator / Forensic Expert
     */
    public User(String name, String email, String password, String role) {
        this.userId = ++idCounter;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    /**
     * Full constructor including userId (useful when loading from database).
     *
     * @param userId   Existing user ID from the database
     * @param name     Full name
     * @param email    Email address
     * @param password Password
     * @param role     Role string
     */
    public User(int userId, String name, String email, String password, String role) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // ── Getters ─────────────────────────────────────────────────────────

    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    // ── Setters ─────────────────────────────────────────────────────────

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Sets the role after validating it against the allowed values.
     *
     * @param role Must be Admin, Investigator, or Forensic Expert
     * @throws IllegalArgumentException if the role is invalid
     */
    public void setRole(String role) {
        if (!isValidRole(role)) {
            throw new IllegalArgumentException(
                "Invalid role: " + role +
                ". Allowed roles: Admin, Investigator, Forensic Expert.");
        }
        this.role = role;
    }

    // ── Utility methods ─────────────────────────────────────────────────

    /**
     * Checks whether the given role string is one of the valid roles.
     *
     * @param role Role to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidRole(String role) {
        return ROLE_ADMIN.equalsIgnoreCase(role)
            || ROLE_INVESTIGATOR.equalsIgnoreCase(role)
            || ROLE_FORENSIC_EXPERT.equalsIgnoreCase(role);
    }

    @Override
    public String toString() {
        return "User{"
             + "userId=" + userId
             + ", name='" + name + '\''
             + ", email='" + email + '\''
             + ", role='" + role + '\''
             + '}';
    }
}
