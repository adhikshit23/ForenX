# Digital Evidence Management System

For current setup, permissions, and test commands, see the [root README](../README.md), [testing guide](TESTING.md), and [CE4 guide](CE4_GUIDE.md).

## 1. Project Overview

The Digital Evidence Management System is a Java-based application designed to manage digital evidence during criminal investigations.

It provides a structured way to register investigation cases, store digital evidence, maintain chain of custody records, verify evidence integrity using SHA-256 hashing, and maintain audit logs of important system activities.

## 2. Objectives

- To maintain digital evidence records securely.
- To manage investigation cases.
- To track evidence transfers between authorized users.
- To verify evidence integrity using SHA-256 hashing.
- To provide role-based access control.
- To maintain audit logs for accountability.

## 3. Technologies Used

- Programming Language: Java
- Database: MySQL
- Database Connectivity: JDBC
- IDE: Visual Studio Code
- Hashing Algorithm: SHA-256
- Version Control: Git and GitHub

## 4. Main Features

### User Authentication
- User login and registration.
- Password hashing.
- Admin approval of new user accounts.

### Role-Based Access Control
The system supports three user roles:

- ADMIN
- INVESTIGATOR
- FORENSIC_EXPERT

Each role has different permissions.

### Case Management
- Create investigation cases.
- View all cases.
- Search cases.
- Update case details.
- Change case status.
- Delete cases (Admin only).

### Evidence Management
- Register digital evidence.
- Store evidence files.
- Retrieve evidence records.
- Search evidence.
- Verify evidence integrity.

### Chain of Custody
- Record evidence transfers.
- Maintain transfer history.
- Store sender and receiver details.
- Record timestamps and remarks.

### Audit Logging
The system records important activities, including:
- Login and logout.
- Case creation and updates.
- Evidence registration.
- Evidence integrity verification.
- Custody transfers.

## 5. Database Structure

The application uses a MySQL database named:

`digital_evidence_db`

It contains five main tables:

1. users
2. investigation_cases
3. evidence
4. custody_records
5. audit_logs

The database export is available in the `database` folder.

## 6. Project Execution

### Prerequisites
- Java JDK installed.
- MySQL Server installed.
- MySQL Connector/J available in the `lib` folder.
- Visual Studio Code or another Java IDE.

### Database Setup
1. Open MySQL Workbench.
2. Import and execute `digital_evidence_db.sql`.
3. Ensure that the database connection details are configured correctly.

### Configure Database Password

In PowerShell, set the MySQL password:

`$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"`

### Compile the Project

Run this command from the project root directory:

`javac -cp "lib/*" -d out (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName })`

### Run the Application

`java -cp "lib/*;out" Main`

## 7. Security Features

- Password hashing using SHA-256.
- Role-based authorization.
- Admin approval for new accounts.
- Evidence integrity verification.
- Chain of custody tracking.
- Audit logging.

## 8. Future Enhancements

- Graphical User Interface.
- Stronger password hashing using BCrypt or Argon2.
- Advanced report generation.
- Encrypted evidence storage.
- Improved user management and notifications.

## 9. Conclusion

The Digital Evidence Management System provides a structured approach to managing digital evidence and investigation cases. It focuses on evidence integrity, accountability, access control, and chain of custody management.

The project demonstrates the practical application of Java programming, JDBC, MySQL database management, file handling, object-oriented programming, and basic security concepts.