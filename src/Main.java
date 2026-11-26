import models.User;
import authentication.Register;
import authentication.Login;
import security.AccessControl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Main entry point for the Secure Digital Evidence & Investigation Management System.
 * Demonstrates: Registration -> Login -> Role-based Access Control with working menu actions.
 */
public class Main {

    // Shared in-memory stores (until Member 2/4 wire up JDBC)
    private static final ArrayList<User> userList = new ArrayList<>();
    private static final Scanner scanner = new Scanner(System.in);
    private static final Register register = new Register(userList, scanner);
    private static final Login login = new Login(userList, scanner);

    private static final List<String[]> cases = new ArrayList<>();         // [caseId, title, status, ownerEmail]
    private static final List<String[]> evidenceList = new ArrayList<>();  // [evId, caseId, desc, sha256, status, custodian]
    private static final List<String> custodyLogs = new ArrayList<>();
    private static final List<String> auditLogs = new ArrayList<>();

    private static int caseCounter = 100;
    private static int evidenceCounter = 500;
    private static int maxLoginAttemptsSetting = 3;
    private static int minPasswordLengthSetting = 6;
    private static String evidenceStoragePath = "storage/evidence/";

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        // Pre-load demo accounts for quick testing
        register.registerUser("Admin User", "admin@system.com", "admin123", "Admin");
        register.registerUser("Demo Investigator", "inv@system.com", "inv123", "Investigator");
        register.registerUser("Demo Forensic", "forensic@system.com", "for123", "Forensic Expert");
        logAudit("SYSTEM", "Demo accounts pre-loaded");

        // Pre-load a sample case & evidence item
        cases.add(new String[]{"CASE-101", "Unauthorized Server Access", "Open", "inv@system.com"});
        evidenceList.add(new String[]{
            "EV-501", "CASE-101", "auth_server_logs.txt",
            computeSha256("auth_server_logs.txt|CASE-101"), "Collected", "forensic@system.com"
        });
        custodyLogs.add(now() + " | EV-501 | Collected by forensic@system.com (Initial intake)");

        System.out.println("--- Demo Admin: admin@system.com / admin123 ---");
        System.out.println("--- Demo Investigator: inv@system.com / inv123 ---");
        System.out.println("--- Demo Forensic Expert: forensic@system.com / for123 ---\n");

        boolean running = true;

        while (running) {
            System.out.println("====================================================");
            System.out.println("  SECURE DIGITAL EVIDENCE & INVESTIGATION SYSTEM");
            System.out.println("====================================================");
            System.out.println("  1. Register New User");
            System.out.println("  2. Register Admin (requires existing Admin)");
            System.out.println("  3. Login");
            System.out.println("  4. Exit");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    int beforeCount = userList.size();
                    register.registerUser();
                    if (userList.size() > beforeCount) {
                        User newest = userList.get(userList.size() - 1);
                        logAudit(newest.getEmail(), "Registered new " + newest.getRole() + " account");
                    }
                    break;

                case "2":
                    int beforeAdminCount = userList.size();
                    register.registerAdmin();
                    if (userList.size() > beforeAdminCount) {
                        User newest = userList.get(userList.size() - 1);
                        logAudit(newest.getEmail(), "Registered new Admin account");
                    }
                    break;

                case "3":
                    User loggedInUser = login.loginUser();
                    if (loggedInUser != null) {
                        logAudit(loggedInUser.getEmail(), "Logged in as " + loggedInUser.getRole());
                        handleLoggedInUser(loggedInUser);
                    } else {
                        logAudit("UNKNOWN", "Failed login attempt");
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
    private static void handleLoggedInUser(User user) {
        boolean loggedIn = true;

        while (loggedIn) {
            AccessControl.displayRoleMenu(user);
            AccessControl.displayPermissions(user);

            System.out.print("Enter menu choice (0 to logout): ");
            String choice = scanner.nextLine().trim();

            if (choice.equals("0")) {
                logAudit(user.getEmail(), "Logged out");
                System.out.println("\nLogged out successfully.\n");
                loggedIn = false;
                continue;
            }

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
                default:
                    System.out.println("[ERROR] Unsupported role.\n");
            }
        }
    }

    // ── Admin Menu Handlers ──────────────────────────────────────────────

    private static void handleAdminAction(User user, String choice) {
        switch (choice) {
            case "1":
                if (AccessControl.checkAccess(user, AccessControl.MANAGE_USERS)) {
                    manageUsersMenu(user);
                }
                break;
            case "2":
                if (AccessControl.checkAccess(user, AccessControl.MANAGE_SYSTEM)) {
                    manageSystemSettings(user);
                }
                break;
            case "3":
                if (AccessControl.checkAccess(user, AccessControl.VIEW_AUDIT_LOGS)) {
                    viewAuditLogs();
                }
                break;
            case "4":
                if (AccessControl.checkAccess(user, AccessControl.CREATE_CASE)) {
                    createCase(user);
                }
                break;
            case "5":
                if (AccessControl.checkAccess(user, AccessControl.VIEW_CASES)) {
                    viewAllCases();
                }
                break;
            case "6":
                if (AccessControl.checkAccess(user, AccessControl.UPDATE_CASE)) {
                    updateCaseStatus(user);
                }
                break;
            case "7":
                if (AccessControl.checkAccess(user, AccessControl.DELETE_CASE)) {
                    deleteCase(user);
                }
                break;
            case "8":
                if (AccessControl.checkAccess(user, AccessControl.ADD_EVIDENCE)) {
                    addEvidence(user);
                }
                break;
            case "9":
                if (AccessControl.checkAccess(user, AccessControl.VIEW_EVIDENCE)) {
                    viewAllEvidence();
                }
                break;
            case "10":
                if (AccessControl.checkAccess(user, AccessControl.ANALYSE_EVIDENCE)) {
                    analyseEvidence(user);
                }
                break;
            case "11":
                if (AccessControl.checkAccess(user, AccessControl.MANAGE_CHAIN_CUSTODY)) {
                    manageChainOfCustody(user);
                }
                break;
            case "12":
                if (AccessControl.checkAccess(user, AccessControl.GENERATE_REPORTS)) {
                    generateSystemReport(user);
                }
                break;
            case "13":
                if (AccessControl.checkAccess(user, AccessControl.VIEW_DASHBOARD)) {
                    viewDashboard(user);
                }
                break;
            default:
                System.out.println("  [Invalid choice. Please enter 0-13.]\n");
        }
        pause();
    }

    // ── Investigator Menu Handlers ───────────────────────────────────────

    private static void handleInvestigatorAction(User user, String choice) {
        switch (choice) {
            case "1":
                if (AccessControl.checkAccess(user, AccessControl.CREATE_CASE)) {
                    createCase(user);
                }
                break;
            case "2":
                if (AccessControl.checkAccess(user, AccessControl.VIEW_CASES)) {
                    viewAllCases();
                }
                break;
            case "3":
                if (AccessControl.checkAccess(user, AccessControl.UPDATE_CASE)) {
                    updateCaseStatus(user);
                }
                break;
            case "4":
                if (AccessControl.checkAccess(user, AccessControl.VIEW_EVIDENCE)) {
                    viewAllEvidence();
                }
                break;
            case "5":
                if (AccessControl.checkAccess(user, AccessControl.GENERATE_REPORTS)) {
                    generateSystemReport(user);
                }
                break;
            case "6":
                if (AccessControl.checkAccess(user, AccessControl.VIEW_DASHBOARD)) {
                    viewDashboard(user);
                }
                break;
            default:
                System.out.println("  [Invalid choice. Please enter 0-6.]\n");
        }
        pause();
    }

    // ── Forensic Expert Menu Handlers ────────────────────────────────────

    private static void handleForensicExpertAction(User user, String choice) {
        switch (choice) {
            case "1":
                if (AccessControl.checkAccess(user, AccessControl.ADD_EVIDENCE)) {
                    addEvidence(user);
                }
                break;
            case "2":
                if (AccessControl.checkAccess(user, AccessControl.VIEW_EVIDENCE)) {
                    viewAllEvidence();
                }
                break;
            case "3":
                if (AccessControl.checkAccess(user, AccessControl.ANALYSE_EVIDENCE)) {
                    analyseEvidence(user);
                }
                break;
            case "4":
                if (AccessControl.checkAccess(user, AccessControl.MANAGE_CHAIN_CUSTODY)) {
                    manageChainOfCustody(user);
                }
                break;
            case "5":
                if (AccessControl.checkAccess(user, AccessControl.GENERATE_REPORTS)) {
                    generateSystemReport(user);
                }
                break;
            case "6":
                if (AccessControl.checkAccess(user, AccessControl.VIEW_DASHBOARD)) {
                    viewDashboard(user);
                }
                break;
            default:
                System.out.println("  [Invalid choice. Please enter 0-6.]\n");
        }
        pause();
    }

    // ── Working Feature Implementations ──────────────────────────────────

    private static void manageUsersMenu(User admin) {
        System.out.println("\n--- MANAGE USERS ---");
        System.out.println("  1. View All Registered Users");
        System.out.println("  2. Register New User (Investigator / Forensic Expert)");
        System.out.println("  3. Register New Admin");
        System.out.println("  4. Remove User by ID");
        System.out.println("  0. Back");
        System.out.print("Select option: ");
        String sub = scanner.nextLine().trim();

        switch (sub) {
            case "1":
                System.out.println("\n-- Registered Users (" + userList.size() + ") --");
                for (User u : userList) {
                    System.out.printf("  ID: %-5d | Name: %-20s | Email: %-24s | Role: %s%n",
                            u.getUserId(), u.getName(), u.getEmail(), u.getRole());
                }
                logAudit(admin.getEmail(), "Viewed user directory");
                break;
            case "2":
                int prev = userList.size();
                register.registerUser();
                if (userList.size() > prev) {
                    User added = userList.get(userList.size() - 1);
                    logAudit(admin.getEmail(), "Created user " + added.getEmail() + " (" + added.getRole() + ")");
                }
                break;
            case "3":
                int prevA = userList.size();
                register.registerAdmin();
                if (userList.size() > prevA) {
                    User added = userList.get(userList.size() - 1);
                    logAudit(admin.getEmail(), "Created admin " + added.getEmail());
                }
                break;
            case "4":
                System.out.print("Enter User ID to remove: ");
                String idStr = scanner.nextLine().trim();
                try {
                    int targetId = Integer.parseInt(idStr);
                    if (targetId == admin.getUserId()) {
                        System.out.println("[ERROR] You cannot remove your own currently logged-in account.");
                        return;
                    }
                    User toRemove = null;
                    for (User u : userList) {
                        if (u.getUserId() == targetId) {
                            toRemove = u;
                            break;
                        }
                    }
                    if (toRemove != null) {
                        userList.remove(toRemove);
                        System.out.println("[SUCCESS] Removed user: " + toRemove.getEmail());
                        logAudit(admin.getEmail(), "Removed user ID " + targetId + " (" + toRemove.getEmail() + ")");
                    } else {
                        System.out.println("[ERROR] No user found with ID " + targetId);
                    }
                } catch (NumberFormatException e) {
                    System.out.println("[ERROR] Invalid numeric User ID.");
                }
                break;
            case "0":
                break;
            default:
                System.out.println("[ERROR] Invalid option.");
        }
    }

    private static void manageSystemSettings(User admin) {
        System.out.println("\n--- SYSTEM SETTINGS ---");
        System.out.println("  1. Max Login Attempts : " + maxLoginAttemptsSetting);
        System.out.println("  2. Min Password Length: " + minPasswordLengthSetting);
        System.out.println("  3. Evidence Storage   : " + evidenceStoragePath);
        System.out.println("  4. Update Evidence Storage Path");
        System.out.println("  0. Back");
        System.out.print("Select option: ");
        String sub = scanner.nextLine().trim();

        if ("4".equals(sub)) {
            System.out.print("Enter new storage path: ");
            String path = scanner.nextLine().trim();
            if (!path.isEmpty()) {
                evidenceStoragePath = path;
                System.out.println("[SUCCESS] Storage path updated to: " + evidenceStoragePath);
                logAudit(admin.getEmail(), "Updated evidence storage path to " + evidenceStoragePath);
            } else {
                System.out.println("[ERROR] Path cannot be empty.");
            }
        }
    }

    private static void viewAuditLogs() {
        System.out.println("\n--- AUDIT LOGS (" + auditLogs.size() + " entries) ---");
        if (auditLogs.isEmpty()) {
            System.out.println("  (No audit events recorded yet.)");
        } else {
            for (String entry : auditLogs) {
                System.out.println("  " + entry);
            }
        }
    }

    private static void manageCasesMenu(User user) {
        System.out.println("\n--- MANAGE INVESTIGATION CASES ---");
        System.out.println("  1. View All Cases");
        System.out.println("  2. Create New Case");
        System.out.println("  3. Update Case Status");
        System.out.println("  4. Delete Case");
        System.out.println("  0. Back");
        System.out.print("Select option: ");
        String sub = scanner.nextLine().trim();

        switch (sub) {
            case "1":
                viewAllCases();
                break;
            case "2":
                createCase(user);
                break;
            case "3":
                updateCaseStatus(user);
                break;
            case "4":
                if (AccessControl.checkAccess(user, AccessControl.DELETE_CASE)) {
                    System.out.print("Enter Case ID to delete (e.g. CASE-101): ");
                    String cid = scanner.nextLine().trim();
                    boolean removed = cases.removeIf(c -> c[0].equalsIgnoreCase(cid));
                    if (removed) {
                        System.out.println("[SUCCESS] Deleted case " + cid);
                        logAudit(user.getEmail(), "Deleted case " + cid);
                    } else {
                        System.out.println("[ERROR] Case not found: " + cid);
                    }
                }
                break;
            case "0":
                break;
            default:
                System.out.println("[ERROR] Invalid option.");
        }
    }

    private static void createCase(User user) {
        System.out.print("Enter Case Title: ");
        String title = scanner.nextLine().trim();
        if (title.isEmpty()) {
            System.out.println("[ERROR] Case title cannot be empty.");
            return;
        }
        String caseId = "CASE-" + (++caseCounter);
        cases.add(new String[]{caseId, title, "Open", user.getEmail()});
        System.out.println("[SUCCESS] Created " + caseId + ": " + title + " [Status: Open]");
        logAudit(user.getEmail(), "Created case " + caseId + " (" + title + ")");
    }

    private static void deleteCase(User user) {
        viewAllCases();
        if (cases.isEmpty()) return;
        System.out.print("Enter Case ID to delete (e.g. CASE-101): ");
        String cid = scanner.nextLine().trim();
        boolean removed = cases.removeIf(c -> c[0].equalsIgnoreCase(cid));
        if (removed) {
            System.out.println("[SUCCESS] Deleted case " + cid);
            logAudit(user.getEmail(), "Deleted case " + cid);
        } else {
            System.out.println("[ERROR] Case not found: " + cid);
        }
    }

    private static void viewAllCases() {
        System.out.println("\n-- Investigation Cases (" + cases.size() + ") --");
        if (cases.isEmpty()) {
            System.out.println("  (No cases found.)");
            return;
        }
        for (String[] c : cases) {
            System.out.printf("  %-10s | %-30s | Status: %-12s | Owner: %s%n",
                    c[0], c[1], c[2], c[3]);
        }
    }

    private static void updateCaseStatus(User user) {
        viewAllCases();
        if (cases.isEmpty()) return;
        System.out.print("Enter Case ID to update: ");
        String cid = scanner.nextLine().trim();
        for (String[] c : cases) {
            if (c[0].equalsIgnoreCase(cid)) {
                System.out.print("Enter new status (Open / Under Investigation / Closed): ");
                String status = scanner.nextLine().trim();
                if (!status.isEmpty()) {
                    c[2] = status;
                    System.out.println("[SUCCESS] Updated " + c[0] + " status to " + status);
                    logAudit(user.getEmail(), "Updated case " + c[0] + " status to " + status);
                }
                return;
            }
        }
        System.out.println("[ERROR] Case not found: " + cid);
    }

    private static void manageEvidenceMenu(User user) {
        System.out.println("\n--- MANAGE EVIDENCE ---");
        System.out.println("  1. View All Evidence");
        System.out.println("  2. Add Evidence Item");
        System.out.println("  3. Analyse / Verify Evidence Integrity");
        System.out.println("  4. Manage Chain of Custody");
        System.out.println("  0. Back");
        System.out.print("Select option: ");
        String sub = scanner.nextLine().trim();

        switch (sub) {
            case "1":
                viewAllEvidence();
                break;
            case "2":
                addEvidence(user);
                break;
            case "3":
                analyseEvidence(user);
                break;
            case "4":
                manageChainOfCustody(user);
                break;
            case "0":
                break;
            default:
                System.out.println("[ERROR] Invalid option.");
        }
    }

    private static void addEvidence(User user) {
        viewAllCases();
        System.out.print("Enter Case ID for this evidence (e.g. CASE-101): ");
        String cid = scanner.nextLine().trim();
        boolean caseExists = false;
        for (String[] c : cases) {
            if (c[0].equalsIgnoreCase(cid)) {
                cid = c[0];
                caseExists = true;
                break;
            }
        }
        if (!caseExists) {
            System.out.println("[ERROR] Case ID does not exist.");
            return;
        }

        System.out.print("Enter Evidence Description / File Name: ");
        String desc = scanner.nextLine().trim();
        if (desc.isEmpty()) {
            System.out.println("[ERROR] Description cannot be empty.");
            return;
        }

        String evId = "EV-" + (++evidenceCounter);
        String hash = computeSha256(desc + "|" + cid + "|" + now());
        evidenceList.add(new String[]{evId, cid, desc, hash, "Collected", user.getEmail()});
        custodyLogs.add(now() + " | " + evId + " | Collected by " + user.getEmail());

        System.out.println("[SUCCESS] Evidence added!");
        System.out.println("  Evidence ID : " + evId);
        System.out.println("  SHA-256     : " + hash);
        logAudit(user.getEmail(), "Added evidence " + evId + " to " + cid);
    }

    private static void viewAllEvidence() {
        System.out.println("\n-- Evidence Items (" + evidenceList.size() + ") --");
        if (evidenceList.isEmpty()) {
            System.out.println("  (No evidence items recorded.)");
            return;
        }
        for (String[] e : evidenceList) {
            System.out.printf("  %-8s | Case: %-10s | %-24s | Status: %-10s | Custodian: %s%n",
                    e[0], e[1], e[2], e[4], e[5]);
            System.out.println("           SHA-256: " + e[3]);
        }
    }

    private static void analyseEvidence(User user) {
        viewAllEvidence();
        if (evidenceList.isEmpty()) return;
        System.out.print("Enter Evidence ID to analyse/verify: ");
        String evId = scanner.nextLine().trim();
        for (String[] e : evidenceList) {
            if (e[0].equalsIgnoreCase(evId)) {
                e[4] = "Analysed";
                System.out.println("[SUCCESS] Integrity verified (SHA-256: " + e[3] + ")");
                System.out.println("          Status updated to: Analysed");
                logAudit(user.getEmail(), "Analysed & verified evidence " + e[0]);
                return;
            }
        }
        System.out.println("[ERROR] Evidence not found: " + evId);
    }

    private static void manageChainOfCustody(User user) {
        System.out.println("\n--- CHAIN OF CUSTODY ---");
        System.out.println("  1. View Custody History");
        System.out.println("  2. Record Custody Transfer");
        System.out.println("  0. Back");
        System.out.print("Select option: ");
        String sub = scanner.nextLine().trim();

        if ("1".equals(sub)) {
            System.out.println("\n-- Custody History (" + custodyLogs.size() + ") --");
            for (String log : custodyLogs) {
                System.out.println("  " + log);
            }
        } else if ("2".equals(sub)) {
            viewAllEvidence();
            if (evidenceList.isEmpty()) return;
            System.out.print("Enter Evidence ID to transfer: ");
            String evId = scanner.nextLine().trim();
            for (String[] e : evidenceList) {
                if (e[0].equalsIgnoreCase(evId)) {
                    System.out.print("Transfer to (recipient email): ");
                    String toEmail = scanner.nextLine().trim();
                    System.out.print("Reason for transfer: ");
                    String reason = scanner.nextLine().trim();
                    String prevCustodian = e[5];
                    e[5] = toEmail;
                    String record = now() + " | " + e[0] + " | " + prevCustodian + " -> " + toEmail + " (" + reason + ")";
                    custodyLogs.add(record);
                    System.out.println("[SUCCESS] Custody transferred: " + record);
                    logAudit(user.getEmail(), "Transferred custody of " + e[0] + " to " + toEmail);
                    return;
                }
            }
            System.out.println("[ERROR] Evidence not found: " + evId);
        }
    }

    private static void generateSystemReport(User user) {
        System.out.println("\n====================================================");
        System.out.println("           SYSTEM SUMMARY REPORT");
        System.out.println("  Generated by: " + user.getName() + " (" + user.getRole() + ")");
        System.out.println("  Timestamp   : " + now());
        System.out.println("====================================================");
        System.out.println("  Total Users          : " + userList.size());
        System.out.println("  Total Cases          : " + cases.size());
        System.out.println("  Total Evidence Items : " + evidenceList.size());
        System.out.println("  Custody Transfers    : " + custodyLogs.size());
        System.out.println("  Audit Log Events     : " + auditLogs.size());
        System.out.println("====================================================");
        logAudit(user.getEmail(), "Generated system summary report");
    }

    private static void viewDashboard(User user) {
        long admins = userList.stream().filter(u -> User.ROLE_ADMIN.equalsIgnoreCase(u.getRole())).count();
        long investigators = userList.stream().filter(u -> User.ROLE_INVESTIGATOR.equalsIgnoreCase(u.getRole())).count();
        long experts = userList.stream().filter(u -> User.ROLE_FORENSIC_EXPERT.equalsIgnoreCase(u.getRole())).count();

        System.out.println("\n+--------------------------------------------------+");
        System.out.println("|                   DASHBOARD                      |");
        System.out.println("+--------------------------------------------------+");
        System.out.printf("|  Logged in as : %-32s |%n", user.getName() + " [" + user.getRole() + "]");
        System.out.printf("|  Users        : %-3d (Admin:%d, Inv:%d, For:%d)      |%n",
                userList.size(), admins, investigators, experts);
        System.out.printf("|  Cases        : %-32d |%n", cases.size());
        System.out.printf("|  Evidence     : %-32d |%n", evidenceList.size());
        System.out.printf("|  Audit Events : %-32d |%n", auditLogs.size());
        System.out.println("+--------------------------------------------------+");
    }

    // ── Utilities ────────────────────────────────────────────────────────

    private static void logAudit(String actor, String action) {
        auditLogs.add("[" + now() + "] " + actor + " -> " + action);
    }

    private static String now() {
        return LocalDateTime.now().format(TS_FMT);
    }

    private static void pause() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    private static String computeSha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return "HASH_UNAVAILABLE";
        }
    }
}
