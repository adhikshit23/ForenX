import evidence.CustodyChainRecord;

import models.CustodyRecord;

import services.CustodyService;

public class CustodyModuleTest {

    public static void main(String[] args) throws Exception {
        testsupport.TestSession.login();
        try {

            CustodyService custodyService = new CustodyService();

            // Record first custody event
            CustodyRecord record1 =
                    custodyService.recordCustodyEvent(
                            1,
                            "EVIDENCE_RECEIVED",
                            "System",
                            "Investigator1",
                            "Evidence initially registered.");

            // Record second custody event
            CustodyRecord record2 =
                    custodyService.recordCustodyEvent(
                            1,
                            "EVIDENCE_TRANSFERRED",
                            "Investigator1",
                            "ForensicOfficer1",
                            "Evidence transferred for examination.");

            // Retrieve complete custody history
            CustodyChainRecord history = custodyService.getCustodyHistory(1);

            System.out.println("Custody Records Created Successfully!");

            System.out.println("Evidence ID: " + history.getEvidenceId());

            System.out.println("Total Events: " + history.getTotalRecords());

            for (CustodyRecord record : history.getCustodyRecords()) {

                System.out.println("-------------------------");
                System.out.println("Action: " + record.getAction());
                System.out.println("From: " + record.getFromUser());
                System.out.println("To: " + record.getToUser());
                System.out.println("Remarks: " + record.getRemarks());
                System.out.println("Time: " + record.getActionTime());
            }
        } finally {
            authentication.LoginService.logout();
        }
    }
}
