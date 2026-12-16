package menu;

import authentication.Login;

import evidence.CustodyChainRecord;

import models.CustodyRecord;
import models.Evidence;
import models.User;

import security.AccessControl;

import services.AuditService;
import services.CustodyService;
import services.EvidenceService;

import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class EvidenceMenu {

    private final EvidenceService evidenceService;
    private final CustodyService custodyService;
    private final Scanner scanner;

    // Check whether the logged-in user has permission
    private boolean checkPermission(String action) {

        User currentUser = Login.getCurrentUser();

        if (currentUser == null) {
            System.out.println("Access Denied: Please login first.");
            return false;
        }

        if (!AccessControl.hasPermission(currentUser.getRole(), action)) {

            System.out.println("Access Denied: You don't have permission for this action.");

            return false;
        }

        return true;
    }

    public EvidenceMenu(
            EvidenceService evidenceService, CustodyService custodyService, Scanner scanner) {

        this.evidenceService = evidenceService;
        this.custodyService = custodyService;
        this.scanner = scanner;
    }

    // Display evidence management menu
    public void displayMenu() {

        while (true) {

            System.out.println("\n================================");
            System.out.println("     EVIDENCE MANAGEMENT");
            System.out.println("================================");
            System.out.println("1. Register New Evidence");
            System.out.println("2. View All Evidence");
            System.out.println("3. Search Evidence");
            System.out.println("4. Verify Evidence Integrity");
            System.out.println("5. Record Custody Transfer");
            System.out.println("6. View Custody History");
            System.out.println("7. View Unique Evidence Types");
            System.out.println("8. View Unique Evidence Types (Insertion Order)");
            System.out.println("0. Exit");
            System.out.println("================================");

            System.out.print("Enter your choice: ");

            int choice = readInteger();

            switch (choice) {
                case 1:
                    registerEvidence();
                    break;

                case 2:
                    viewAllEvidence();
                    break;

                case 3:
                    searchEvidence();
                    break;

                case 4:
                    verifyEvidence();
                    break;

                case 5:
                    recordCustody();
                    break;

                case 6:
                    viewCustodyHistory();
                    break;
                case 7:
                    viewUniqueEvidenceTypes();
                    break;
                case 8:
                    viewUniqueEvidenceTypesInOrder();
                    break;
                case 0:
                    System.out.println("Exiting Evidence Management...");
                    return;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    // Register new evidence
    private void registerEvidence() {
        if (!checkPermission("ADD_EVIDENCE")) {
            return;
        }
        try {

            System.out.print("Enter Case ID: ");
            int caseId = readInteger();

            System.out.print("Enter Evidence Name: ");
            String name = scanner.nextLine();

            System.out.print("Enter Description: ");
            String description = scanner.nextLine();

            System.out.print("Enter Evidence Type: ");
            String type = scanner.nextLine();

            System.out.print("Enter File Path: ");
            String filePath = scanner.nextLine().trim();

            System.out.print("Enter Submitter Name: ");
            String submittedBy = scanner.nextLine();

            Evidence evidence =
                    evidenceService.registerEvidence(
                            caseId, name, description, type, filePath, submittedBy);

            System.out.println("\nEvidence Registered Successfully!");
            System.out.println("Evidence ID: " + evidence.getEvidenceId());
            System.out.println("SHA-256: " + evidence.getSha256Hash());
            User user = Login.getCurrentUser();

            AuditService.logActivity(
                    user.getUserId(),
                    "Registered new digital evidence",
                    "EVIDENCE_REGISTER",
                    caseId,
                    evidence.getEvidenceId(),
                    "SUCCESS");
        } catch (Exception e) {

            System.out.println("Registration Failed: " + e.getMessage());
        }
    }

    // View all evidence
    private void viewAllEvidence() {
        if (!checkPermission("VIEW_EVIDENCE")) {
            return;
        }
        List<Evidence> evidenceList = evidenceService.getAllEvidence();

        if (evidenceList.isEmpty()) {
            System.out.println("No evidence found.");
            return;
        }

        for (Evidence evidence : evidenceList) {

            System.out.println("\n----------------------------");
            System.out.println("Evidence ID: " + evidence.getEvidenceId());
            System.out.println("Case ID: " + evidence.getCaseId());
            System.out.println("Name: " + evidence.getEvidenceName());
            System.out.println("Type: " + evidence.getEvidenceType());
            System.out.println("Submitted By: " + evidence.getSubmittedBy());
            System.out.println("Status: " + evidence.getStatus());
        }
    }

    // Search evidence
    private void searchEvidence() {
        if (!checkPermission("VIEW_EVIDENCE")) {
            return;
        }
        System.out.print("Enter evidence name to search: ");
        String keyword = scanner.nextLine();

        List<Evidence> results = evidenceService.searchEvidenceByName(keyword);

        if (results.isEmpty()) {
            System.out.println("No matching evidence found.");
            return;
        }

        for (Evidence evidence : results) {

            System.out.println("\nEvidence ID: " + evidence.getEvidenceId());
            System.out.println("Name: " + evidence.getEvidenceName());
            System.out.println("Case ID: " + evidence.getCaseId());
        }
    }

    // Verify evidence integrity
    private void verifyEvidence() {
        if (!checkPermission("VERIFY_EVIDENCE")) {
            return;
        }
        try {

            System.out.print("Enter Evidence ID: ");
            int evidenceId = readInteger();

            boolean verified = evidenceService.verifyEvidenceIntegrity(evidenceId);

            if (verified) {
                System.out.println("Evidence Integrity Verified!");
            } else {
                System.out.println("WARNING: Evidence integrity compromised!");
            }
            User user = Login.getCurrentUser();

            AuditService.logActivity(
                    user.getUserId(),
                    "Verified digital evidence integrity",
                    "EVIDENCE_VERIFY",
                    null,
                    evidenceId,
                    verified ? "SUCCESS" : "FAILED");
        } catch (Exception e) {

            System.out.println("Verification Failed: " + e.getMessage());
        }
    }

    // Record custody transfer
    private void recordCustody() {
        if (!checkPermission("TRANSFER_EVIDENCE")) {
            return;
        }
        try {

            System.out.print("Enter Evidence ID: ");
            int evidenceId = readInteger();

            System.out.print("Enter Action: ");
            String action = scanner.nextLine();

            System.out.print("Enter From User: ");
            String fromUser = scanner.nextLine();

            System.out.print("Enter To User: ");
            String toUser = scanner.nextLine();

            System.out.print("Enter Remarks: ");
            String remarks = scanner.nextLine();

            CustodyRecord record =
                    custodyService.recordCustodyEvent(
                            evidenceId, action, fromUser, toUser, remarks);

            System.out.println("\nCustody Event Recorded Successfully!");
            System.out.println("Record ID: " + record.getRecordId());
            User user = Login.getCurrentUser();

            AuditService.logActivity(
                    user.getUserId(),
                    "Recorded evidence custody transfer",
                    "CUSTODY_TRANSFER",
                    null,
                    evidenceId,
                    "SUCCESS");
        } catch (Exception e) {

            System.out.println("Custody Recording Failed: " + e.getMessage());
        }
    }

    // View custody history
    private void viewCustodyHistory() {
        if (!checkPermission("VIEW_CUSTODY")) {
            return;
        }
        System.out.print("Enter Evidence ID: ");
        int evidenceId = readInteger();

        CustodyChainRecord history = custodyService.getCustodyHistory(evidenceId);

        if (history == null) {
            System.out.println("No custody history found.");
            return;
        }

        System.out.println("\n===== CUSTODY HISTORY =====");

        for (CustodyRecord record : history.getCustodyRecords()) {

            System.out.println("----------------------------");
            System.out.println("Action: " + record.getAction());
            System.out.println("From: " + record.getFromUser());
            System.out.println("To: " + record.getToUser());
            System.out.println("Remarks: " + record.getRemarks());
            System.out.println("Time: " + record.getActionTime());
        }
    }

    // View unique evidence types using HashSet
    private void viewUniqueEvidenceTypes() {

        if (!checkPermission("VIEW_EVIDENCE")) {
            return;
        }

        Set<String> evidenceTypes = evidenceService.getUniqueEvidenceTypes();

        if (evidenceTypes.isEmpty()) {
            System.out.println("No evidence types found.");
            return;
        }

        System.out.println("\n===== UNIQUE EVIDENCE TYPES =====");

        for (String type : evidenceTypes) {
            System.out.println("- " + type);
        }

        System.out.println("Total Unique Types: " + evidenceTypes.size());
    }

    // View unique evidence types using LinkedHashSet
    private void viewUniqueEvidenceTypesInOrder() {

        if (!checkPermission("VIEW_EVIDENCE")) {
            return;
        }

        Set<String> evidenceTypes = evidenceService.getUniqueEvidenceTypesInOrder();

        if (evidenceTypes.isEmpty()) {
            System.out.println("No evidence types found.");
            return;
        }

        System.out.println("\n===== UNIQUE EVIDENCE TYPES (INSERTION ORDER) =====");

        for (String type : evidenceTypes) {
            System.out.println("- " + type);
        }

        System.out.println("Total Unique Types: " + evidenceTypes.size());
    }

    // Read integer safely
    private int readInteger() {

        while (true) {

            String input = scanner.nextLine();

            try {
                return Integer.parseInt(input.trim());

            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }
}
