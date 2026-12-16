package database;

import models.Evidence;
import services.EvidenceService;

public class EvidenceDatabaseTest {

    public static void main(String[] args) {

        EvidenceService service = new EvidenceService();

        try {

            // 1. Get Evidence By ID
            Evidence evidence = service.getEvidenceById(1);

            System.out.println("\n--- EVIDENCE BY ID ---");

            if (evidence != null) {
                System.out.println("Evidence ID: " + evidence.getEvidenceId());
                System.out.println("Name: " + evidence.getEvidenceName());
                System.out.println("Status: " + evidence.getStatus());
            } else {
                System.out.println("Evidence not found.");
            }

            // 2. Get All Evidence
            System.out.println("\n--- ALL EVIDENCE ---");

            for (Evidence e : service.getAllEvidence()) {
                System.out.println(
                        e.getEvidenceId() + " - " + e.getEvidenceName()
                );
            }

            // 3. Get Evidence By Case ID
            System.out.println("\n--- EVIDENCE BY CASE ID ---");

            for (Evidence e : service.getEvidenceByCaseId(1001)) {
                System.out.println(
                        e.getEvidenceId() + " - " + e.getEvidenceName()
                );
            }

            // 4. Search Evidence By Name
            System.out.println("\n--- SEARCH EVIDENCE ---");

            for (Evidence e : service.searchEvidenceByName("Digital")) {
                System.out.println(e.getEvidenceName());
            }

            // 5. Verify Evidence Integrity
            System.out.println("\n--- INTEGRITY VERIFICATION ---");

            boolean result = service.verifyEvidenceIntegrity(1);

            System.out.println("Integrity Verified: " + result);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}