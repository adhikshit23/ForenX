package authentication;

import models.User;
import database.UserDAO;

public class RegistrationTest {

    public static void main(String[] args) {

        UserDAO userDAO = new UserDAO();

        User user = userDAO.getUserByUsername("auth_test_user");

        System.out.println("Before Approval: " + user.getStatus());

        RegistrationService.approveUser(user);

        User updatedUser = userDAO.getUserByUsername("auth_test_user");

        System.out.println("After Approval: " + updatedUser.getStatus());
    }
}