import models.User;
import authentication.Register;
import authentication.Login;
import security.AccessControl;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Main entry point for the Secure Digital Evidence & Investigation Management System.
 * Demonstrates: Registration → Login → Role-based Access Control.
 */
public class Main {

    // Shared in-memory user store
    private static ArrayList<User> userList = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);
    private static Register register = new Register(userList, scanner);
    private static Login login = new Login(userList, scanner);

    public static void main(String[] args) {

        // Pre-load a demo admin account for quick testing
        register.registerUser("Admin User", "admin@system.com", "admin123", "Admin");
        System.out.println("─── Demo admin pre-loaded: admin@system.com / admin123 ───\n");

        boolean running = true;

        while (running) {
            System.out.println("╔══════════════════════════════════════════════════╗");
            System.out.println("║  SECURE DIGITAL EVIDENCE & INVESTIGATION SYSTEM  ║");
            System.out.println("╚══════════════════════════════════════════════════╝");
            System.out.println("  1. Register New User");
            System.out.println("  2. Register Admin (requires existing Admin)");
            System.out.println("  3. Login");
            System.out.println("  4. Exit");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    register.registerUser();
                    break;

                case "2":
                    register.registerAdmin();
                    break;

                case "3":
                    User loggedInUser = login.loginUser();
                    if (loggedInUser != null) {
                        handleLoggedInUser(loggedInUser, scanner);
                    }
                    break;

                case "4":
                    System.out.println("\nGoodbye!");
                    running = false;
                    break;

                default:
                    System.out.println("[ERROR] Invalid choice. Try again.\n");
            }
        }

        scanner.close();
    }

    /**
     * After successful login, show the role-based menu and handle actions.
     */
    private static void handleLoggedInUser(User user, Scanner scanner) {
        boolean loggedIn = true;

        while (loggedIn) {
            // Show role-specific menu
            AccessControl.displayRoleMenu(user);

            // Show permissions
            AccessControl.displayPermissions(user);

            System.out.print("Enter menu choice (0 to logout): ");
            String choice = scanner.nextLine().trim();

            if (choice.equals("0")) {
                System.out.println("\nLogged out successfully.\n");
                loggedIn = false;
                continue;
            }

            // Demonstrate access control checks based on role
            switch (user.getRole()) {
                case "Admin":
                    handleAdminAction(user, choice);
                    break;
                case "Investigator":
                    handleInvestigatorAction(user, choice);
                    break;
                case "Forensic Expert":
                    handleForensicExpertAction(user, choice);
                    break;
            }
        }
    }

    private static void handleAdminAction(User user, String choice) {
        switch (choice) {
            case "1":
                if (AccessControl.checkAccess(user, AccessControl.MANAGE_USERS))
                    System.out.println("  → [Manage Users] Feature placeholder.\n");
                break;
            case "2":
                if (AccessControl.checkAccess(user, AccessControl.MANAGE_SYSTEM))
                    System.out.println("  → [Manage System Settings] Feature placeholder.\n");
                break;
            case "3":
                if (AccessControl.checkAccess(user, AccessControl.VIEW_AUDIT_LOGS))
                    System.out.println("  → [View Audit Logs] Feature placeholder.\n");
                break;
            case "4":
                if (AccessControl.checkAccess(user, AccessControl.VIEW_CASES))
                    System.out.println("  → [Manage Cases] Feature placeholder.\n");
                break;
            case "5":
                if (AccessControl.checkAccess(user, AccessControl.VIEW_EVIDENCE))
                    System.out.println("  → [Manage Evidence] Feature placeholder.\n");
                break;
            case "6":
                if (AccessControl.checkAccess(user, AccessControl.GENERATE_REPORTS))
                    System.out.println("  → [Generate Reports] Feature placeholder.\n");
                break;
            case "7":
                if (AccessControl.checkAccess(user, AccessControl.VIEW_DASHBOARD))
                    System.out.println("  → [View Dashboard] Feature placeholder.\n");
                break;
            default:
                System.out.println("  [Invalid choice]\n");
        }
    }

    private static void handleInvestigatorAction(User user, String choice) {
        switch (choice) {
            case "1":
                if (AccessControl.checkAccess(user, AccessControl.CREATE_CASE))
                    System.out.println("  → [Create New Case] Feature placeholder.\n");
                break;
            case "2":
                if (AccessControl.checkAccess(user, AccessControl.VIEW_CASES))
                    System.out.println("  → [View My Cases] Feature placeholder.\n");
                break;
            case "3":
                if (AccessControl.checkAccess(user, AccessControl.UPDATE_CASE))
                    System.out.println("  → [Update Case] Feature placeholder.\n");
                break;
            case "4":
                if (AccessControl.checkAccess(user, AccessControl.VIEW_EVIDENCE))
                    System.out.println("  → [View Evidence] Feature placeholder.\n");
                break;
            case "5":
                if (AccessControl.checkAccess(user, AccessControl.GENERATE_REPORTS))
                    System.out.println("  → [Generate Reports] Feature placeholder.\n");
                break;
            case "6":
                if (AccessControl.checkAccess(user, AccessControl.VIEW_DASHBOARD))
                    System.out.println("  → [View Dashboard] Feature placeholder.\n");
                break;
            default:
                System.out.println("  [Invalid choice]\n");
        }
    }

    private static void handleForensicExpertAction(User user, String choice) {
        switch (choice) {
            case "1":
                if (AccessControl.checkAccess(user, AccessControl.ADD_EVIDENCE))
                    System.out.println("  → [Add Evidence] Feature placeholder.\n");
                break;
            case "2":
                if (AccessControl.checkAccess(user, AccessControl.VIEW_EVIDENCE))
                    System.out.println("  → [View Evidence] Feature placeholder.\n");
                break;
            case "3":
                if (AccessControl.checkAccess(user, AccessControl.ANALYSE_EVIDENCE))
                    System.out.println("  → [Analyse Evidence] Feature placeholder.\n");
                break;
            case "4":
                if (AccessControl.checkAccess(user, AccessControl.MANAGE_CHAIN_CUSTODY))
                    System.out.println("  → [Manage Chain of Custody] Feature placeholder.\n");
                break;
            case "5":
                if (AccessControl.checkAccess(user, AccessControl.GENERATE_REPORTS))
                    System.out.println("  → [Generate Reports] Feature placeholder.\n");
                break;
            case "6":
                if (AccessControl.checkAccess(user, AccessControl.VIEW_DASHBOARD))
                    System.out.println("  → [View Dashboard] Feature placeholder.\n");
                break;
            default:
                System.out.println("  [Invalid choice]\n");
        }
    }
}
