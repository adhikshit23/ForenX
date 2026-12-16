import authentication.Login;
import authentication.LoginService;
import authentication.RegistrationService;

import menu.CaseMenu;
import menu.EvidenceMenu;
import menu.UserManagementMenu;

import services.AuditService;
import services.CaseService;
import services.CustodyService;
import services.EvidenceService;
import services.SummaryService;

import java.sql.SQLException;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Console entry point. A failed operation returns to the dashboard. */
public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("\nFORENX | Digital Evidence Management");
            System.out.print("Enter Username: ");
            String username = scanner.nextLine();
            System.out.print("Enter Password: ");
            String password = scanner.nextLine();
            if (!LoginService.login(username, password)) {
                System.out.println("Login failed: invalid credentials or account not approved.");
                return;
            }
            auditSession("LOGIN");
            System.out.println("Welcome, " + Login.getCurrentUser().getUsername());
            dashboard(scanner);
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Exiting ForenX.");
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        } finally {
            if (Login.isLoggedIn()) auditSession("LOGOUT");
            LoginService.logout();
        }
    }

    private static void dashboard(Scanner scanner) {
        CaseService cases = new CaseService();
        EvidenceService evidence = new EvidenceService();
        CustodyService custody = new CustodyService();
        while (true) {
            System.out.println(
                    "\n1. Case Management\n2. Evidence Management"
                            + "\n3. User Registration\n4. User Management (Admin Only)"
                            + "\n5. Audit Logs (Admin Only)\n6. Investigation Summary\n0. Logout");
            System.out.print("Choose an option: ");
            if (!scanner.hasNextLine()) return;
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        new CaseMenu(cases, scanner).displayMenu();
                        break;
                    case "2":
                        new EvidenceMenu(evidence, custody, scanner).displayMenu();
                        break;
                    case "3":
                        register(scanner);
                        break;
                    case "4":
                        new UserManagementMenu(scanner).displayMenu();
                        break;
                    case "5":
                        AuditService.displayAuditLogs();
                        break;
                    case "6":
                        System.out.println(
                                SummaryService.describe(
                                        cases.getAllCases(), evidence.getAllEvidence()));
                        break;
                    case "0":
                        System.out.println("Logged out successfully.");
                        return;
                    default:
                        System.out.println("Invalid choice. Select one of the listed options.");
                }
            } catch (NoSuchElementException e) {
                throw e;
            } catch (Exception e) {
                System.err.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private static void register(Scanner scanner) throws Exception {
        System.out.print("New username: ");
        String username = scanner.nextLine();
        System.out.print("New password (at least 6 characters): ");
        String password = scanner.nextLine();
        System.out.print("Role (1 = Investigator, 2 = Forensic Expert): ");
        String choice = scanner.nextLine().trim();
        if (!choice.equals("1") && !choice.equals("2")) {
            System.out.println("Invalid role choice.");
            return;
        }
        RegistrationService.register(
                username, password, choice.equals("1") ? "INVESTIGATOR" : "FORENSIC_EXPERT");
        System.out.println("Account is pending administrator approval.");
    }

    private static void auditSession(String action) {
        AuditService.logActivity(
                Login.getCurrentUser().getUserId(),
                "User session: " + action,
                action,
                null,
                null,
                "SUCCESS");
    }
}
