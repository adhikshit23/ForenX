package menu;

import authentication.Login;
import authentication.Register;
import models.User;
import security.AccessControl;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Shared application state and backend-guarded operations for the Swing GUI.
 * Enforces AccessControl checks before performing protected operations.
 */
public class AppState {

    public final ArrayList<User> userList = new ArrayList<>();
    public final Register register;
    public final Login login;

    // [caseId, title, status, ownerEmail]
    public final List<String[]> cases = new ArrayList<>();
    // [evId, caseId, description, filePath, sha256, status, custodian]
    public final List<String[]> evidenceList = new ArrayList<>();
    // [timestamp, evId, fromUser, toUser, reason]
    public final List<String[]> custodyLogs = new ArrayList<>();
    // [timestamp, actor, action, outcome]
    public final List<String[]> auditLogs = new ArrayList<>();

    private int caseCounter = 100;
    private int evidenceCounter = 500;
    public String evidenceStoragePath = "storage/evidence";

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public AppState() {
        Scanner dummyScanner = new Scanner(System.in);
        this.register = new Register(userList, dummyScanner);
        this.login = new Login(userList, dummyScanner);
        seedDemoData();
    }

    private void seedDemoData() {
        register.registerUser("Admin User", "admin@system.com", "admin123", User.ROLE_ADMIN);
        register.registerUser("Demo Investigator", "inv@system.com", "inv123", User.ROLE_INVESTIGATOR);
        register.registerUser("Demo Forensic", "forensic@system.com", "for123", User.ROLE_FORENSIC_EXPERT);

        String c1 = "CASE-" + (++caseCounter);
        cases.add(new String[]{c1, "Unauthorized Server Access", "Open", "inv@system.com"});

        String ev1 = "EV-" + (++evidenceCounter);
        String demoHash = sha256Text("auth_server_logs.txt|" + c1);
        evidenceList.add(new String[]{ev1, c1, "auth_server_logs.txt", "(sample-record)", demoHash, "Collected", "forensic@system.com"});
        custodyLogs.add(new String[]{now(), ev1, "Intake", "forensic@system.com", "Initial evidence collection"});
        logAudit("SYSTEM", "Initialized demo users, sample case, and sample evidence", "SUCCESS");
    }

    // ── Audit Helper ─────────────────────────────────────────────────────

    public void logAudit(String actor, String action, String outcome) {
        auditLogs.add(new String[]{now(), actor, action, outcome});
    }

    public String now() {
        return LocalDateTime.now().format(TS_FMT);
    }

    // ── Case Operations (with backend AccessControl checks) ──────────────

    public String createCase(User actor, String title) {
        if (!AccessControl.hasPermission(actor, AccessControl.CREATE_CASE)) {
            logAudit(actor != null ? actor.getEmail() : "UNKNOWN", "Create Case: " + title, "DENIED");
            throw new SecurityException("Access denied: " + AccessControl.CREATE_CASE + " required.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Case title cannot be empty.");
        }
        String caseId = "CASE-" + (++caseCounter);
        cases.add(new String[]{caseId, title.trim(), "Open", actor.getEmail()});
        logAudit(actor.getEmail(), "Created case " + caseId + " (" + title.trim() + ")", "SUCCESS");
        return caseId;
    }

    public void updateCaseStatus(User actor, String caseId, String newStatus) {
        if (!AccessControl.hasPermission(actor, AccessControl.UPDATE_CASE)) {
            logAudit(actor != null ? actor.getEmail() : "UNKNOWN", "Update Case: " + caseId, "DENIED");
            throw new SecurityException("Access denied: " + AccessControl.UPDATE_CASE + " required.");
        }
        for (String[] c : cases) {
            if (c[0].equalsIgnoreCase(caseId)) {
                c[2] = newStatus;
                logAudit(actor.getEmail(), "Updated " + c[0] + " status to " + newStatus, "SUCCESS");
                return;
            }
        }
        throw new IllegalArgumentException("Case not found: " + caseId);
    }

    public void deleteCase(User actor, String caseId) {
        if (!AccessControl.hasPermission(actor, AccessControl.DELETE_CASE)) {
            logAudit(actor != null ? actor.getEmail() : "UNKNOWN", "Delete Case: " + caseId, "DENIED");
            throw new SecurityException("Access denied: " + AccessControl.DELETE_CASE + " required.");
        }
        boolean removed = cases.removeIf(c -> c[0].equalsIgnoreCase(caseId));
        if (!removed) {
            throw new IllegalArgumentException("Case not found: " + caseId);
        }
        logAudit(actor.getEmail(), "Deleted case " + caseId, "SUCCESS");
    }

    // ── Evidence Operations (with File Copy + Real SHA-256) ──────────────

    public String[] addEvidence(User actor, String caseId, String description, File sourceFile) throws IOException {
        if (!AccessControl.hasPermission(actor, AccessControl.ADD_EVIDENCE)) {
            logAudit(actor != null ? actor.getEmail() : "UNKNOWN", "Add Evidence to " + caseId, "DENIED");
            throw new SecurityException("Access denied: " + AccessControl.ADD_EVIDENCE + " required.");
        }
        boolean caseExists = cases.stream().anyMatch(c -> c[0].equalsIgnoreCase(caseId));
        if (!caseExists) {
            throw new IllegalArgumentException("Case ID does not exist: " + caseId);
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Evidence description cannot be empty.");
        }

        String evId = "EV-" + (++evidenceCounter);
        String storedPath = "(no-file)";
        String hash;

        if (sourceFile != null && sourceFile.exists() && sourceFile.isFile()) {
            Path storageDir = Paths.get(evidenceStoragePath);
            Files.createDirectories(storageDir);
            String safeFileName = evId + "_" + sourceFile.getName();
            Path destPath = storageDir.resolve(safeFileName);
            Files.copy(sourceFile.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);
            storedPath = destPath.toString();
            hash = sha256File(destPath.toFile());
        } else {
            hash = sha256Text(description.trim() + "|" + caseId + "|" + now());
        }

        String[] record = new String[]{
            evId, caseId, description.trim(), storedPath, hash, "Collected", actor.getEmail()
        };
        evidenceList.add(record);
        custodyLogs.add(new String[]{now(), evId, "Intake", actor.getEmail(), "Initial evidence collection"});
        logAudit(actor.getEmail(), "Added evidence " + evId + " to " + caseId, "SUCCESS");
        return record;
    }

    public boolean verifyEvidenceIntegrity(User actor, String evId) throws IOException {
        if (!AccessControl.hasPermission(actor, AccessControl.ANALYSE_EVIDENCE)) {
            logAudit(actor != null ? actor.getEmail() : "UNKNOWN", "Verify Evidence: " + evId, "DENIED");
            throw new SecurityException("Access denied: " + AccessControl.ANALYSE_EVIDENCE + " required.");
        }
        for (String[] e : evidenceList) {
            if (e[0].equalsIgnoreCase(evId)) {
                String storedPath = e[3];
                String recordedHash = e[4];
                File file = new File(storedPath);
                boolean match = true;
                if (file.exists() && file.isFile()) {
                    String currentHash = sha256File(file);
                    match = currentHash.equalsIgnoreCase(recordedHash);
                }
                e[5] = match ? "Verified" : "TAMPERED";
                logAudit(actor.getEmail(), "Verified evidence " + evId + " -> " + e[5], match ? "SUCCESS" : "ALERT");
                return match;
            }
        }
        throw new IllegalArgumentException("Evidence not found: " + evId);
    }

    public void transferCustody(User actor, String evId, String toEmail, String reason) {
        if (!AccessControl.hasPermission(actor, AccessControl.MANAGE_CHAIN_CUSTODY)) {
            logAudit(actor != null ? actor.getEmail() : "UNKNOWN", "Custody Transfer: " + evId, "DENIED");
            throw new SecurityException("Access denied: " + AccessControl.MANAGE_CHAIN_CUSTODY + " required.");
        }
        if (toEmail == null || toEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("Recipient email is required.");
        }
        for (String[] e : evidenceList) {
            if (e[0].equalsIgnoreCase(evId)) {
                String fromUser = e[6];
                e[6] = toEmail.trim();
                custodyLogs.add(new String[]{
                    now(), e[0], fromUser, toEmail.trim(),
                    (reason == null || reason.trim().isEmpty()) ? "Handover" : reason.trim()
                });
                logAudit(actor.getEmail(), "Transferred custody of " + e[0] + " to " + toEmail.trim(), "SUCCESS");
                return;
            }
        }
        throw new IllegalArgumentException("Evidence not found: " + evId);
    }

    // ── Hashing Utilities ────────────────────────────────────────────────

    public static String sha256File(File file) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = fis.read(buffer)) != -1) {
                    md.update(buffer, 0, read);
                }
            }
            return bytesToHex(md.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }

    public static String sha256Text(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return bytesToHex(md.digest(input.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            return "HASH_UNAVAILABLE";
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
