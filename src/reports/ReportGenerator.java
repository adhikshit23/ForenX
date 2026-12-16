package reports;

import database.CaseDAO;
import database.CustodyDAO;
import database.EvidenceDAO;

import models.CustodyRecord;
import models.Evidence;
import models.InvestigationCase;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReportGenerator {

    private final CaseDAO caseDAO;
    private final EvidenceDAO evidenceDAO;
    private final CustodyDAO custodyDAO;
    private final Path outputDirectory;

    public ReportGenerator() {
        this(new CaseDAO(), new EvidenceDAO(), new CustodyDAO(), Paths.get("generated_reports"));
    }

    public ReportGenerator(
            CaseDAO caseDAO, EvidenceDAO evidenceDAO, CustodyDAO custodyDAO, Path outputDirectory) {
        this.caseDAO = java.util.Objects.requireNonNull(caseDAO);
        this.evidenceDAO = java.util.Objects.requireNonNull(evidenceDAO);
        this.custodyDAO = java.util.Objects.requireNonNull(custodyDAO);
        this.outputDirectory = java.util.Objects.requireNonNull(outputDirectory);
    }

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    // Generate a complete report for a case
    public String generateCaseReport(int caseId) throws IOException {
        security.AccessControl.require("GENERATE_REPORT");

        if (caseId <= 0) {
            throw new IllegalArgumentException("Invalid Case ID.");
        }

        InvestigationCase investigationCase = caseDAO.getCaseById(caseId);

        if (investigationCase == null) {
            return null;
        }

        List<Evidence> evidenceList = evidenceDAO.getEvidenceByCaseId(caseId);

        StringBuilder report = new StringBuilder();

        int totalCustodyEvents = 0;

        // Report Header
        report.append("============================================================\n");
        report.append("       DIGITAL EVIDENCE MANAGEMENT SYSTEM\n");
        report.append("              CASE INVESTIGATION REPORT\n");
        report.append("============================================================\n\n");

        report.append("Report Generated On : ")
                .append(formatDate(LocalDateTime.now()))
                .append("\n\n");

        // Case Information
        report.append("---------------- CASE DETAILS ----------------\n");

        report.append("Case ID             : ").append(investigationCase.getCaseId()).append("\n");

        report.append("Title               : ")
                .append(valueOrNA(investigationCase.getTitle()))
                .append("\n");

        report.append("Description         : ")
                .append(valueOrNA(investigationCase.getDescription()))
                .append("\n");

        report.append("Case Type           : ")
                .append(valueOrNA(investigationCase.getCaseType()))
                .append("\n");

        report.append("Status              : ")
                .append(valueOrNA(investigationCase.getStatus()))
                .append("\n");

        report.append("Investigator ID     : ")
                .append(valueOrNA(investigationCase.getInvestigatorId()))
                .append("\n");

        report.append("Investigator Name   : ")
                .append(valueOrNA(investigationCase.getInvestigatorName()))
                .append("\n");

        report.append("Created At          : ")
                .append(formatDate(investigationCase.getCreatedAt()))
                .append("\n\n");

        // Evidence Summary
        report.append("---------------- EVIDENCE SUMMARY ----------------\n");

        report.append("Total Evidence Records : ").append(evidenceList.size()).append("\n\n");

        if (evidenceList.isEmpty()) {
            report.append("No evidence records found for this case.\n\n");
        }

        // Evidence Details and Custody History
        for (Evidence evidence : evidenceList) {

            List<CustodyRecord> custodyHistory =
                    custodyDAO.getCustodyHistory(evidence.getEvidenceId());

            totalCustodyEvents += custodyHistory.size();

            report.append("============================================================\n");
            report.append("EVIDENCE DETAILS\n");
            report.append("============================================================\n");

            report.append("Evidence ID         : ").append(evidence.getEvidenceId()).append("\n");

            report.append("Evidence Name       : ")
                    .append(valueOrNA(evidence.getEvidenceName()))
                    .append("\n");

            report.append("Description         : ")
                    .append(valueOrNA(evidence.getDescription()))
                    .append("\n");

            report.append("Evidence Type       : ")
                    .append(valueOrNA(evidence.getEvidenceType()))
                    .append("\n");

            report.append("Original File Name  : ")
                    .append(valueOrNA(evidence.getOriginalFileName()))
                    .append("\n");

            report.append("Stored File Name    : ")
                    .append(valueOrNA(evidence.getStoredFileName()))
                    .append("\n");

            report.append("File Path           : ")
                    .append(valueOrNA(evidence.getFilePath()))
                    .append("\n");

            report.append("File Size           : ")
                    .append(evidence.getFileSize())
                    .append(" bytes\n");

            report.append("SHA-256 Hash        : ")
                    .append(valueOrNA(evidence.getSha256Hash()))
                    .append("\n");

            report.append("Submitted By        : ")
                    .append(valueOrNA(evidence.getSubmittedBy()))
                    .append("\n");

            report.append("Submitted At        : ")
                    .append(formatDate(evidence.getSubmittedAt()))
                    .append("\n");

            report.append("Evidence Status     : ")
                    .append(valueOrNA(evidence.getStatus()))
                    .append("\n\n");

            // Chain of Custody
            report.append("---------------- CHAIN OF CUSTODY ----------------\n");

            report.append("Total Custody Events: ").append(custodyHistory.size()).append("\n\n");

            if (custodyHistory.isEmpty()) {

                report.append("No custody history available.\n\n");

            } else {

                int eventNumber = 1;

                for (CustodyRecord record : custodyHistory) {

                    report.append("Event #").append(eventNumber++).append("\n");

                    report.append("Record ID   : ").append(record.getRecordId()).append("\n");

                    report.append("Action      : ")
                            .append(valueOrNA(record.getAction()))
                            .append("\n");

                    report.append("From User   : ")
                            .append(valueOrNA(record.getFromUser()))
                            .append("\n");

                    report.append("To User     : ")
                            .append(valueOrNA(record.getToUser()))
                            .append("\n");

                    report.append("Remarks     : ")
                            .append(valueOrNA(record.getRemarks()))
                            .append("\n");

                    report.append("Action Time : ")
                            .append(formatDate(record.getActionTime()))
                            .append("\n");

                    report.append("------------------------------------------------------------\n");
                }

                report.append("\n");
            }
        }

        // Final Summary
        report.append("\n============================================================\n");
        report.append("                    FINAL SUMMARY\n");
        report.append("============================================================\n");

        report.append("Case ID                  : ").append(caseId).append("\n");

        report.append("Total Evidence Records   : ").append(evidenceList.size()).append("\n");

        report.append("Total Custody Events     : ").append(totalCustodyEvents).append("\n");

        report.append("============================================================\n");
        report.append("              END OF CASE INVESTIGATION REPORT\n");
        report.append("============================================================\n");

        // Create output directory

        Files.createDirectories(outputDirectory);

        // Create a unique report file
        Path reportFile =
                Files.createTempFile(outputDirectory, "Case_Report_" + caseId + "_", ".txt");

        try {
            Files.write(
                    reportFile,
                    report.toString().getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            Files.deleteIfExists(reportFile);
            throw e;
        }

        return reportFile.toAbsolutePath().toString();
    }

    // Format date safely
    private String formatDate(LocalDateTime dateTime) {

        if (dateTime == null) {
            return "N/A";
        }

        return dateTime.format(DATE_FORMAT);
    }

    // Handle null or empty values
    private String valueOrNA(String value) {

        if (value == null || value.trim().isEmpty()) {
            return "N/A";
        }

        return value;
    }
}
