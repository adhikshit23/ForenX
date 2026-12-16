package services;

import models.AuditLog;

public class AuditServiceTest {

    public static void main(String[] args) {

        System.out.println("--- INSERT AUDIT LOG ---");

        AuditService.logActivity(
                1,
                "Testing audit log database integration",
                "TEST",
                1001,
                1,
                "SUCCESS"
        );

        System.out.println("\n--- FETCH AUDIT LOGS ---");

        for (AuditLog log : AuditService.getAuditLogs()) {
            System.out.println(log);
        }
    }
}