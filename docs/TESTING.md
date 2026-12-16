# Testing ForenX

## Automated regression suite

From the repository root in PowerShell:

```powershell
./scripts/check.ps1
```

Requirements: JDK and the bundled JDBC driver. No database is required for `RegressionTests`. Tests use in-memory DAO doubles and temporary files; temporary files are removed after execution. The suite throws on failures even without Java's `-ea` flag.

Coverage: pending registration, invalid credentials, session clearing, role enforcement, case validation/duplicates/status/search/sorting, console input recovery, known SHA-256 digest, file tampering, failed persistence cleanup, collection semantics, stream summary, custody validation, and integrated text report content.

When `DB_PASSWORD` is unset, the runner also verifies that five real DAO failure paths expose the missing configuration instead of returning empty data.

See [test-evidence.txt](test-evidence.txt) for the captured execution. Real MySQL success paths and all five authenticated legacy entry points have also passed; see [mysql-test-evidence.txt](mysql-test-evidence.txt). The server used was a temporary isolated instance, not the normal application database.

## Automatic temporary MySQL instance (Windows)

With Python 3 and MySQL server/client binaries installed:

```powershell
./scripts/check.ps1
python scripts/test-isolated-mysql.py
```

Use `--mysql-bin "C:\path\to\MySQL\bin"` if MySQL is installed elsewhere. The runner initializes a new temporary data directory, binds a separate local port, uses a random database password only in child-process environments, imports the sample schema, and runs the integration suite plus five legacy entry points. It stops its own server and removes its temporary files afterwards. It does not stop, reconfigure, or access the installed MySQL service. Python is a test-runner dependency only; the application remains Java.

The database tests cover normal operations, rejected deletion of linked evidence, successful deletion of an empty audited case, and transaction rollback after an injected deletion failure. The temporary root account can create/drop the test trigger used for fault injection.

## Manually configured MySQL integration

Use a separate development database. The integration runner refuses the normal application database.

From the repository root, launch `mysql -u root -p`, then run:

```sql
CREATE DATABASE IF NOT EXISTS forenx_ce4_test;
USE forenx_ce4_test;
SOURCE database/digital_evidence_db.sql;
EXIT;
```

The dump recreates tables and inserts sample data. Only import it into this disposable test database.

In PowerShell, configure the connection locally (do not commit passwords):

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/forenx_ce4_test"
$env:DB_USER = "root"
$secret = Read-Host "MySQL password" -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', $secret).Password
./scripts/check.ps1 -Integration
```

The integration test creates unique fixture users, a case, evidence, and custody entries. It checks database login and approval, updates, generated keys, role denial, hash verification, tamper status persistence, reports, audit retrieval, evidence protection, deletion with audit preservation, and rollback. The test user needs CREATE TRIGGER privileges in this disposable database for the rollback check. Its `finally` block removes only its own rows/files. If the database disconnects during cleanup, fixture rows may remain; use the disposable database accordingly.

Restore `DB_URL` to `jdbc:mysql://localhost:3306/digital_evidence_db` before launching the normal application. Remove `DB_PASSWORD` from the terminal environment when finished if it is no longer needed.

## Authenticated legacy entry points

`CustodyModuleTest`, `services.CustodyServiceTest`, `EvidenceModuleTest`, `EvidenceMenuTest`, and `services.AuditServiceTest` have moved from `src/` to `tests/`. Their class names are unchanged. They now establish a real authenticated session and always log out. They refuse to run against a database other than `forenx_ce4_test`.

The automatic runner configures the sample administrator for these programs. To run them manually, compile with `scripts/check.ps1`, configure the disposable database above, and set `FORENX_TEST_USERNAME` and `FORENX_TEST_PASSWORD` to an approved administrator from that database. For example:

```powershell
java -cp "lib/*;out" CustodyModuleTest
java -cp "lib/*;out" services.CustodyServiceTest
java -cp "lib/*;out" EvidenceModuleTest
```

These legacy demonstrations insert sample data in the test database. Use the automatic runner if you want disposable files and database data cleaned up together.

## Manual demonstration checks

| Scenario | Expected result |
| --- | --- |
| Wrong password or pending user | Login denied |
| Non-numeric menu input | Re-prompt without crash |
| Blank case title / duplicate ID | Operation rejected |
| Investigator attempts deletion or verification | Permission denied |
| Missing source file | Error; no successful registration |
| Unchanged stored evidence | Hash verification succeeds |
| Modify a disposable stored copy | Verification fails; status becomes compromised |
| Missing database credentials / stopped test database | Visible database error, not an empty list |
| Generate a report as admin/forensic expert | New readable file with matching case, evidence, custody |
| Logout / end console input | Session cleared; application exits |

Do not change real evidence for a demo. Use a throwaway source and the stored copy belonging to your demo record. Do not stop a shared database service to test outage handling.

## Local teammate setup checks

Run `python scripts/test-isolated-mysql.py --setup-only` to test the PowerShell setup script against a temporary MySQL instance. Eleven checks cover a fresh import, session configuration, repeat runs preserving edited data/additional tables, refusal to overwrite partial databases, and environment restoration after failure. Captured results: [local-setup-test-evidence.txt](local-setup-test-evidence.txt).
