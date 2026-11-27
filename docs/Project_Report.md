# DIGITAL EVIDENCE MANAGEMENT SYSTEM

## 1. Introduction

The Digital Evidence Management System is a Java-based application developed to manage digital evidence during criminal investigations.

Digital evidence such as documents, images, videos, and other electronic files must be properly recorded and tracked. This project provides a centralized system to manage investigation cases, register digital evidence, maintain custody records, and verify evidence integrity.

The system uses Java for application development and MySQL for database management.

## 2. Problem Statement

Managing digital evidence manually can create several problems:

- Difficulty in maintaining evidence records.
- Risk of unauthorized access.
- Lack of proper tracking during evidence transfers.
- Difficulty in verifying whether evidence has been modified.
- Lack of centralized activity records.

The proposed system addresses these problems through digital record management, access control, integrity verification, and audit logging.

## 3. Project Objectives

The main objectives are:

1. To develop a Java-based digital evidence management application.
2. To maintain investigation case records.
3. To register and store digital evidence files.
4. To calculate SHA-256 hashes for evidence integrity verification.
5. To maintain chain of custody records.
6. To implement role-based access control.
7. To maintain audit logs of important activities.
8. To store application data in a MySQL database.

## 4. Technology Stack

| Technology | Purpose |
|---|---|
| Java | Application development |
| MySQL | Database management |
| JDBC | Java-MySQL connectivity |
| SHA-256 | Evidence integrity verification |
| Visual Studio Code | Development environment |
| Git and GitHub | Version control |

## 5. System Architecture

The application follows a layered structure.

### 5.1 Presentation Layer
Contains the main application and menu classes. Users interact with the system through a terminal-based interface.

### 5.2 Service Layer
Contains business logic for authentication, case management, evidence management, custody tracking, and audit logging.

### 5.3 Data Access Layer
Contains DAO (Data Access Object) classes that communicate with the MySQL database.

### 5.4 Database Layer
Stores user details, investigation cases, evidence records, custody history, and audit logs.

### 5.5 File Storage
Digital evidence files are stored in the project's storage directory.

## 6. Main System Modules

### 6.1 Authentication Module

- Allows users to log in.
- Supports user registration.
- Uses password hashing.
- Requires admin approval for new accounts.

### 6.2 User Management Module

- Displays registered users.
- Allows administrators to approve pending accounts.
- Allows administrators to reject pending accounts.
- Restricts user management operations to administrators.

### 6.3 Case Management Module

- Create new investigation cases.
- View all investigation cases.
- Search cases by ID.
- Update case information.
- Change case status.
- Delete cases with administrator authorization.

### 6.4 Evidence Management Module

- Register digital evidence.
- Store evidence files.
- Maintain evidence metadata.
- Search and retrieve evidence records.
- Verify evidence integrity.

### 6.5 Chain of Custody Module

This module maintains the history of evidence transfers.

It records:
- Evidence ID.
- Transfer action.
- From user.
- To user.
- Transfer timestamp.
- Remarks.

### 6.6 Audit Logging Module

The audit module records important system activities, including:

- User login and logout.
- Case creation and modification.
- Evidence registration.
- Evidence integrity verification.
- Evidence custody transfers.

## 7. Database Design

The project uses a MySQL database named `digital_evidence_db`.

It contains the following tables:

### 7.1 users
Stores user account information, roles, password hashes, and account status.

### 7.2 investigation_cases
Stores investigation case details, descriptions, case types, statuses, and investigator information.

### 7.3 evidence
Stores evidence metadata, file paths, file sizes, SHA-256 hashes, and submission details.

### 7.4 custody_records
Stores evidence transfer history, including sender, receiver, action, timestamp, and remarks.

### 7.5 audit_logs
Stores important user activities, activity types, timestamps, related case or evidence IDs, and outcomes.

## 8. Security Implementation

The system implements the following security-related features:

1. Password hashing using SHA-256.
2. Role-based access control.
3. Administrator approval of new accounts.
4. Evidence integrity verification using SHA-256.
5. Audit logging of important operations.
6. Access restrictions for unauthorized roles.

**Note:** SHA-256 password hashing is used for this academic implementation. A production system should use a dedicated password-hashing algorithm such as BCrypt or Argon2.

## 9. Evidence Integrity Verification

The system calculates a SHA-256 hash when evidence is registered.

During verification, the system calculates the hash again and compares it with the originally stored hash.

- If both hashes match, the evidence integrity is verified.
- If the hashes do not match, the system identifies a possible integrity compromise.

This helps detect changes to stored evidence files.

## 10. Testing and Results

The following application tests were performed:

| Test Case | Expected Result | Status |
|---|---|---|
| Admin Login | Successful login | PASS |
| User Registration | User account created | PASS |
| User Approval | Account approved by admin | PASS |
| Role-Based Access | Unauthorized actions restricted | PASS |
| Case Management | Case operations executed | PASS |
| Evidence Registration | Evidence record saved | PASS |
| Custody Transfer | Custody record saved | PASS |
| Integrity Verification | Evidence hash verified | PASS |
| Audit Logging | Activity recorded in database | PASS |
| Application Compilation | No compilation errors | PASS |
| Application Execution | Application launched successfully | PASS |
| Logout | Session ended successfully | PASS |

## 11. Limitations

- The application currently uses a terminal-based interface.
- Password hashing uses basic SHA-256 and can be strengthened.
- Advanced report generation can be added.
- Additional security mechanisms are required before real-world deployment.
- The application is an academic prototype and is not a certified forensic evidence platform.

## 12. Future Scope

The system can be improved through:

1. Development of a graphical user interface.
2. Stronger password security using BCrypt or Argon2.
3. Encryption of stored evidence files.
4. Advanced investigation reports.
5. Improved user notifications.
6. More detailed access permissions.
7. Additional forensic verification mechanisms.

## 13. Conclusion

The Digital Evidence Management System demonstrates how Java and MySQL can be used to manage digital evidence and investigation cases.

The application provides authentication, role-based access control, case management, evidence registration, SHA-256 integrity verification, chain of custody tracking, and audit logging.

The project helped demonstrate practical concepts of Java programming, object-oriented programming, JDBC, MySQL, file handling, and basic security implementation.