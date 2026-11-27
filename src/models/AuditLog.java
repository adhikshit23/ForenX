package models;

import java.time.LocalDateTime;

public class AuditLog {

    private int logId;
    private int userId;
    private String activityDescription;
    private String activityType;
    private LocalDateTime timestamp;
    private Integer caseId;
    private Integer evidenceId;
    private String outcome;

    public AuditLog() {
    }

    public AuditLog(
            int userId,
            String activityDescription,
            String activityType,
            LocalDateTime timestamp,
            Integer caseId,
            Integer evidenceId,
            String outcome) {

        this.userId = userId;
        this.activityDescription = activityDescription;
        this.activityType = activityType;
        this.timestamp = timestamp;
        this.caseId = caseId;
        this.evidenceId = evidenceId;
        this.outcome = outcome;
    }

    public AuditLog(
            int logId,
            int userId,
            String activityDescription,
            String activityType,
            LocalDateTime timestamp,
            Integer caseId,
            Integer evidenceId,
            String outcome) {

        this.logId = logId;
        this.userId = userId;
        this.activityDescription = activityDescription;
        this.activityType = activityType;
        this.timestamp = timestamp;
        this.caseId = caseId;
        this.evidenceId = evidenceId;
        this.outcome = outcome;
    }

    public int getLogId() {
        return logId;
    }

    public void setLogId(int logId) {
        this.logId = logId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getActivityDescription() {
        return activityDescription;
    }

    public void setActivityDescription(String activityDescription) {
        this.activityDescription = activityDescription;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Integer getCaseId() {
        return caseId;
    }

    public void setCaseId(Integer caseId) {
        this.caseId = caseId;
    }

    public Integer getEvidenceId() {
        return evidenceId;
    }

    public void setEvidenceId(Integer evidenceId) {
        this.evidenceId = evidenceId;
    }

    public String getOutcome() {
        return outcome;
    }

    public void setOutcome(String outcome) {
        this.outcome = outcome;
    }

    @Override
    public String toString() {
        return "AuditLog{" +
                "logId=" + logId +
                ", userId=" + userId +
                ", activityDescription='" + activityDescription + '\'' +
                ", activityType='" + activityType + '\'' +
                ", timestamp=" + timestamp +
                ", caseId=" + caseId +
                ", evidenceId=" + evidenceId +
                ", outcome='" + outcome + '\'' +
                '}';
    }
}