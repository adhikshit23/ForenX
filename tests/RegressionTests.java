import authentication.Login;
import authentication.LoginService;
import authentication.Register;
import authentication.RegistrationService;

import database.*;

import evidence.*;

import exceptions.*;

import models.*;

import reports.ReportGenerator;

import services.*;

import utilities.FileHelper;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

/** Deterministic regression tests with explicit checks, real files, and in-memory DAO doubles. */
public class RegressionTests {
    private static int passed;
    private static Path temporary;

    @FunctionalInterface
    interface Checked {
        void run() throws Exception;
    }

    public static void main(String[] args) throws Exception {
        temporary = Files.createTempDirectory("forenx-regression-");
        try {
            authenticationTests();
            caseTests();
            menuTests();
            evidenceTests();
            custodyAndReportTests();
            System.out.println("PASS: " + passed + " regression checks");
        } finally {
            Login.logout();
            try (var paths = Files.walk(temporary)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList())
                    Files.delete(path);
            }
        }
    }

    static void check(boolean result, String name) {
        if (!result) throw new AssertionError(name);
        passed++;
        System.out.println("PASS " + name);
    }

    static void expect(Class<? extends Throwable> type, Checked action, String name)
            throws Exception {
        try {
            action.run();
        } catch (Throwable e) {
            if (!type.isInstance(e)) throw new AssertionError(name + ": unexpected " + e, e);
            check(true, name);
            return;
        }
        throw new AssertionError(name + ": expected " + type.getSimpleName());
    }

    static void session(String role) {
        Login.setCurrentUser(new User(1, "test-user", "unused", role, "APPROVED"));
    }

    static InvestigationCase caseRecord(int id, String title) {
        return new InvestigationCase(id, title, "Description", "Document", "1", "Test User");
    }

    static void authenticationTests() throws Exception {
        User pending = Register.registerUser("  reviewer  ", "test-password", "INVESTIGATOR");
        check(
                pending.getUsername().equals("reviewer") && pending.getStatus().equals("PENDING"),
                "registration normalizes username and requires approval");
        check(
                !pending.getPassword().equals("test-password")
                        && security.PasswordManager.verifyPassword(
                                "test-password", pending.getPassword()),
                "password stored as a verifiable hash");
        expect(
                InvalidUserException.class,
                () -> Register.registerUser("", "test-password", "INVESTIGATOR"),
                "blank username rejected");
        expect(
                InvalidUserException.class,
                () -> Register.registerUser("name", "123", "INVESTIGATOR"),
                "short password rejected");
        expect(
                InvalidUserException.class,
                () -> Register.registerUser("name", "test-password", "ADMIN"),
                "self-registration cannot create administrators");
        session("ADMIN");
        check(
                !LoginService.login("", "") && !Login.isLoggedIn(),
                "failed login clears earlier session");
        expect(
                SecurityException.class,
                () -> new CaseService().getAllCases(),
                "anonymous service access denied before JDBC");
        session("INVESTIGATOR");
        expect(
                SecurityException.class,
                () -> RegistrationService.approveUser(pending),
                "investigator cannot bypass approval menu");
        expect(
                SecurityException.class,
                () -> new CaseService().deleteCase(1, "ADMIN"),
                "forged role argument cannot authorize deletion");
        expect(
                SecurityException.class,
                () -> new ReportGenerator().generateCaseReport(1),
                "report permission enforced outside menu");
    }

    static void caseTests() throws Exception {
        session("ADMIN");
        MemoryCases dao = new MemoryCases();
        CaseService service = new CaseService(dao);
        expect(
                IllegalArgumentException.class,
                () -> service.createCase(caseRecord(0, "valid")),
                "nonpositive case ID rejected");
        expect(
                IllegalArgumentException.class,
                () -> service.createCase(caseRecord(1, "  ")),
                "blank title rejected");
        check(service.createCase(caseRecord(1, "Device theft")), "case creation succeeds");
        check(!service.createCase(caseRecord(1, "Duplicate")), "duplicate case rejected");
        check(
                service.changeCaseStatus(1, " closed ")
                        && dao.rows.get(1).getStatus().equals("Closed"),
                "status is validated and canonicalized");
        expect(
                IllegalArgumentException.class,
                () -> service.changeCaseStatus(1, "invalid"),
                "unknown status rejected");
        check(service.searchByKeyword("THEFT").size() == 1, "case search ignores letter case");
        check(service.filterByStatus("closed").size() == 1, "status filter matches records");
        InvestigationCase unknownDate = caseRecord(2, "No date");
        unknownDate.setCreatedAt(null);
        dao.rows.put(2, unknownDate);
        check(
                service.getCasesSortedByDate(true).get(1).getCaseId() == 2,
                "unknown date sorted last");
        check(!service.updateCase(999, "Title", "", ""), "missing update does not claim success");
        CaseService broken =
                new CaseService(
                        new CaseDAO() {
                            public List<InvestigationCase> getAllCases() {
                                throw new DataAccessException(
                                        "Fetch failed", new IOException("offline"));
                            }
                        });
        expect(
                DataAccessException.class,
                broken::getAllCases,
                "database outage propagates instead of empty results");
    }

    static void menuTests() throws Exception {
        session("ADMIN");
        MemoryCases dao = new MemoryCases();
        dao.rows.put(1, caseRecord(1, "Console fixture"));
        java.io.PrintStream original = System.out;
        java.io.ByteArrayOutputStream captured = new java.io.ByteArrayOutputStream();
        try (java.io.PrintStream output = new java.io.PrintStream(captured)) {
            System.setOut(output);
            new menu.CaseMenu(new CaseService(dao), new Scanner("invalid\n 2 \n0\n")).displayMenu();
        } finally {
            System.setOut(original);
        }
        check(
                captured.toString().contains("Enter a valid number")
                        && captured.toString().contains("Console fixture"),
                "console menu recovers from invalid input and accepts whitespace");
    }

    static void evidenceTests() throws Exception {
        session("ADMIN");
        MemoryEvidence dao = new MemoryEvidence();
        Path storage = temporary.resolve("storage");
        FileHelper files = new FileHelper(storage);
        EvidenceHashService hashing = new EvidenceHashService();
        EvidenceService service = new EvidenceService(dao, files, hashing);
        Path source = temporary.resolve("source.txt");
        Files.writeString(source, "abc");
        check(
                hashing.generateHash(source.toString())
                        .equals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"),
                "SHA-256 matches known vector");
        check(
                !files.fileExists(null) && !files.fileExists(temporary.toString()),
                "null paths and directories rejected");
        expect(
                IOException.class,
                () -> service.registerEvidence(1, "file", "", "Document", "missing-file", "User"),
                "missing source rejected");
        expect(
                IllegalArgumentException.class,
                () -> service.registerEvidence(1, "file", "", "", source.toString(), "User"),
                "blank evidence type rejected");
        Evidence item =
                service.registerEvidence(1, "Example", "", "Document", source.toString(), "User");
        check(service.verifyEvidenceIntegrity(item.getEvidenceId()), "unchanged copy verifies");
        check(
                !source.toString().equals(item.getFilePath())
                        && Files.readString(source).equals("abc"),
                "source preserved while evidence copy is stored");
        Files.writeString(Path.of(item.getFilePath()), "tampered");
        check(
                !service.verifyEvidenceIntegrity(item.getEvidenceId())
                        && item.getStatus().equals("INTEGRITY_COMPROMISED"),
                "tampering is detected and persisted");
        dao.save = false;
        long before;
        try (var paths = Files.list(storage)) {
            before = paths.count();
        }
        expect(
                IOException.class,
                () ->
                        service.registerEvidence(
                                1, "Rejected", "", "Document", source.toString(), "User"),
                "failed insert is reported");
        try (var paths = Files.list(storage)) {
            check(paths.count() == before, "failed insert removes only its new copy");
        }
        dao.fail = true;
        expect(
                DataAccessException.class,
                () ->
                        service.registerEvidence(
                                1, "Offline", "", "Document", source.toString(), "User"),
                "JDBC failure during registration propagates");
        try (var paths = Files.list(storage)) {
            check(
                    paths.count() == before + 1 && Files.exists(source),
                    "uncertain insert retains evidence copy and source");
        }
        Evidence[] committed = new Evidence[1];
        EvidenceDAO committedThenFailed =
                new EvidenceDAO() {
                    public boolean insertEvidence(Evidence row) {
                        row.setEvidenceId(123);
                        committed[0] = row;
                        throw new DataAccessException(
                                "Close failed after commit", new IOException("connection lost"));
                    }
                };
        EvidenceService uncertain = new EvidenceService(committedThenFailed, files, hashing);
        expect(
                DataAccessException.class,
                () ->
                        uncertain.registerEvidence(
                                1, "Committed", "", "Document", source.toString(), "User"),
                "post-commit exception is reported as uncertain");
        check(
                Files.exists(Path.of(committed[0].getFilePath())),
                "post-commit exception cannot delete registered evidence");
        check(
                Files.readString(Path.of(committed[0].getFilePath())).equals("abc"),
                "retained evidence bytes are unchanged");
        session("INVESTIGATOR");
        expect(
                SecurityException.class,
                () -> service.verifyEvidenceIntegrity(item.getEvidenceId()),
                "unauthorized verification denied at service boundary");
        session("ADMIN");
        dao.fail = false;
        dao.save = true;
        service.registerEvidence(1, "Second", "", "Image", source.toString(), "User");
        service.registerEvidence(1, "Third", "", "Document", source.toString(), "User");
        check(service.getUniqueEvidenceTypes().size() == 2, "HashSet deduplicates evidence types");
        check(
                new ArrayList<>(service.getUniqueEvidenceTypesInOrder())
                        .equals(List.of("Document", "Image")),
                "LinkedHashSet preserves encounter order");
        check(
                new ArrayList<>(service.getUniqueEvidenceTypesSorted())
                        .equals(List.of("Document", "Image")),
                "TreeSet sorts evidence types");
        String summary =
                SummaryService.describe(List.of(caseRecord(1, "Demo")), dao.getAllEvidence());
        check(
                summary.contains("Cases: 1")
                        && summary.contains("Document: 2")
                        && summary.contains("Flagged evidence: 1"),
                "stream summary counts cases, types, and flagged evidence");
        Files.delete(Path.of(item.getFilePath()));
        expect(
                IOException.class,
                () -> service.verifyEvidenceIntegrity(item.getEvidenceId()),
                "missing stored evidence is reported");
    }

    static void custodyAndReportTests() throws Exception {
        session("ADMIN");
        MemoryCustody dao = new MemoryCustody();
        CustodyService service = new CustodyService(dao);
        expect(
                IllegalArgumentException.class,
                () -> service.recordCustodyEvent(1, "Transfer", "", "Receiver", ""),
                "custody sender required");
        expect(
                IllegalArgumentException.class,
                () -> service.recordCustodyEvent(1, "Transfer", "Sender", "", ""),
                "custody recipient required");
        service.recordCustodyEvent(1, "Transfer", "Sender", "Receiver", "Sealed");
        check(service.getCustodyHistory(1).getTotalRecords() == 1, "custody history retains event");
        CustodyChainRecord chain = service.getCustodyHistory(1);
        expect(
                UnsupportedOperationException.class,
                () -> chain.getCustodyRecords().clear(),
                "custody history view cannot be mutated");
        expect(
                IllegalArgumentException.class,
                () ->
                        chain.addRecord(
                                new CustodyRecord(
                                        2, 99, "Transfer", "A", "B", "", LocalDateTime.now())),
                "cross-evidence custody record rejected");
        MemoryCases cases = new MemoryCases();
        cases.rows.put(1, caseRecord(1, "Report fixture"));
        MemoryEvidence evidence = new MemoryEvidence();
        Evidence item = new Evidence();
        item.setEvidenceId(1);
        item.setCaseId(1);
        item.setEvidenceName("Exhibit A");
        evidence.rows.add(item);
        ReportGenerator reports =
                new ReportGenerator(cases, evidence, dao, temporary.resolve("reports"));
        Path report = Path.of(reports.generateCaseReport(1));
        String text = Files.readString(report);
        check(
                text.contains("Report fixture")
                        && text.contains("Exhibit A")
                        && text.contains("Sealed"),
                "report integrates case, evidence, and custody");
        check(
                !report.equals(Path.of(reports.generateCaseReport(1))),
                "repeated report exports do not overwrite");
        check(reports.generateCaseReport(999) == null, "missing case does not create a report");
        session("FORENSIC_EXPERT");
        check(reports.generateCaseReport(1) != null, "forensic expert can generate report");
        expect(
                SecurityException.class,
                () -> service.recordCustodyEvent(1, "Transfer", "A", "B", ""),
                "forensic expert cannot record transfers");
    }

    static class MemoryCases extends CaseDAO {
        final Map<Integer, InvestigationCase> rows = new LinkedHashMap<>();

        public InvestigationCase getCaseById(int id) {
            return rows.get(id);
        }

        public List<InvestigationCase> getAllCases() {
            return new ArrayList<>(rows.values());
        }

        public boolean insertCase(InvestigationCase value) {
            rows.put(value.getCaseId(), value);
            return true;
        }

        public boolean updateCase(InvestigationCase value) {
            return rows.replace(value.getCaseId(), value) != null;
        }

        public boolean updateCaseStatus(int id, String status) {
            rows.get(id).setStatus(status);
            return true;
        }
    }

    static class MemoryEvidence extends EvidenceDAO {
        final List<Evidence> rows = new ArrayList<>();
        boolean save = true;
        boolean fail;

        public boolean insertEvidence(Evidence value) {
            if (fail) throw new DataAccessException("Insert failed", new IOException("offline"));
            if (!save) return false;
            value.setEvidenceId(rows.size() + 1);
            rows.add(value);
            return true;
        }

        public List<Evidence> getAllEvidence() {
            return new ArrayList<>(rows);
        }

        public Evidence getEvidenceById(int id) {
            return rows.stream().filter(e -> e.getEvidenceId() == id).findFirst().orElse(null);
        }

        public List<Evidence> getEvidenceByCaseId(int id) {
            return rows.stream().filter(e -> e.getCaseId() == id).toList();
        }

        public boolean updateEvidenceStatus(int id, String status) {
            getEvidenceById(id).setStatus(status);
            return true;
        }
    }

    static class MemoryCustody extends CustodyDAO {
        final List<CustodyRecord> rows = new ArrayList<>();

        public boolean insertCustodyRecord(CustodyRecord value) {
            value.setRecordId(rows.size() + 1);
            rows.add(value);
            return true;
        }

        public List<CustodyRecord> getCustodyHistory(int id) {
            return rows.stream().filter(r -> r.getEvidenceId() == id).toList();
        }
    }
}
