# ForenX architecture

ForenX is a single-process Java console application. It uses MySQL for records and local files for evidence and reports. No web frontend, Swing, or JavaFX is required to run it.

```mermaid
flowchart LR
    User[Console input] --> Main[Main and menu classes]
    Main --> Auth[Login and role checks]
    Main --> Services[Case / Evidence / Custody services]
    Services --> DAOs[JDBC data access objects]
    DAOs --> DB[(MySQL)]
    Services --> Files[FileHelper and SHA-256]
    Files --> Storage[storage directory]
    Main --> Reports[ReportGenerator]
    Reports --> DAOs
    Reports --> Exports[generated_reports directory]
```

## Responsibilities

| Package | Responsibility | Example design decision |
| --- | --- | --- |
| `models` | Encapsulated domain state | `InvestigationCase` implements `Comparable` |
| `authentication` | Session, login, registration, account approval | Only `APPROVED` users may log in |
| `security` | Permission policy and password hashing | Services check the actual session; a role argument alone is insufficient |
| `menu` | Input and readable output | One shared `Scanner`; integer input can be retried |
| `services` | Validation and operations | Constructor-injected DAOs make isolated tests possible |
| `database` | SQL and row-to-object mapping | `PreparedStatement` parameters; try-with-resources closes JDBC resources |
| `evidence`, `utilities` | File copies, hashes, custody collections | Original evidence file is retained; copies use UUID names |
| `reports` | Build and write an investigation report | Unique UTF-8 output files; no GUI dependency |
| `exceptions` | Domain and persistence failures | Checked `InvalidUserException`; unchecked `DataAccessException` with original cause |

## Persistence and data flow

`users` contains credentials, roles, and approval status. `investigation_cases` contains case details. Each `evidence` row references a case and stores a file path, size, and SHA-256 hash. `custody_records` references an evidence item. `audit_logs` references a user and optionally a case/evidence item. Foreign keys preserve referential integrity.

Registration validates input, hashes a password, and inserts a pending user. Login retrieves that user and verifies approval and password hash before setting the session. An unsuccessful sign-in clears any earlier session.

Evidence registration validates input, copies the source into `storage/`, computes the copied file's hash, then stores its metadata. The service removes its new copy only when a failure occurs before the insert or the DAO explicitly rejects the insert. If the insert throws, its outcome may be uncertain: the copy is retained and the error reports its path for reconciliation. This also protects evidence when a write succeeds but closing the JDBC resource fails. Verification compares the current hash with the recorded hash and persists `INTEGRITY_COMPROMISED` on mismatch. A failed status update is surfaced explicitly.

A report reads a case, its evidence, and custody records, then writes a uniquely named text file. Permission enforcement occurs in `ReportGenerator` as well as the menu. A database failure propagates instead of silently producing a report with missing records.

## Java concepts demonstrated

- Encapsulation and constructors: domain models and service dependencies.
- Polymorphism: `Comparable<InvestigationCase>`, `Comparator` sorting, collection interfaces, and test DAO subclasses.
- Generics: `List<Evidence>`, `Set<String>`, and `Map<String, Long>`.
- Collections: `ArrayList` for records; `HashSet` for uniqueness; `LinkedHashSet` for encounter order; `TreeSet` for sorted types.
- Lambdas/streams: case filtering, deterministic sorting, and grouped counts in `SummaryService` using `TreeMap` and `Collectors.groupingBy`.
- Exceptions: input validation, permission failures, checked file errors, and JDBC error propagation.
- File I/O: buffered byte reads for hashing, evidence copying, and UTF-8 text reports.
- JDBC: parameter binding, generated keys, typed getters, and resource management.

The application is intentionally sequential. There is one console interaction and one in-process session; adding concurrent operations would require redesigning session and database coordination. The circular says to use concurrency where appropriate; this version does not claim a multithreading implementation.

## Limits to explain accurately

- Tests with DAO doubles verify Java logic, not MySQL SQL execution. The separate integration suite has now passed against a temporary real MySQL instance.
- Audit writes are separate from business writes. An audit failure prints a warning; the earlier operation may already have succeeded.
- File copying and SQL inserts are not one distributed transaction. Cleanup is best effort; interrupted processes or uncertain network outcomes require reconciliation.
- Case deletion locks the case row, rejects linked evidence, annotates audit descriptions with the original ID/title, clears their case reference, and deletes the case in one transaction. Any failure rolls back these changes. Audit entries are never deleted by this operation; cases with evidence must be closed instead.
- SHA-256 password hashing is unsalted; it is not a production password-storage design. Evidence storage is not encrypted.
- Services enforce session permissions; the DAO layer is an internal persistence layer, not a public authorization API.
