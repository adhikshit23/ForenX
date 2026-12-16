package services;

import models.AuditLog;

public class AuditServiceTest {

    public static void main(String[] args) throws Exception {
        testsupport.TestSession.login();
        try {

            System.out.println("--- INSERT AUDIT LOG ---");

            AuditService.logActivity(
                    authentication.Login.getCurrentUser().getUserId(),
                    "Testing audit log database integration",
                    "TEST",
                    1001,
                    1,
                    "SUCCESS");

            System.out.println("\n--- FETCH AUDIT LOGS ---");

            for (AuditLog log : AuditService.getAuditLogs()) {
                System.out.println(log);
            }
        } finally {
            authentication.LoginService.logout();
        }
    }
}
