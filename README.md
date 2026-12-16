# ForenX

### Digital Evidence & Investigation Management System

ForenX is a Java console application for managing investigation cases, digital evidence, and custody records. It combines MySQL persistence with role-based access, SHA-256 file integrity checks, and text reports to help track evidence throughout an investigation.

## Features

- **Case management:** create, view, search by ID, update, sort by date, and change case status. Administrators can delete cases.
- **Evidence management:** register files against cases, copy them into local storage, search records by name, and view unique evidence types.
- **Integrity verification:** calculate a SHA-256 hash when evidence is registered and compare it with the stored file during verification.
- **Chain of custody:** record transfers with sender, recipient, action, remarks, and timestamp; view an evidence item's custody history.
- **User management:** authenticate approved users and let administrators approve or reject pending registrations.
- **Investigation reports:** export case details, evidence records, and custody history to text files in `generated_reports/`.
- **Investigation summary:** group cases by status and evidence by type, with a count of flagged records using Java streams and maps.
- **Audit logging:** record activities such as login, case changes, evidence registration, verification, and custody transfers in MySQL.

## Technology

| Component | Implementation |
| --- | --- |
| Application | Java console menus |
| Database | MySQL, accessed through JDBC |
| Driver | MySQL Connector/J, bundled in `lib/` |
| File integrity | SHA-256 |
| Evidence storage | Local filesystem |
| Reports | UTF-8 text files |
| Build | `javac` and `java`; no Maven or Gradle setup required |

## Run ForenX locally on Windows

Install a Java JDK, Git, and MySQL Server with the `mysql.exe` client. Start the local MySQL service before running setup. Each teammate uses their own database and evidence files.

1. **Open the project folder in PowerShell.** If you already cloned the repository, use the folder that contains `scripts` and `src`. For a new copy, clone either repository into a folder named `ForenX`.

   ```powershell
   git clone https://github.com/adhikshit23/ForenX.git ForenX
   Set-Location ForenX
   ```

2. **Set up the local database.** Enter your local MySQL account password when prompted. The script uses `root` by default, creates `digital_evidence_db` if needed, and imports sample data into an empty database. It preserves existing project records. Wait for `Local database ready` before launching the app.

   ```powershell
   .\scripts\setup-local.ps1
   ```

3. **Launch from the same PowerShell window.** Setup stores the connection settings in the current session. Run setup again when you open a new PowerShell window.

   ```powershell
   .\scripts\run.ps1
   ```

4. **Sign in to ForenX.** If you imported the bundled sample data, enter `project_admin` at the username prompt and `Admin@12345` at the password prompt. The full demo password ends in `12345`. Use your existing application credentials if you’ve already changed them.

For a custom MySQL installation or port, see the [teammate setup guide](docs/TEAM_SETUP.md).

## Getting started (manual setup)

The commands below use **Windows PowerShell**. Run them from the repository root, where `src/`, `lib/`, and `database/` are located.

### 1. Prerequisites

- A Java Development Kit with `java` and `javac` on `PATH`. The project has been compiled with JDK 26.
- A running MySQL server. The included database dump was exported from MySQL 8.0.46.
- The MySQL command-line client or MySQL Workbench.
- Git to clone the repository.

Check your Java installation:

```powershell
java -version
javac -version
```

### 2. Clone the repository

```powershell
git clone https://github.com/adhikshit23/ForenX.git
Set-Location ForenX
```

### 3. Import the database

The [SQL dump](database/digital_evidence_db.sql) includes both table definitions and sample data. Import it into a development database: it drops and recreates the five project tables if they already exist.

Start the MySQL client from the repository root:

```powershell
mysql -u root -p
```

Then run these commands inside the MySQL client:

```sql
CREATE DATABASE IF NOT EXISTS digital_evidence_db;
USE digital_evidence_db;
SOURCE database/digital_evidence_db.sql;
EXIT;
```

Alternatively, create and select `digital_evidence_db` in MySQL Workbench, open the SQL dump, and execute it.

### 4. Configure the connection

Set your MySQL password in the same PowerShell session used to launch Java:

```powershell
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
```

The connection defaults in [DatabaseConnection.java](src/database/DatabaseConnection.java) are:

| Setting | Value |
| --- | --- |
| Host | `localhost` |
| Port | `3306` |
| Database | `digital_evidence_db` |
| User | `root` |
| Password | Read from `DB_PASSWORD` |

To use a different connection, set `DB_URL` and `DB_USER` before launching Java:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/digital_evidence_db"
$env:DB_USER = "root"
```

These are optional; the defaults above are used when they are absent. An unset or blank `DB_PASSWORD` is rejected. JDBC connection and socket timeouts prevent indefinite network waits.

### 5. Compile and launch

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$sources = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -cp "lib/*" -d out $sources
java -cp "lib/*;out" Main
```

You can also compile and launch with `./scripts/run.ps1`.

Keep launching the application from the repository root so evidence and report directories resolve consistently. On Linux or macOS, the Java classpath separator is `:` instead of `;`; the source-discovery command above is PowerShell-specific.

### 6. Sign in

The bundled SQL dump includes this approved demo administrator:

| Field | Demo value |
| --- | --- |
| Username | `project_admin` |
| Password | `Admin@12345` |

These credentials are for the included demo data. The database password in `DB_PASSWORD` is separate from application login passwords.

If you provisioned the schema without sample users, the following helper creates the same administrator:

```powershell
java -cp "lib/*;out" authentication.AdminSetup
```

Skip this helper after importing the supplied dump, because `project_admin` already exists. To choose different bootstrap credentials, edit [AdminSetup.java](src/authentication/AdminSetup.java) before compiling and running it against a database without that account.

## Using the application

After login, the dashboard provides:

```text
1. Case Management
2. Evidence Management
3. User Registration
4. User Management (Admin Only)
5. Audit Logs (Admin Only)
6. Investigation Summary
0. Logout
```

A typical workflow is:

1. Create a case through **Case Management**.
2. Register an evidence file through **Evidence Management**, using the case ID and a valid local file path.
3. Record custody transfers and view the resulting custody history.
4. Verify evidence integrity as an administrator or forensic expert.
5. Choose **Generate Case Report** in the case menu to export the investigation summary.

New users are registered from the dashboard after login. Registrations start as `PENDING`; an administrator must approve them in **User Management** before they can sign in.

### Roles

| Role | Main capabilities |
| --- | --- |
| `ADMIN` | All configured permissions, including case deletion and user approval/rejection |
| `INVESTIGATOR` | View, create, and update cases; add and view evidence; record transfers and view custody history |
| `FORENSIC_EXPERT` | View cases and evidence; verify evidence integrity; view custody history; generate reports |

Permissions are defined in [AccessControl.java](src/security/AccessControl.java) and checked by both menus and service operations. Case reports require `GENERATE_REPORT` (administrator or forensic expert). Administrators can delete cases without evidence. Audit records are retained with the deleted case ID and title; both changes happen in a transaction. Cases containing evidence must be closed instead of deleted.

## Project structure

```text
ForenX/
|-- database/           # MySQL schema and sample data
|-- docs/               # Project report and additional documentation
|-- generated_reports/  # Exported case reports
|-- lib/                # MySQL JDBC driver
|-- src/
|   |-- Main.java       # Console entry point
|   |-- authentication/ # Login, registration, and admin bootstrap
|   |-- database/       # JDBC connection and data access objects
|   |-- evidence/       # Hashing and custody helpers
|   |-- exceptions/     # Application exceptions
|   |-- menu/           # Case, evidence, and user menus
|   |-- models/         # User, case, evidence, custody, and audit models
|   |-- reports/        # Case report generation
|   |-- security/       # Role permissions and password hashing
|   |-- services/       # Application operations and audit logging
|   `-- utilities/      # File storage helpers
|-- storage/            # Copied evidence files
`-- README.md
```

The database contains five related tables: `users`, `investigation_cases`, `evidence`, `custody_records`, and `audit_logs`. Evidence metadata and hashes live in MySQL; the files themselves live on disk.

## Verification

Run the automated suite from PowerShell:

```powershell
./scripts/check.ps1
```

The script compiles production and test sources, runs 52 assertion-based regression checks, and runs five real DAO configuration-failure checks when `DB_PASSWORD` is unset. A failed assertion makes the script fail. Service tests use explicit in-memory DAO doubles and real temporary files; they do not prove MySQL connectivity.

For database integration, see [TESTING.md](docs/TESTING.md). The integration runner only accepts the dedicated `forenx_ce4_test` database and checks login, approval, cases, evidence, custody, hashing, reporting, and audit persistence. The full workflow has passed against a temporary MySQL instance; see [MySQL test evidence](docs/mysql-test-evidence.txt). Your normal database connection still requires local credentials.

Service demos that need authentication now live under `tests/` and use `testsupport.TestSession` to log in to a disposable test database. The isolated MySQL runner executes all five of them. Other older `*Test.java` classes under `src/` remain manual demonstrations; use `scripts/check.ps1` for regression testing.

## Troubleshooting

| Problem | What to check |
| --- | --- |
| Database password is missing | Run `.\scripts\setup-local.ps1`, then `.\scripts\run.ps1` in the same PowerShell window. |
| Connection refused or access denied | Confirm MySQL is running, the password is correct, and the configured host, port, and username match your installation. |
| Unknown database `digital_evidence_db` or missing tables | Run `.\scripts\setup-local.ps1` and wait for `Local database ready`. If setup reports a partial database, use `-Database forenx_local` to initialize a separate one while keeping the original data. |
| JDBC driver or main class cannot be found | Run from the repository root, compile first, and include both `lib/*` and `out` in the classpath. |
| Login fails after ForenX starts | For the bundled sample data, enter `project_admin` and the full password `Admin@12345`. For a registered account, confirm its status is `APPROVED`. |
| Duplicate administrator username | The dump already includes `project_admin`; skip `AdminSetup`. |
| Imported sample evidence cannot be found | The dump includes a file path from the original developer's machine. Register a new local file for a working evidence record. |

## Implementation notes

This project demonstrates Java, JDBC, database relationships, file handling, and access control. Passwords currently use unsalted SHA-256, and evidence files are stored without encryption. File hashing detects changes relative to the recorded hash; it does not encrypt evidence or make the database and audit trail immutable.

See the [CE4 assessment guide](docs/CE4_GUIDE.md), [architecture](docs/ARCHITECTURE.md), [test evidence](docs/test-evidence.txt), and [individual contribution worksheet](docs/CONTRIBUTIONS.md).

Further project documentation is available in the [project report](docs/Project_Report.md) and [setup notes](docs/README.md).
