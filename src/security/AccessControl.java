package security;

import java.util.Locale;

public class AccessControl {

    public static void require(String action) {
        models.User user = authentication.Login.getCurrentUser();
        if (user == null || !"APPROVED".equalsIgnoreCase(user.getStatus())) {
            throw new SecurityException("Please sign in with an approved account.");
        }
        checkPermission(user.getRole(), action);
    }

    public static boolean hasPermission(String role, String action) {

        if (role == null || action == null) {
            return false;
        }

        role = role.trim().toUpperCase(Locale.ROOT);
        action = action.trim().toUpperCase(Locale.ROOT);

        switch (role) {
            case "ADMIN":
                return true;

            case "INVESTIGATOR":
                return action.equals("VIEW_CASE")
                        || action.equals("CREATE_CASE")
                        || action.equals("UPDATE_CASE")
                        || action.equals("ADD_EVIDENCE")
                        || action.equals("VIEW_EVIDENCE")
                        || action.equals("VIEW_CUSTODY")
                        || action.equals("TRANSFER_EVIDENCE");

            case "FORENSIC_EXPERT":
                return action.equals("VIEW_CASE")
                        || action.equals("VIEW_EVIDENCE")
                        || action.equals("VERIFY_EVIDENCE")
                        || action.equals("UPDATE_EXAMINATION")
                        || action.equals("ADD_EXAMINATION_NOTES")
                        || action.equals("VIEW_CUSTODY")
                        || action.equals("GENERATE_REPORT");

            default:
                return false;
        }
    }

    public static boolean isAdmin(String role) {
        return role != null && role.equalsIgnoreCase("ADMIN");
    }

    public static boolean isInvestigator(String role) {
        return role != null && role.equalsIgnoreCase("INVESTIGATOR");
    }

    public static boolean isForensicExpert(String role) {
        return role != null && role.equalsIgnoreCase("FORENSIC_EXPERT");
    }

    public static void checkPermission(String role, String action) {

        if (!hasPermission(role, action)) {
            throw new SecurityException(
                    "Access denied. Role '"
                            + role
                            + "' does not have permission to perform: "
                            + action);
        }
    }
}
