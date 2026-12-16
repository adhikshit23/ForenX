# Testing ForenX

## Automated regression suite

From the repository root in PowerShell:

```powershell
./scripts/check.ps1
```

Requirements: JDK and the bundled JDBC driver. No database is required for `RegressionTests`. Tests use in-memory DAO doubles and temporary files; temporary files are removed after execution. The suite throws on failures even without Java's `-ea` flag.

Coverage: pending registration, invalid credentials, session clearing, role enforcement, case validation/duplicates/status/search/sorting, console input recovery, known SHA-256 digest, file tampering, failed persistence cleanup, collection semantics, stream summary, custody validation, and integrated text report content.

When `DB_PASSWORD` is unset, the runner also verifies that five real DAO failure paths expose the missing configuration instead of returning empty data.

See [test-evidence.txt](test-evidence.txt) for the captured execution. Live MySQL success paths have not yet been executed in this environment because a database password is not configured.

## Isolated MySQL integration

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

The integration test creates unique fixture users, a case, evidence, and custody entries. It checks database login and approval, updates, generated keys, role denial, hash verification, tamper status persistence, reports, audit retrieval, and foreign-key protection. Its `finally` block removes only its own rows/files. If the database disconnects during cleanup, fixture rows may remain; use the disposable database accordingly.

Restore `DB_URL` to `jdbc:mysql://localhost:3306/digital_evidence_db` before launching the normal application. Remove `DB_PASSWORD` from the terminal environment when finished if it is no longer needed.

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
