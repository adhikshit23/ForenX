package services;

import database.EvidenceDAO;

import evidence.EvidenceHashService;

import models.Evidence;

import utilities.FileHelper;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class EvidenceService {

    private final EvidenceDAO evidenceDAO;
    private final FileHelper fileHelper;
    private final EvidenceHashService hashService;

    public EvidenceService() {
        this(new EvidenceDAO(), new FileHelper(), new EvidenceHashService());
    }

    public EvidenceService(
            EvidenceDAO evidenceDAO, FileHelper fileHelper, EvidenceHashService hashService) {
        this.evidenceDAO = java.util.Objects.requireNonNull(evidenceDAO);
        this.fileHelper = java.util.Objects.requireNonNull(fileHelper);
        this.hashService = java.util.Objects.requireNonNull(hashService);
    }

    // 1. Register new evidence
    public Evidence registerEvidence(
            int caseId,
            String evidenceName,
            String description,
            String evidenceType,
            String sourceFilePath,
            String submittedBy)
            throws IOException, NoSuchAlgorithmException {
        security.AccessControl.require("ADD_EVIDENCE");

        if (caseId <= 0) {
            throw new IllegalArgumentException("Invalid case ID.");
        }

        if (evidenceName == null || evidenceName.isBlank()) {
            throw new IllegalArgumentException("Evidence name is required.");
        }

        if (submittedBy == null || submittedBy.isBlank()) {
            throw new IllegalArgumentException("Submitter information is required.");
        }

        if (!fileHelper.fileExists(sourceFilePath)) {
            throw new IOException("Evidence file does not exist.");
        }

        if (evidenceType == null || evidenceType.isBlank()) {
            throw new IllegalArgumentException("Evidence type is required.");
        }
        // Copy original file into project storage
        String storedFilePath = fileHelper.storeFile(sourceFilePath);

        boolean insertAttempted = false;
        try {
            // Generate SHA-256 hash
            String sha256Hash = hashService.generateHash(storedFilePath);

            // Get file information
            String originalFileName = fileHelper.getFileName(sourceFilePath);

            String storedFileName = fileHelper.getFileName(storedFilePath);

            long fileSize = fileHelper.getFileSize(storedFilePath);

            // Create evidence object
            Evidence evidence =
                    new Evidence(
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
                            "ACTIVE");

            // Save evidence in MySQL
            insertAttempted = true;
            boolean saved = evidenceDAO.insertEvidence(evidence);

            if (!saved) {
                insertAttempted = false; // Explicit rejection: no row was inserted.
                throw new IOException("Failed to save evidence in database.");
            }

            return evidence;
        } catch (IOException | NoSuchAlgorithmException | RuntimeException e) {
            if (insertAttempted) {
                // An exception after INSERT may mean the commit succeeded. Keep the bytes.
                throw new exceptions.DataAccessException(
                        "Evidence save outcome is uncertain. Copy retained at "
                                + storedFilePath
                                + ". Check the database before retrying; do not delete this copy.",
                        e);
            }
            // Only a pre-insert failure or an explicit rejection permits deletion.
            try {
                java.nio.file.Files.deleteIfExists(java.nio.file.Path.of(storedFilePath));
            } catch (IOException cleanupError) {
                e.addSuppressed(cleanupError);
            }
            throw e;
        }
    }

    // 2. Get all registered evidence
    public List<Evidence> getAllEvidence() {
        security.AccessControl.require("VIEW_EVIDENCE");
        return evidenceDAO.getAllEvidence();
    }

    // 3. Get unique evidence types using HashSet
    public Set<String> getUniqueEvidenceTypes() {
        security.AccessControl.require("VIEW_EVIDENCE");

        Set<String> evidenceTypes = new HashSet<>();

        List<Evidence> evidenceList = evidenceDAO.getAllEvidence();

        for (Evidence evidence : evidenceList) {

            if (evidence.getEvidenceType() != null && !evidence.getEvidenceType().isBlank()) {

                evidenceTypes.add(evidence.getEvidenceType());
            }
        }

        return evidenceTypes;
    }

    // Get unique evidence types while maintaining insertion order
    public Set<String> getUniqueEvidenceTypesInOrder() {
        security.AccessControl.require("VIEW_EVIDENCE");

        Set<String> evidenceTypes = new LinkedHashSet<>();

        List<Evidence> evidenceList = evidenceDAO.getAllEvidence();

        for (Evidence evidence : evidenceList) {

            if (evidence.getEvidenceType() != null && !evidence.getEvidenceType().isBlank()) {

                evidenceTypes.add(evidence.getEvidenceType());
            }
        }

        return evidenceTypes;
    }

    // Get unique evidence types in sorted order using TreeSet
    public Set<String> getUniqueEvidenceTypesSorted() {
        security.AccessControl.require("VIEW_EVIDENCE");

        Set<String> evidenceTypes = new TreeSet<>();

        List<Evidence> evidenceList = evidenceDAO.getAllEvidence();

        for (Evidence evidence : evidenceList) {

            if (evidence.getEvidenceType() != null && !evidence.getEvidenceType().isBlank()) {

                evidenceTypes.add(evidence.getEvidenceType());
            }
        }

        return evidenceTypes;
    }

    // 3. Find evidence by ID
    public Evidence getEvidenceById(int evidenceId) {
        security.AccessControl.require("VIEW_EVIDENCE");

        if (evidenceId <= 0) {
            return null;
        }

        return evidenceDAO.getEvidenceById(evidenceId);
    }

    // 4. Get evidence by case ID
    public List<Evidence> getEvidenceByCaseId(int caseId) {
        security.AccessControl.require("VIEW_EVIDENCE");

        if (caseId <= 0) {
            return List.of();
        }

        return evidenceDAO.getEvidenceByCaseId(caseId);
    }

    // 5. Verify evidence file integrity
    public boolean verifyEvidenceIntegrity(int evidenceId)
            throws IOException, NoSuchAlgorithmException {
        security.AccessControl.require("VERIFY_EVIDENCE");

        Evidence evidence = getEvidenceById(evidenceId);

        if (evidence == null) {
            throw new IllegalArgumentException("Evidence not found.");
        }

        boolean isValid = hashService.verifyHash(evidence.getFilePath(), evidence.getSha256Hash());

        if (!isValid) {
            boolean saved = evidenceDAO.updateEvidenceStatus(evidenceId, "INTEGRITY_COMPROMISED");
            if (!saved)
                throw new IllegalStateException(
                        "Integrity mismatch detected, but status could not be saved.");
        }

        return isValid;
    }

    // 6. Search evidence by name
    public List<Evidence> searchEvidenceByName(String keyword) {
        security.AccessControl.require("VIEW_EVIDENCE");

        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }

        return evidenceDAO.searchEvidenceByName(keyword);
    }
}
