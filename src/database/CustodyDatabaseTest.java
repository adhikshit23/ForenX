package database;

import models.CustodyRecord;
import java.time.LocalDateTime;
import java.util.List;

public class CustodyDatabaseTest {

    public static void main(String[] args) {

        CustodyDAO dao = new CustodyDAO();

        try {

            // 1. Create a custody record
            CustodyRecord record = new CustodyRecord(
                    0,
                    1,
                    "Evidence Transfer",
                    "Test Investigator",
                    "Forensic Expert",
                    "Testing custody database integration",
                    LocalDateTime.now()
            );

            // 2. Insert record into database
            boolean inserted = dao.insertCustodyRecord(record);

            System.out.println("Custody Record Inserted: " + inserted);

            if (inserted) {
                System.out.println("Generated Record ID: " + record.getRecordId());
            }

            // 3. Retrieve custody history
            System.out.println("\n--- CUSTODY HISTORY ---");

            List<CustodyRecord> records = dao.getCustodyHistory(1);

            for (CustodyRecord r : records) {
                System.out.println("Record ID: " + r.getRecordId());
                System.out.println("Action: " + r.getAction());
                System.out.println("From: " + r.getFromUser());
                System.out.println("To: " + r.getToUser());
                System.out.println("Remarks: " + r.getRemarks());
                System.out.println("-----------------------");
            }

            // 4. Count custody events
            System.out.println(
                    "\nTotal Custody Events: " + dao.getCustodyEventCount(1)
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
