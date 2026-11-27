package models;

import java.time.LocalDateTime;

public class Evidence {

    private int evidenceId;
    private int caseId;

    private String evidenceName;
    private String description;
    private String evidenceType;

    private String originalFileName;
    private String storedFileName;
    private String filePath;

    private long fileSize;
    private String sha256Hash;

    private String submittedBy;
    private LocalDateTime submittedAt;

    private String status;

    // Default Constructor
    public Evidence() {
    }

    // Parameterized Constructor
    public Evidence(int evidenceId, int caseId,
                    String evidenceName, String description,
                    String evidenceType, String originalFileName,
                    String storedFileName, String filePath,
                    long fileSize, String sha256Hash,
                    String submittedBy, LocalDateTime submittedAt,
                    String status) {

        this.evidenceId = evidenceId;
        this.caseId = caseId;
        this.evidenceName = evidenceName;
        this.description = description;
        this.evidenceType = evidenceType;
        this.originalFileName = originalFileName;
        this.storedFileName = storedFileName;
        this.filePath = filePath;
        this.fileSize = fileSize;
        this.sha256Hash = sha256Hash;
        this.submittedBy = submittedBy;
        this.submittedAt = submittedAt;
        this.status = status;
    }

    // Getters and Setters

    public int getEvidenceId() {
        return evidenceId;
    }

    public void setEvidenceId(int evidenceId) {
        this.evidenceId = evidenceId;
    }

    public int getCaseId() {
        return caseId;
    }

    public void setCaseId(int caseId) {
        this.caseId = caseId;
    }

    public String getEvidenceName() {
        return evidenceName;
    }

    public void setEvidenceName(String evidenceName) {
        this.evidenceName = evidenceName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEvidenceType() {
        return evidenceType;
    }

    public void setEvidenceType(String evidenceType) {
        this.evidenceType = evidenceType;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public String getStoredFileName() {
        return storedFileName;
    }

    public void setStoredFileName(String storedFileName) {
        this.storedFileName = storedFileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public String getSha256Hash() {
        return sha256Hash;
    }

    public void setSha256Hash(String sha256Hash) {
        this.sha256Hash = sha256Hash;
    }

    public String getSubmittedBy() {
        return submittedBy;
    }

    public void setSubmittedBy(String submittedBy) {
        this.submittedBy = submittedBy;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}