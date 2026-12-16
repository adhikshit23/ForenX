package security;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordManager {

    // Generate SHA-256 hash for a password
    public static String hashPassword(String password) {

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            byte[] hash = md.digest(password.getBytes());

            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);

                if (hex.length() == 1) {
                    hexString.append('0');
                }

                hexString.append(hex);
            }

            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(
                "SHA-256 algorithm not available.", e
            );
        }
    }

    // Verify password against stored hash
    public static boolean verifyPassword(
            String password,
            String storedHash) {

        String hashedPassword = hashPassword(password);

        return hashedPassword.equals(storedHash);
    }
}