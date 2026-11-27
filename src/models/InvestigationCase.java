package models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class InvestigationCase implements Comparable<InvestigationCase> {

    public static final String STATUS_OPEN = "Open";
    public static final String STATUS_UNDER_INVESTIGATION = "Under Investigation";
    public static final String STATUS_CLOSED = "Closed";

    private int caseId;
    private String title;
    private String description;
    private String caseType;
    private String status;
    private String investigatorId;
    private String investigatorName;
    private LocalDateTime createdAt;

    public InvestigationCase() {
        this.status = STATUS_OPEN;
        this.createdAt = LocalDateTime.now();
    }

    public InvestigationCase(int caseId, String title, String description,
                             String caseType, String investigatorId,
                             String investigatorName) {
        this.caseId = caseId;
        this.title = title;
        this.description = description;
        this.caseType = caseType;
        this.status = STATUS_OPEN;
        this.investigatorId = investigatorId;
        this.investigatorName = investigatorName;
        this.createdAt = LocalDateTime.now();
    }

    public InvestigationCase(int caseId, String title, String description,
                             String caseType, String status,
                             String investigatorId, String investigatorName,
                             LocalDateTime createdAt) {
        this.caseId = caseId;
        this.title = title;
        this.description = description;
        this.caseType = caseType;
        this.status = status;
        this.investigatorId = investigatorId;
        this.investigatorName = investigatorName;
        this.createdAt = createdAt;
    }

    public int getCaseId() {
        return caseId;
    }

    public void setCaseId(int caseId) {
        this.caseId = caseId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCaseType() {
        return caseType;
    }

    public void setCaseType(String caseType) {
        this.caseType = caseType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getInvestigatorId() {
        return investigatorId;
    }

    public void setInvestigatorId(String investigatorId) {
        this.investigatorId = investigatorId;
    }

    public String getInvestigatorName() {
        return investigatorName;
    }

    public void setInvestigatorName(String investigatorName) {
        this.investigatorName = investigatorName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public int compareTo(InvestigationCase other) {
        return Integer.compare(this.caseId, other.caseId);
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

        String dateText = (createdAt != null)
                ? createdAt.format(formatter) : "N/A";

        StringBuilder sb = new StringBuilder();

        sb.append("\n==================================================");
        sb.append("\nCase ID      : ").append(caseId);
        sb.append("\nTitle        : ").append(title);
        sb.append("\nCategory     : ").append(caseType);
        sb.append("\nStatus       : ").append(status);
        sb.append("\nInvestigator : ").append(investigatorName)
          .append(" [").append(investigatorId).append("]");
        sb.append("\nCreated On   : ").append(dateText);
        sb.append("\nDescription  : ").append(description);
        sb.append("\n==================================================");

        return sb.toString();
    }
}