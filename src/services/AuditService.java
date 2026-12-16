package services;

import database.AuditDAO;

import models.AuditLog;

import java.time.LocalDateTime;
import java.util.List;

public class AuditService {

    private static final AuditDAO auditDAO = new AuditDAO();

    // Create and save audit log in database
    public static void logActivity(
            int userId,
            String activityDescription,
            String activityType,
            Integer caseId,
            Integer evidenceId,
            String outcome) {

        AuditLog log =
                new AuditLog(
                        userId,
                        activityDescription,
                        activityType,
                        LocalDateTime.now(),
                        caseId,
                        evidenceId,
                        outcome);

        boolean saved;
        try {
            saved = auditDAO.insertAuditLog(log);
        } catch (exceptions.DataAccessException e) {
            System.err.println(
                    "Audit warning: the operation may have completed, but its audit record was not"
                        + " saved. "
                            + e.getMessage());
            return;
        }

        if (saved) {
            System.out.println("Audit log saved successfully. Log ID: " + log.getLogId());
        } else {
            System.out.println("Failed to save audit log.");
        }
    }

    // Display all audit logs
    public static void displayAuditLogs() {
        security.AccessControl.require("VIEW_AUDIT");

        List<AuditLog> auditLogs = auditDAO.getAllAuditLogs();

        if (auditLogs.isEmpty()) {
            System.out.println("No audit logs found.");
            return;
        }

        System.out.println("\n===== AUDIT LOGS =====");

        for (AuditLog log : auditLogs) {
            System.out.println(log);
        }
    }

    // Get all audit logs
    public static List<AuditLog> getAuditLogs() {
        security.AccessControl.require("VIEW_AUDIT");
        return auditDAO.getAllAuditLogs();
    }
}
