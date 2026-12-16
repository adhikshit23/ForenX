package models;

import java.time.LocalDateTime;

public class CustodyRecord {

    private int recordId;
    private int evidenceId;

    private String action;
    private String fromUser;
    private String toUser;
    private String remarks;

    private LocalDateTime actionTime;

    // Default Constructor
    public CustodyRecord() {
    }

    // Parameterized Constructor
    public CustodyRecord(int recordId, int evidenceId,
                         String action, String fromUser,
                         String toUser, String remarks,
                         LocalDateTime actionTime) {

        this.recordId = recordId;
        this.evidenceId = evidenceId;
        this.action = action;
        this.fromUser = fromUser;
        this.toUser = toUser;
        this.remarks = remarks;
        this.actionTime = actionTime;
    }

    public int getRecordId() {
        return recordId;
    }

    public void setRecordId(int recordId) {
        this.recordId = recordId;
    }

    public int getEvidenceId() {
        return evidenceId;
    }

    public void setEvidenceId(int evidenceId) {
        this.evidenceId = evidenceId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getFromUser() {
        return fromUser;
    }

    public void setFromUser(String fromUser) {
        this.fromUser = fromUser;
    }

    public String getToUser() {
        return toUser;
    }

    public void setToUser(String toUser) {
        this.toUser = toUser;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getActionTime() {
        return actionTime;
    }

    public void setActionTime(LocalDateTime actionTime) {
        this.actionTime = actionTime;
    }
}