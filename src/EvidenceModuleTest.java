import models.Evidence;
import services.EvidenceService;

public class EvidenceModuleTest {

    public static void main(String[] args) {

        EvidenceService evidenceService = new EvidenceService();

        try {

            Evidence evidence = evidenceService.registerEvidence(
                    101,
                    "Mobile Phone",
                    "Samsung mobile recovered during investigation.",
                    "Electronic",
                    "C:\\Users\\Public\\Documents\\new.txt",
                    
                    "Investigator1"
            );

            System.out.println("Evidence Registered Successfully!");
            System.out.println("Evidence ID: " + evidence.getEvidenceId());
            System.out.println("Evidence Name: " + evidence.getEvidenceName());
            System.out.println("SHA-256 Hash: " + evidence.getSha256Hash());

            boolean verified = evidenceService.verifyEvidenceIntegrity(
                    evidence.getEvidenceId()
            );

            System.out.println("Integrity Verified: " + verified);

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}