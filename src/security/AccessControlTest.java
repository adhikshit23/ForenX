package security;

public class AccessControlTest {

    public static void main(String[] args) {

        System.out.println("--- ACCESS CONTROL TEST ---");

        System.out.println("Admin - Delete Case: "
                + AccessControl.hasPermission("ADMIN", "DELETE_CASE"));

        System.out.println("Investigator - Create Case: "
                + AccessControl.hasPermission("INVESTIGATOR", "CREATE_CASE"));

        System.out.println("Investigator - Delete Case: "
                + AccessControl.hasPermission("INVESTIGATOR", "DELETE_CASE"));

        System.out.println("Forensic Expert - Verify Evidence: "
                + AccessControl.hasPermission("FORENSIC_EXPERT", "VERIFY_EVIDENCE"));

        System.out.println("Forensic Expert - Create Case: "
                + AccessControl.hasPermission("FORENSIC_EXPERT", "CREATE_CASE"));

        System.out.println("Unknown Role - View Case: "
                + AccessControl.hasPermission("UNKNOWN", "VIEW_CASE"));
    }
}