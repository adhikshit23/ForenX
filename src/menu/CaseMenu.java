package menu;

import authentication.Login;
import models.InvestigationCase;
import models.User;
import security.AccessControl;
import services.CaseService;
import services.AuditService;
import java.util.List;
import java.util.Scanner;
import services.AuditService;
public class CaseMenu {

    private final CaseService caseService;
    private final Scanner scanner;

    public CaseMenu(CaseService caseService, Scanner scanner) {
        this.caseService = caseService;
        this.scanner = scanner;
    }

    private boolean checkPermission(String action) {

        User user = Login.getCurrentUser();

        if (user == null) {
            System.out.println("Access Denied: Please login first.");
            return false;
        }

        if (!AccessControl.hasPermission(user.getRole(), action)) {
            System.out.println("Access Denied: Permission denied.");
            return false;
        }

        return true;
    }

    public void displayMenu() {

        while (true) {

            System.out.println("\n================================");
            System.out.println("       CASE MANAGEMENT");
            System.out.println("================================");
            System.out.println("1. Create New Case");
            System.out.println("2. View All Cases");
            System.out.println("3. Search Case By ID");
            System.out.println("4. Update Case");
            System.out.println("5. Change Case Status");
            System.out.println("6. Delete Case (Admin Only)");
            System.out.println("0. Back");
            System.out.println("================================");

            System.out.print("Enter your choice: ");

            int choice = readInteger();

            switch (choice) {
                case 1:
                    createCase();
                    break;
                case 2:
                    viewAllCases();
                    break;
                case 3:
                    searchCase();
                    break;
                case 4:
                    updateCase();
                    break;
                case 5:
                    changeStatus();
                    break;
                case 6:
                    deleteCase();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void createCase() {

        if (!checkPermission("CREATE_CASE")) return;

        try {
            User user = Login.getCurrentUser();

            System.out.print("Enter Case ID: ");
            int id = readInteger();

            System.out.print("Enter Case Title: ");
            String title = scanner.nextLine();

            System.out.print("Enter Description: ");
            String description = scanner.nextLine();

            System.out.print("Enter Case Type: ");
            String type = scanner.nextLine();

            InvestigationCase newCase = new InvestigationCase(
                    id, title, description, type,
                    user.getUsername(), user.getUsername()
            );

            boolean result = caseService.createCase(newCase);

            System.out.println(result
                    ? "Case Created Successfully!"
                    : "Case could not be created.");
                    AuditService.logActivity(
        user.getUserId(),
        "Created a new investigation case",
        "CASE_CREATE",
        id,
        null,
        result ? "SUCCESS" : "FAILED"
);

        } catch (Exception e) {
            System.out.println("Case Creation Failed: " + e.getMessage());
        }
    }

    private void viewAllCases() {

        if (!checkPermission("VIEW_CASE")) return;

        List<InvestigationCase> cases = caseService.getAllCases();

        if (cases.isEmpty()) {
            System.out.println("No cases found.");
            return;
        }

        for (InvestigationCase c : cases) {
            System.out.println(c);
        }
    }

    private void searchCase() {

        if (!checkPermission("VIEW_CASE")) return;

        System.out.print("Enter Case ID: ");
        int id = readInteger();

        InvestigationCase c = caseService.searchCaseById(id);

        if (c == null) {
            System.out.println("Case not found.");
        } else {
            System.out.println(c);
        }
    }

    private void updateCase() {

        if (!checkPermission("UPDATE_CASE")) return;

        System.out.print("Enter Case ID: ");
        int id = readInteger();

        System.out.print("Enter New Title: ");
        String title = scanner.nextLine();

        System.out.print("Enter New Description: ");
        String description = scanner.nextLine();

        System.out.print("Enter New Case Type: ");
        String type = scanner.nextLine();

        boolean result = caseService.updateCase(
                id, title, description, type
        );

        System.out.println(result
                ? "Case Updated Successfully!"
                : "Case Update Failed.");
                User user = Login.getCurrentUser();

AuditService.logActivity(
        user.getUserId(),
        "Updated investigation case details",
        "CASE_UPDATE",
        id,
        null,
        result ? "SUCCESS" : "FAILED"
);
    }

    private void changeStatus() {

        if (!checkPermission("UPDATE_CASE")) return;

        System.out.print("Enter Case ID: ");
        int id = readInteger();

        System.out.println("1. Open");
        System.out.println("2. Under Investigation");
        System.out.println("3. Closed");
        System.out.print("Select Status: ");

        int choice = readInteger();

        String status;

        switch (choice) {
            case 1:
                status = InvestigationCase.STATUS_OPEN;
                break;
            case 2:
                status = InvestigationCase.STATUS_UNDER_INVESTIGATION;
                break;
            case 3:
                status = InvestigationCase.STATUS_CLOSED;
                break;
            default:
                System.out.println("Invalid status choice.");
                return;
        }

        try {
            boolean result = caseService.changeCaseStatus(id, status);

            System.out.println(result
                    ? "Case Status Updated!"
                    : "Case not found or update failed.");
                    User user = Login.getCurrentUser();

AuditService.logActivity(
        user.getUserId(),
        "Changed investigation case status to " + status,
        "CASE_STATUS_UPDATE",
        id,
        null,
        result ? "SUCCESS" : "FAILED"
);

        } catch (Exception e) {
            System.out.println("Status Update Failed: " + e.getMessage());
        }
    }

    private void deleteCase() {

        User user = Login.getCurrentUser();

        if (user == null ||
                !AccessControl.isAdmin(user.getRole())) {
            System.out.println("Access Denied: Admin only.");
            return;
        }

        System.out.print("Enter Case ID to delete: ");
        int id = readInteger();

        try {
            boolean result = caseService.deleteCase(id, user.getRole());

            System.out.println(result
                    ? "Case Deleted Successfully!"
                    : "Case not found or deletion failed.");
                    AuditService.logActivity(
        user.getUserId(),
        "Deleted investigation case",
        "CASE_DELETE",
        id,
        null,
        result ? "SUCCESS" : "FAILED"
);

        } catch (Exception e) {
            System.out.println("Deletion Failed: " + e.getMessage());
        }
    }

    private int readInteger() {

        while (true) {
            String input = scanner.nextLine();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid number: ");
            }
        }
    }
}