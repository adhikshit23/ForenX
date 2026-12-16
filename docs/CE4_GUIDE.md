# CE4 evaluation guide

Based on Chitkara University circular CUIET/CSE/ACAD/2026/414 dated 8 December 2026, course 25CSE0202, evaluation window 14-18 December 2026. This guide prepares evidence for the rubric; it is not a guarantee of marks.

## Rubric mapping

| Component | Marks | Project evidence |
| --- | ---: | --- |
| Functional completeness and integration | 7 | Case -> evidence -> custody -> integrity verification -> report; users and audit logging |
| Reliability, testing, code quality | 4 | `tests/`, `scripts/check.ps1`, explicit validation, visible database errors, resource cleanup |
| GitHub, documentation, technical readiness | 4 | Authentic commit history, README, architecture, setup and test instructions, captured test output |
| Demonstration and explanation | 4 | The rehearsal below using local sample data and visible outputs |
| Technical understanding and design decisions | 4 | Explain models, services, DAOs, collections, streams, exceptions, JDBC, and file handling |
| Communication and individual understanding | 2 | Each member explains work they personally contributed and understands |
| Total | 25 | |

The circular does not mandate a graphical or web frontend. This submission remains a Java console application. Topics in the syllabus are not claims that every topic is implemented; see the architecture notes for actual coverage and limits.

## Before presenting

1. Read the relevant source and explain the workflow without relying on this guide verbatim.
2. Import the development database and configure `DB_PASSWORD` (optional `DB_URL`/`DB_USER`).
3. Run the isolated MySQL integration workflow in `TESTING.md`; record its actual outcome.
4. Run `./scripts/check.ps1` and review the output. Captured results cover Java regressions, missing-configuration paths, and a successful isolated MySQL workflow, including audit preservation and deletion rollback.
5. Start the application using `./scripts/run.ps1`. Keep the console and project documentation ready.

## Suggested 6-8 minute demonstration

1. Sign in using the local demo administrator. Explain that database credentials and application credentials are separate.
2. Register a uniquely named investigator account from dashboard option 3; approve it with option 4. Explain `PENDING` and `APPROVED`.
3. Create a case using a new positive ID, meaningful title, description, and type. Show search, sorting, and status changes.
4. Register a disposable local text file as evidence for that case. Show the generated ID and SHA-256 digest; explain the copied file and unchanged source.
5. Record a custody transfer with sender, recipient, and remarks. Retrieve the history.
6. Verify the unchanged evidence as admin. For a controlled tamper demo, edit only the demo record's stored copy, verify again, and show `INTEGRITY_COMPROMISED`.
7. Generate a report from case menu option 7 as admin or forensic expert. Open the text file and compare it to the displayed records.
8. Show dashboard option 6 for stream-based grouped statistics and option 5 for administrator audit logs.
9. Demonstrate one negative case, such as a missing file, and explain a role restriction. Logout and restart for a different user's session if needed.

For deletion, create an empty case and then delete it as administrator: its audit entries remain and record the original case ID/title. Attempting to delete a case with evidence is rejected; close that case instead.

## Questions to practise

- Why separate menus, services, models, and DAOs?
- Why use `PreparedStatement` instead of concatenating user input into SQL?
- How do `HashSet`, `LinkedHashSet`, and `TreeSet` differ?
- How do the grouped stream counts work, and why use a `TreeMap`?
- What is the difference between a checked domain exception and an unchecked persistence exception?
- How do generated keys map newly inserted evidence to custody records?
- What happens if copying succeeds but saving metadata fails?
- Why is a hash useful for detecting changed bytes, and why is it not encryption?
- Which tests use doubles, which touch real files, and which need MySQL?
- Which parts did each team member actually implement, test, or revise?

## Submission and contribution requirements

The circular permits teams of 3-4 members, requires a GitHub repository updated regularly through the semester, and requests submission through https://forms.gle/n6YipDZ6c246JEuA8. It also states that absence results in zero across the evaluation rubrics.

It states that directly AI-generated submissions without significant personal contribution receive zero. The changes in this revision were AI-assisted. Team members must make substantive contributions, review/test the code, and explain it honestly. Fill in `CONTRIBUTIONS.md` with actual work; do not invent history, backdate commits, or claim unperformed testing. This guide does not submit the form on anyone's behalf.

The saved original commit history was merged back into ForenX for traceability. Original author attribution is retained, including contributors from the imported project.
