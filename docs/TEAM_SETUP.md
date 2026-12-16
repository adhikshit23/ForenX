# Local setup for teammates

Each teammate runs a separate MySQL database on their own laptop. No cloud account, shared database password, or network server is required. GitHub shares source code and the starting SQL dump; live records and evidence files do not synchronize.

## First run on Windows

Install Git, a Java JDK (the project has been tested with JDK 26), and MySQL Server 8.0 with its command-line client. Start the local MySQL service and keep the database password you chose during installation.

Open PowerShell:

```powershell
git clone https://github.com/adhikshit23/ForenX.git
cd ForenX
.\scripts\setup-local.ps1
.\scripts\run.ps1
```

The setup script prompts for **your own MySQL password**, creates `digital_evidence_db` if needed, and imports the sample schema/data only if the database is empty. If all five project tables already exist, it keeps them and their records. It refuses to import over an incomplete or unrelated database. It does not install MySQL or start/stop services.

For the freshly imported sample database, application login is:

- Username: `project_admin`
- Password: `Admin@12345`

These are demo application credentials, not the MySQL password. Skip `AdminSetup` when using the supplied sample dump because the administrator is already present.

## Every new PowerShell session

```powershell
cd "PATH\TO\ForenX"
.\scripts\setup-local.ps1
.\scripts\run.ps1
```

Setup is repeatable and preserves existing records. The password stays in the current process environment for Java to use; it is not written to a configuration file or committed to Git. Closing the terminal ends that session's settings.

If your MySQL installation differs:

```powershell
.\scripts\setup-local.ps1 -DbUser root -Port 3306 -Database forenx_local `
  -MySqlClient "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
```

If you have already set `DB_PASSWORD` securely in the current terminal, use `-UseEnvironmentPassword` to avoid a second prompt.

## Working as a team

1. Each person develops and tests against their own local data.
2. Share code changes through GitHub. Pull updates before starting new work.
3. Register new local evidence files: the old sample evidence row refers to a developer-specific absolute file path.
4. Use disposable sample files for integrity/tampering demonstrations.
5. For evaluation, prepare one laptop with the complete database and its matching `storage/` directory, then rehearse the full workflow there. Teammates can explain their modules on that setup.

A teammate's new case will not automatically appear on your laptop. If you intentionally transfer a database snapshot, the evidence files and stored paths must also be handled; copying a SQL dump alone does not copy file bytes. Do not re-import the original dump over ongoing work to share updates.

## Verify installation

```powershell
.\scripts\check.ps1
```

For the separate, disposable full MySQL test setup, see [TESTING.md](TESTING.md). It uses its own temporary server and does not validate the password of your normal local database.
