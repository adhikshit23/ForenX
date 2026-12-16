import models.Evidence;

import services.EvidenceService;

public class EvidenceModuleTest {

    public static void main(String[] args) throws Exception {
        testsupport.TestSession.login();
        try {

            EvidenceService evidenceService = new EvidenceService();

            java.nio.file.Path sourceFile =
                    java.nio.file.Files.createTempFile("forenx-legacy-", ".txt");
            try {
                java.nio.file.Files.writeString(sourceFile, "Disposable legacy evidence");
                Evidence evidence =
                        evidenceService.registerEvidence(
                                1001,
                                "Mobile Phone",
                                "Samsung mobile recovered during investigation.",
                                "Electronic",
                                sourceFile.toString(),
                                "Investigator1");

                System.out.println("Evidence Registered Successfully!");
                System.out.println("Evidence ID: " + evidence.getEvidenceId());
                System.out.println("Evidence Name: " + evidence.getEvidenceName());
                System.out.println("SHA-256 Hash: " + evidence.getSha256Hash());

                boolean verified =
                        evidenceService.verifyEvidenceIntegrity(evidence.getEvidenceId());

                System.out.println("Integrity Verified: " + verified);

            } catch (Exception e) {
                throw e;
            } finally {
                java.nio.file.Files.deleteIfExists(sourceFile);
            }
        } finally {
            authentication.LoginService.logout();
        }
    }
}
