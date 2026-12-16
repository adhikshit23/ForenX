import menu.EvidenceMenu;
import services.EvidenceService;
import services.CustodyService;

import java.util.Scanner;

public class EvidenceMenuTest {

    public static void main(String[] args) {

        EvidenceService evidenceService = new EvidenceService();

        CustodyService custodyService = new CustodyService();

        Scanner scanner = new Scanner(System.in);

        EvidenceMenu menu = new EvidenceMenu(
                evidenceService,
                custodyService,
                scanner
        );

        menu.displayMenu();
    }
}