import authentication.Login;

import database.*;

import exceptions.DataAccessException;

import models.User;

/** Exercises real DAO exception paths without any database credentials. */
public class DatabaseFailureTests {
    public static void main(String[] args) throws Exception {
        if (System.getenv("DB_PASSWORD") != null && !System.getenv("DB_PASSWORD").isBlank()) {
            throw new IllegalStateException("Run this check with DB_PASSWORD unset.");
        }
        Login.setCurrentUser(new User(1, "test", "unused", "ADMIN", "APPROVED"));
        try {
            RegressionTests.expect(
                    DataAccessException.class,
                    () -> new CaseDAO().getAllCases(),
                    "case DAO exposes configuration failure");
            RegressionTests.expect(
                    DataAccessException.class,
                    () -> new EvidenceDAO().getAllEvidence(),
                    "evidence DAO exposes configuration failure");
            RegressionTests.expect(
                    DataAccessException.class,
                    () -> new CustodyDAO().getCustodyHistory(1),
                    "custody DAO exposes configuration failure");
            RegressionTests.expect(
                    DataAccessException.class,
                    () -> new AuditDAO().getAllAuditLogs(),
                    "audit DAO exposes configuration failure");
            RegressionTests.expect(
                    java.sql.SQLException.class,
                    () -> new UserDAO().getAllUsers(),
                    "user DAO exposes configuration failure");
            System.out.println("PASS: 5 database configuration failure checks");
        } finally {
            Login.logout();
        }
    }
}
