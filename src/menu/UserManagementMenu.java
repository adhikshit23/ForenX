
package menu;

import authentication.Login;
import authentication.RegistrationService;
import database.UserDAO;
import models.User;
import security.AccessControl;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class UserManagementMenu {

    private final UserDAO userDAO = new UserDAO();
    private final Scanner scanner;

    public UserManagementMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    private boolean isAdmin() {

        User currentUser = Login.getCurrentUser();

        if (currentUser == null ||
                !AccessControl.isAdmin(currentUser.getRole())) {

            System.out.println("Access Denied: Admin only.");
            return false;
        }

        return true;
    }

    public void displayMenu() {

        if (!isAdmin()) return;

        while (true) {

            System.out.println("\n================================");
            System.out.println("       USER MANAGEMENT");
            System.out.println("================================");
            System.out.println("1. View All Users");
            System.out.println("2. Approve User");
            System.out.println("3. Reject User");
            System.out.println("0. Back");
            System.out.println("================================");

            System.out.print("Enter choice: ");

            String choice = scanner.nextLine();

            switch (choice) {

                case "1":
                    viewUsers();
                    break;

                case "2":
                    updateUser(true);
                    break;

                case "3":
                    updateUser(false);
                    break;

                case "0":
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void viewUsers() {

        if (!isAdmin()) return;

        try {
            List<User> users = userDAO.getAllUsers();

            if (users.isEmpty()) {
                System.out.println("No users found.");
                return;
            }

            for (User user : users) {

                System.out.println("\n----------------------------");
                System.out.println("User ID: " + user.getUserId());
                System.out.println("Username: " + user.getUsername());
                System.out.println("Role: " + user.getRole());
                System.out.println("Status: " + user.getStatus());
            }

        } catch (SQLException e) {
            System.err.println("Database Error: " + e.getMessage());
        }
    }

    private void updateUser(boolean approve) {

        if (!isAdmin()) return;

        try {

            viewPendingUsers();

            System.out.print("Enter User ID: ");

            int userId = Integer.parseInt(scanner.nextLine());

            User selectedUser = null;

            for (User user : userDAO.getAllUsers()) {

                if (user.getUserId() == userId) {
                    selectedUser = user;
                    break;
                }
            }

            if (selectedUser == null) {
                System.out.println("User not found.");
                return;
            }

            if (!"PENDING".equalsIgnoreCase(selectedUser.getStatus())) {
                System.out.println("User is not pending approval.");
                return;
            }

            if (approve) {
                RegistrationService.approveUser(selectedUser);
            } else {
                RegistrationService.rejectUser(selectedUser);
            }

        } catch (NumberFormatException e) {

            System.out.println("Invalid User ID.");

        } catch (SQLException e) {

            System.err.println("Database Error: " + e.getMessage());

        } catch (Exception e) {

            System.out.println("Operation Failed: " + e.getMessage());
        }
    }

    private void viewPendingUsers() throws SQLException {

        System.out.println("\n===== PENDING USERS =====");

        for (User user : userDAO.getAllUsers()) {

            if ("PENDING".equalsIgnoreCase(user.getStatus())) {

                System.out.println(
                        "ID: " + user.getUserId()
                        + " | Username: " + user.getUsername()
                        + " | Role: " + user.getRole()
                );
            }
        }
    }
}
