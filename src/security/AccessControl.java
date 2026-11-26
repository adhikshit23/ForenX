package security;

import models.User;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages role-based access control (RBAC) for the
 * Secure Digital Evidence & Investigation Management System.
 *
 * <p>Permissions matrix:
 * <ul>
 *   <li><b>Admin</b> – full system access (user management, settings, reports,
 *       investigations, evidence)</li>
 *   <li><b>Investigator</b> – investigation-related features (create/view/update
 *       cases, view evidence, generate reports)</li>
 *   <li><b>Forensic Expert</b> – evidence-related features (add/view/analyse
 *       evidence, manage chain of custody, generate reports)</li>
 * </ul>
 */
public class AccessControl {

    // ── Permission constants ────────────────────────────────────────────
    // Admin permissions
    public static final String MANAGE_USERS          = "MANAGE_USERS";
    public static final String MANAGE_SYSTEM         = "MANAGE_SYSTEM";
    public static final String VIEW_AUDIT_LOGS       = "VIEW_AUDIT_LOGS";

    // Investigation permissions
    public static final String CREATE_CASE           = "CREATE_CASE";
    public static final String VIEW_CASES            = "VIEW_CASES";
    public static final String UPDATE_CASE           = "UPDATE_CASE";
    public static final String DELETE_CASE           = "DELETE_CASE";

    // Evidence permissions
    public static final String ADD_EVIDENCE          = "ADD_EVIDENCE";
    public static final String VIEW_EVIDENCE         = "VIEW_EVIDENCE";
    public static final String ANALYSE_EVIDENCE      = "ANALYSE_EVIDENCE";
    public static final String MANAGE_CHAIN_CUSTODY  = "MANAGE_CHAIN_CUSTODY";

    // Shared permissions
    public static final String GENERATE_REPORTS      = "GENERATE_REPORTS";
    public static final String VIEW_DASHBOARD        = "VIEW_DASHBOARD";

    // ── Role → Permissions map ──────────────────────────────────────────
    private static final Map<String, List<String>> rolePermissions = new HashMap<>();

    static {
        // Admin – full access
        rolePermissions.put(User.ROLE_ADMIN, Arrays.asList(
            MANAGE_USERS, MANAGE_SYSTEM, VIEW_AUDIT_LOGS,
            CREATE_CASE, VIEW_CASES, UPDATE_CASE, DELETE_CASE,
            ADD_EVIDENCE, VIEW_EVIDENCE, ANALYSE_EVIDENCE, MANAGE_CHAIN_CUSTODY,
            GENERATE_REPORTS, VIEW_DASHBOARD
        ));

        // Investigator – investigation features + read-only evidence
        rolePermissions.put(User.ROLE_INVESTIGATOR, Arrays.asList(
            CREATE_CASE, VIEW_CASES, UPDATE_CASE,
            VIEW_EVIDENCE,
            GENERATE_REPORTS, VIEW_DASHBOARD
        ));

        // Forensic Expert – evidence features
        rolePermissions.put(User.ROLE_FORENSIC_EXPERT, Arrays.asList(
            ADD_EVIDENCE, VIEW_EVIDENCE, ANALYSE_EVIDENCE, MANAGE_CHAIN_CUSTODY,
            GENERATE_REPORTS, VIEW_DASHBOARD
        ));
    }

    // ── Access-check methods ────────────────────────────────────────────

    /**
     * Checks whether a user has a specific permission.
     *
     * @param user       The authenticated user
     * @param permission The permission string to check
     * @return true if the user's role grants the permission
     */
    public static boolean hasPermission(User user, String permission) {
        if (user == null || permission == null) {
            System.out.println("[ACCESS DENIED] Invalid user or permission.");
            return false;
        }

        List<String> permissions = rolePermissions.get(user.getRole());
        if (permissions == null) {
            System.out.println("[ACCESS DENIED] Unknown role: " + user.getRole());
            return false;
        }

        return permissions.contains(permission);
    }

    /**
     * Checks permission and prints a denial message when access is refused.
     * Intended for use at the entry point of protected operations.
     *
     * @param user       The authenticated user
     * @param permission The required permission
     * @return true if access is granted
     */
    public static boolean checkAccess(User user, String permission) {
        if (hasPermission(user, permission)) {
            return true;
        }
        System.out.println("[ACCESS DENIED] " + user.getName()
                         + " (" + user.getRole()
                         + ") does not have permission: " + permission);
        return false;
    }

    // ── Role-based convenience checks ───────────────────────────────────

    /**
     * @param user User to test
     * @return true if the user is an Admin
     */
    public static boolean isAdmin(User user) {
        return user != null && User.ROLE_ADMIN.equalsIgnoreCase(user.getRole());
    }

    /**
     * @param user User to test
     * @return true if the user is an Investigator
     */
    public static boolean isInvestigator(User user) {
        return user != null && User.ROLE_INVESTIGATOR.equalsIgnoreCase(user.getRole());
    }

    /**
     * @param user User to test
     * @return true if the user is a Forensic Expert
     */
    public static boolean isForensicExpert(User user) {
        return user != null && User.ROLE_FORENSIC_EXPERT.equalsIgnoreCase(user.getRole());
    }

    // ── Display helpers ─────────────────────────────────────────────────

    /**
     * Prints every permission granted to the given user's role.
     *
     * @param user The user whose permissions to display
     */
    public static void displayPermissions(User user) {
        if (user == null) {
            System.out.println("[ERROR] No user provided.");
            return;
        }

        List<String> permissions = rolePermissions.get(user.getRole());
        if (permissions == null) {
            System.out.println("[ERROR] No permissions found for role: " + user.getRole());
            return;
        }

        System.out.println("\n── Permissions for " + user.getName()
                         + " [" + user.getRole() + "] ──");
        for (int i = 0; i < permissions.size(); i++) {
            System.out.printf("  %2d. [+] %s%n", i + 1, permissions.get(i));
        }
        System.out.println();
    }

    /**
     * Displays the role-specific menu options for the authenticated user.
     *
     * @param user The authenticated user
     */
    public static void displayRoleMenu(User user) {
        if (user == null) {
            System.out.println("[ERROR] No user logged in.");
            return;
        }

        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║      MENU – " + padRight(user.getRole(), 24) + "║");
        System.out.println("╚══════════════════════════════════════╝");

        switch (user.getRole()) {
            case "Admin":
                System.out.println("   1. Manage Users");
                System.out.println("   2. Manage System Settings");
                System.out.println("   3. View Audit Logs");
                System.out.println("   4. Create Case");
                System.out.println("   5. View Cases");
                System.out.println("   6. Update Case");
                System.out.println("   7. Delete Case");
                System.out.println("   8. Add Evidence");
                System.out.println("   9. View Evidence");
                System.out.println("  10. Analyse Evidence");
                System.out.println("  11. Manage Chain of Custody");
                System.out.println("  12. Generate Reports");
                System.out.println("  13. View Dashboard");
                System.out.println("   0. Logout");
                break;

            case "Investigator":
                System.out.println("  1. Create New Case");
                System.out.println("  2. View My Cases");
                System.out.println("  3. Update Case");
                System.out.println("  4. View Evidence");
                System.out.println("  5. Generate Reports");
                System.out.println("  6. View Dashboard");
                System.out.println("  0. Logout");
                break;

            case "Forensic Expert":
                System.out.println("  1. Add Evidence");
                System.out.println("  2. View Evidence");
                System.out.println("  3. Analyse Evidence");
                System.out.println("  4. Manage Chain of Custody");
                System.out.println("  5. Generate Reports");
                System.out.println("  6. View Dashboard");
                System.out.println("  0. Logout");
                break;

            default:
                System.out.println("  [No menu available for role: " + user.getRole() + "]");
        }
    }

    // ── Internal utility ────────────────────────────────────────────────
    private static String padRight(String s, int length) {
        if (s.length() >= length) return s;
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < length) sb.append(' ');
        return sb.toString();
    }
}
