package services;

import database.EvidenceDAO;
import evidence.EvidenceHashService;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import models.Evidence;
import utilities.FileHelper;
public class EvidenceService {

    private final EvidenceDAO evidenceDAO = new EvidenceDAO();

    private final FileHelper fileHelper = new FileHelper();

    private final EvidenceHashService hashService =
            new EvidenceHashService();

    // 1. Register new evidence
    public Evidence registerEvidence(
            int caseId,
            String evidenceName,
            String description,
            String evidenceType,
            String sourceFilePath,
            String submittedBy
    ) throws IOException, NoSuchAlgorithmException {

        if (caseId <= 0) {
            throw new IllegalArgumentException("Invalid case ID.");
        }

        if (evidenceName == null || evidenceName.isBlank()) {
            throw new IllegalArgumentException("Evidence name is required.");
        }

        if (submittedBy == null || submittedBy.isBlank()) {
            throw new IllegalArgumentException(
                    "Submitter information is required.");
        }

        if (!fileHelper.fileExists(sourceFilePath)) {
            throw new IOException("Evidence file does not exist.");
        }

        // Copy original file into project storage
        String storedFilePath = fileHelper.storeFile(sourceFilePath);

        // Generate SHA-256 hash
        String sha256Hash = hashService.generateHash(storedFilePath);

        // Get file information
        String originalFileName =
                fileHelper.getFileName(sourceFilePath);

        String storedFileName =
                fileHelper.getFileName(storedFilePath);

        long fileSize =
                fileHelper.getFileSize(storedFilePath);

        // Create evidence object
        Evidence evidence = new Evidence(
                0,
                caseId,
                evidenceName,
                description,
                evidenceType,
                originalFileName,
                storedFileName,
                storedFilePath,
                fileSize,
                sha256Hash,
                submittedBy,
                LocalDateTime.now(),
                "ACTIVE"
        );

        // Save evidence in MySQL
        boolean saved = evidenceDAO.insertEvidence(evidence);

        if (!saved) {
            throw new IOException(
                    "Failed to save evidence in database.");
        }

        return evidence;
    }

    // 2. Get all registered evidence
    public List<Evidence> getAllEvidence() {
        return evidenceDAO.getAllEvidence();
    }
// 3. Get unique evidence types using HashSet
public Set<String> getUniqueEvidenceTypes() {

    Set<String> evidenceTypes = new HashSet<>();

    List<Evidence> evidenceList = evidenceDAO.getAllEvidence();

    for (Evidence evidence : evidenceList) {

        if (evidence.getEvidenceType() != null
                && !evidence.getEvidenceType().isBlank()) {

            evidenceTypes.add(evidence.getEvidenceType());
        }
    }

    return evidenceTypes;
}
// Get unique evidence types while maintaining insertion order
public Set<String> getUniqueEvidenceTypesInOrder() {

    Set<String> evidenceTypes = new LinkedHashSet<>();

    List<Evidence> evidenceList = evidenceDAO.getAllEvidence();

    for (Evidence evidence : evidenceList) {

        if (evidence.getEvidenceType() != null
                && !evidence.getEvidenceType().isBlank()) {

            evidenceTypes.add(evidence.getEvidenceType());
        }
    }

    return evidenceTypes;
}
// Get unique evidence types in sorted order using TreeSet
public Set<String> getUniqueEvidenceTypesSorted() {

    Set<String> evidenceTypes = new TreeSet<>();

    List<Evidence> evidenceList = evidenceDAO.getAllEvidence();

    for (Evidence evidence : evidenceList) {

        if (evidence.getEvidenceType() != null
                && !evidence.getEvidenceType().isBlank()) {

            evidenceTypes.add(evidence.getEvidenceType());
        }
    }

    return evidenceTypes;
}
    // 3. Find evidence by ID
    public Evidence getEvidenceById(int evidenceId) {

        if (evidenceId <= 0) {
            return null;
        }

        return evidenceDAO.getEvidenceById(evidenceId);
    }

    // 4. Get evidence by case ID
    public List<Evidence> getEvidenceByCaseId(int caseId) {

        if (caseId <= 0) {
            return List.of();
        }

        return evidenceDAO.getEvidenceByCaseId(caseId);
    }

    // 5. Verify evidence file integrity
    public boolean verifyEvidenceIntegrity(int evidenceId)
            throws IOException, NoSuchAlgorithmException {

        Evidence evidence = getEvidenceById(evidenceId);

        if (evidence == null) {
            throw new IllegalArgumentException("Evidence not found.");
        }

        boolean isValid = hashService.verifyHash(
                evidence.getFilePath(),
                evidence.getSha256Hash()
        );

        if (!isValid) {
            evidenceDAO.updateEvidenceStatus(
                    evidenceId,
                    "INTEGRITY_COMPROMISED"
            );
        }

        return isValid;
    }

    // 6. Search evidence by name
    public List<Evidence> searchEvidenceByName(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }

        return evidenceDAO.searchEvidenceByName(keyword);
    }
}
