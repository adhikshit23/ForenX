import authentication.*;

import database.*;

import exceptions.DataAccessException;

import models.*;

import reports.ReportGenerator;

import security.PasswordManager;

import services.*;

import java.nio.file.*;
import java.sql.*;
import java.util.*;

/**
 * Runs against an explicitly selected disposable MySQL database, never the normal application DB.
 */
public class MySqlIntegrationTests {
    public static void main(String[] args) throws Exception {
        String url = System.getenv("DB_URL");
        if (url == null || !url.matches("jdbc:mysql://[^/]+/forenx_ce4_test(?:\\?.*)?")) {
            throw new IllegalStateException(
                    "Select DB_URL=jdbc:mysql://localhost:3306/forenx_ce4_test and import the"
                            + " schema first.");
        }
        try (Connection connection = DatabaseConnection.getConnection()) {
            if (!"forenx_ce4_test".equals(connection.getCatalog()))
                throw new IllegalStateException("Unexpected database.");
        }
        UserDAO users = new UserDAO();
        String suffix = UUID.randomUUID().toString().replace("-", "");
        User admin =
                new User(
                        "ce4_admin_" + suffix,
                        PasswordManager.hashPassword("test-password"),
                        "ADMIN",
                        "APPROVED");
        User applicant = null;
        int caseId = 1000000 + new java.security.SecureRandom().nextInt(1000000000);
        Path source = Files.createTempFile("forenx-integration-", ".txt");
        Evidence stored = null;
        String report = null;
        boolean createdCase = false;
        final int emptyCaseId = caseId + 1;
        boolean createdEmptyCase = false;
        try {
            RegressionTests.check(users.insertUser(admin), "MySQL inserts administrator");
            RegressionTests.check(
                    LoginService.login(admin.getUsername(), "test-password"),
                    "approved user signs in through JDBC");
            applicant =
                    RegistrationService.register(
                            "ce4_applicant_" + suffix, "test-password", "INVESTIGATOR");
            RegressionTests.check(
                    !LoginService.login(applicant.getUsername(), "test-password"),
                    "pending user cannot sign in");
            RegressionTests.check(
                    LoginService.login(admin.getUsername(), "test-password"),
                    "administrator signs in again");
            RegistrationService.approveUser(applicant);
            RegressionTests.check(
                    LoginService.login(applicant.getUsername(), "test-password"),
                    "approval enables login");
            CaseService cases = new CaseService();
            createdCase =
                    cases.createCase(RegressionTests.caseRecord(caseId, "CE4 integration fixture"));
            RegressionTests.check(createdCase, "MySQL creates case");
            RegressionTests.check(
                    !cases.createCase(RegressionTests.caseRecord(caseId, "Duplicate")),
                    "MySQL rejects duplicate case");
            RegressionTests.check(
                    cases.updateCase(
                            caseId, "Updated fixture", "Integration description", "Document"),
                    "MySQL updates case");
            RegressionTests.check(
                    cases.changeCaseStatus(caseId, "Under Investigation"), "MySQL updates status");
            Files.writeString(source, "Integration evidence");
            EvidenceService evidence = new EvidenceService();
            stored =
                    evidence.registerEvidence(
                            caseId,
                            "Fixture",
                            "Test",
                            "Document",
                            source.toString(),
                            applicant.getUsername());
            final int evidenceId = stored.getEvidenceId();
            RegressionTests.check(evidenceId > 0, "JDBC returns generated evidence key");
            CustodyService custody = new CustodyService();
            custody.recordCustodyEvent(
                    evidenceId, "Transfer", applicant.getUsername(), admin.getUsername(), "Sealed");
            RegressionTests.check(
                    custody.getCustodyHistory(evidenceId).getTotalRecords() == 1,
                    "MySQL persists custody event");
            RegressionTests.expect(
                    SecurityException.class,
                    () -> evidence.verifyEvidenceIntegrity(evidenceId),
                    "investigator verification denied");
            LoginService.login(admin.getUsername(), "test-password");
            RegressionTests.check(
                    evidence.verifyEvidenceIntegrity(evidenceId),
                    "stored file verifies through JDBC");
            Files.writeString(Path.of(stored.getFilePath()), "Modified integration copy");
            RegressionTests.check(
                    !evidence.verifyEvidenceIntegrity(evidenceId),
                    "modified file fails verification");
            RegressionTests.check(
                    evidence.getEvidenceById(evidenceId)
                            .getStatus()
                            .equals("INTEGRITY_COMPROMISED"),
                    "compromised status persists");
            report = new ReportGenerator().generateCaseReport(caseId);
            RegressionTests.check(
                    Files.readString(Path.of(report)).contains("Sealed"),
                    "export includes persisted custody");
            AuditService.logActivity(
                    admin.getUserId(), "Integration check", "TEST", caseId, evidenceId, "SUCCESS");
            RegressionTests.check(
                    AuditService.getAuditLogs().stream()
                            .anyMatch(log -> log.getUserId() == admin.getUserId()),
                    "audit entry persisted");
            RegressionTests.expect(
                    DataAccessException.class,
                    () -> cases.deleteCase(caseId, "ADMIN"),
                    "linked evidence prevents destructive case deletion");
            RegressionTests.check(
                    AuditService.getAuditLogs().stream()
                            .anyMatch(log ->
                                    log.getUserId() == admin.getUserId()
                                            && java.util.Objects.equals(log.getCaseId(), caseId)),
                    "blocked deletion preserves linked audit references");
            createdEmptyCase =
                    cases.createCase(RegressionTests.caseRecord(emptyCaseId, "Empty audited case"));
            RegressionTests.check(createdEmptyCase, "create empty audited case");
            AuditService.logActivity(
                    admin.getUserId(),
                    "Created empty case",
                    "CASE_CREATE",
                    emptyCaseId,
                    null,
                    "SUCCESS");
            String trigger = "ce4_reject_delete_" + suffix;
            try (Connection connection = DatabaseConnection.getConnection();
                    Statement statement = connection.createStatement()) {
                statement.execute(
                        "CREATE TRIGGER "
                                + trigger
                                + " BEFORE DELETE ON investigation_cases FOR EACH ROW SIGNAL"
                                + " SQLSTATE '45000' SET MESSAGE_TEXT = 'Injected deletion"
                                + " failure'");
                try {
                    RegressionTests.expect(
                            DataAccessException.class,
                            () -> cases.deleteCase(emptyCaseId, "ADMIN"),
                            "database failure during deletion is reported");
                    RegressionTests.check(
                            cases.searchCaseById(emptyCaseId) != null, "failed delete keeps case");
                    RegressionTests.check(
                            AuditService.getAuditLogs().stream()
                                    .anyMatch(log ->
                                            java.util.Objects.equals(log.getCaseId(), emptyCaseId)
                                                    && "Created empty case"
                                                            .equals(log.getActivityDescription())),
                            "failed delete rolls back audit changes");
                } finally {
                    statement.execute("DROP TRIGGER " + trigger);
                }
            }
            RegressionTests.check(
                    cases.deleteCase(emptyCaseId, "ADMIN"),
                    "empty case with audit history can be deleted");
            createdEmptyCase = false;
            RegressionTests.check(
                    cases.searchCaseById(emptyCaseId) == null, "deleted case no longer returned");
            RegressionTests.check(
                    AuditService.getAuditLogs().stream()
                            .anyMatch(log ->
                                    log.getUserId() == admin.getUserId()
                                            && log.getCaseId() == null
                                            && log.getActivityDescription()
                                                    .contains(
                                                            "[Deleted case "
                                                                    + emptyCaseId
                                                                    + ": Empty audited case]")),
                    "audit record retains deleted case ID and title");
            RegressionTests.check(
                    !cases.deleteCase(emptyCaseId, "ADMIN"), "repeat deletion returns false");
            System.out.println("PASS: MySQL integration workflow");
        } finally {
            Login.logout();
            // Only remove rows created by this invocation, in foreign-key order.
            try (Connection connection = DatabaseConnection.getConnection()) {
                execute(connection, "DELETE FROM audit_logs WHERE user_id = ?", admin.getUserId());
                if (stored != null) {
                    execute(
                            connection,
                            "DELETE FROM custody_records WHERE evidence_id = ?",
                            stored.getEvidenceId());
                    execute(
                            connection,
                            "DELETE FROM evidence WHERE evidence_id = ?",
                            stored.getEvidenceId());
                }
                if (createdCase)
                    execute(
                            connection,
                            "DELETE FROM investigation_cases WHERE case_id = ?",
                            caseId);
                if (createdEmptyCase)
                    execute(
                            connection,
                            "DELETE FROM investigation_cases WHERE case_id = ?",
                            emptyCaseId);
                if (applicant != null)
                    execute(
                            connection,
                            "DELETE FROM users WHERE user_id = ?",
                            applicant.getUserId());
                execute(connection, "DELETE FROM users WHERE user_id = ?", admin.getUserId());
            } finally {
                if (stored != null) Files.deleteIfExists(Path.of(stored.getFilePath()));
                if (report != null) Files.deleteIfExists(Path.of(report));
                Files.deleteIfExists(source);
            }
        }
    }

    private static void execute(Connection connection, String sql, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }
}
