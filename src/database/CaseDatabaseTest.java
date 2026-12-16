package database;

import models.InvestigationCase;
import java.util.List;
import services.CaseService;

public class CaseDatabaseTest {

    public static void main(String[] args) {

        CaseService service = new CaseService();

        // 1. Create a test case
        InvestigationCase testCase = new InvestigationCase(
                1001,
                "Digital Fraud Investigation",
                "Testing database integration",
                "Cyber Crime",
                "INV001",
                "Test Investigator"
        );

        // 2. Insert case into database
        boolean inserted = service.createCase(testCase);

        System.out.println("Case Inserted: " + inserted);

        // 3. Retrieve case by ID
        InvestigationCase fetched = service.searchCaseById(1001);

        if (fetched != null) {
            System.out.println("\nCase Retrieved Successfully:");
            System.out.println(fetched);
        } else {
            System.out.println("Case Not Found!");
        }
// 4. Update case title
boolean updated = service.updateCase(
        1001,
        "Updated Digital Fraud Investigation",
        "Testing case update in database",
        "Cyber Crime"
);

System.out.println("\nCase Updated: " + updated);

// 5. Change case status
boolean statusChanged = service.changeCaseStatus(
        1001,
        InvestigationCase.STATUS_UNDER_INVESTIGATION
);

System.out.println("Status Changed: " + statusChanged);
        // 4. Display all cases
        List<InvestigationCase> cases = service.getAllCases();

        System.out.println("\nTotal Cases in Database: " + cases.size());
    }
}
