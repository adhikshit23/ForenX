import menu.EvidenceMenu;

import services.CustodyService;
import services.EvidenceService;

import java.util.Scanner;

public class EvidenceMenuTest {

    public static void main(String[] args) throws Exception {
        testsupport.TestSession.login();
        try {

            EvidenceService evidenceService = new EvidenceService();

            CustodyService custodyService = new CustodyService();

            Scanner scanner = new Scanner(System.in);

            EvidenceMenu menu = new EvidenceMenu(evidenceService, custodyService, scanner);

            menu.displayMenu();
        } finally {
            authentication.LoginService.logout();
        }
    }
}
