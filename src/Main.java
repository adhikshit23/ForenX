import authentication.Login;
import authentication.LoginService;
import authentication.RegistrationService;
import java.sql.SQLException;
import java.util.Scanner;
import menu.CaseMenu;
import menu.EvidenceMenu;
import menu.UserManagementMenu;
import services.AuditService;
import services.CaseService;
import services.CustodyService;
import services.EvidenceService;
public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("================================");
        System.out.println(" DIGITAL EVIDENCE MANAGEMENT");
        System.out.println("================================");

        System.out.print("Enter Username: ");
        String username = scanner.nextLine();

        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

       boolean loginSuccessful;

try {
    loginSuccessful = LoginService.login(username, password);

} catch (SQLException e) {
    System.err.println("\nDatabase Error: " + e.getMessage());
    scanner.close();
    return;
}

if (loginSuccessful) {

            System.out.println("\nLogin Successful!");
            AuditService.logActivity(
        Login.getCurrentUser().getUserId(),
        "User logged into the system",
        "LOGIN",
        null,
        null,
        "SUCCESS"
);
            System.out.println("Welcome, " + username);

            CaseService caseService = new CaseService();
            EvidenceService evidenceService = new EvidenceService();
            CustodyService custodyService = new CustodyService();

            while (true) {

                System.out.println("\n================================");
                System.out.println("       MAIN DASHBOARD");
                System.out.println("================================");
                System.out.println("1. Case Management");
                System.out.println("2. Evidence Management");
                System.out.println("3. User Registration");
                System.out.println("4. User Management (Admin Only)");
                System.out.println("0. Logout");
                System.out.println("================================");

                System.out.print("Enter your choice: ");

                String choice = scanner.nextLine();

                switch (choice) {

                    case "1":
                        CaseMenu caseMenu = new CaseMenu(
                                caseService, scanner
                        );
                        caseMenu.displayMenu();
                        break;

                    case "2":
                        EvidenceMenu evidenceMenu = new EvidenceMenu(
                                evidenceService,
                                custodyService,
                                scanner
                        );
                        evidenceMenu.displayMenu();
                        break;

                    case "3":
                        try {
                            System.out.print("Enter Username: ");
                            String newUsername = scanner.nextLine();

                            System.out.print("Enter Password: ");
                            String newPassword = scanner.nextLine();

                            System.out.println("Select Role:");
                            System.out.println("1. INVESTIGATOR");
                            System.out.println("2. FORENSIC_EXPERT");

                            System.out.print("Enter choice: ");
                            String roleChoice = scanner.nextLine();

                            String role;
                            if (roleChoice.equals("1")) {
                                role = "INVESTIGATOR";
                            } else if (roleChoice.equals("2")) {
                                role = "FORENSIC_EXPERT";
                            } else {
                                System.out.println("Invalid role choice.");
                                break;
                            }

                            RegistrationService.register(
                                    newUsername,
                                    newPassword,
                                    role
                            );

                            System.out.println(
                                    "Your account is pending Admin approval."
                            );
                        } catch (Exception e) {
                            System.out.println(
                                    "Registration Failed: " + e.getMessage()
                            );
                        }
                        break;
case "4":
    new UserManagementMenu(scanner).displayMenu();
    break;
                    case "0":
                        AuditService.logActivity(
        Login.getCurrentUser().getUserId(),
        "User logged out of the system",
        "LOGOUT",
        null,
        null,
        "SUCCESS"
);
                        LoginService.logout();
                        System.out.println("Logged out successfully.");
                        scanner.close();
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }
            }

        } else {

            System.out.println("\nLogin Failed!");
            System.out.println("Invalid credentials or account not approved.");
            scanner.close();
        }
    }
}