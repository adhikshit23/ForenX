package services;

public class CustodyServiceTest {

    public static void main(String[] args) throws Exception {
        testsupport.TestSession.login();
        try {

            CustodyService service = new CustodyService();

            int evidenceId = 1;

            System.out.println("Custody History Exists: " + service.hasCustodyHistory(evidenceId));

            System.out.println("Total Custody Events: " + service.getCustodyEventCount(evidenceId));
        } finally {
            authentication.LoginService.logout();
        }
    }
}
