package evidence;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EvidenceHashService {

    // Generate SHA-256 hash of a file
    public String generateHash(String filePath)
            throws IOException, NoSuchAlgorithmException {

        Path path = Paths.get(filePath);

        if (!Files.isRegularFile(path)) {
            throw new IOException("Evidence file not found.");
        }

        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        try (InputStream inputStream = Files.newInputStream(path)) {

            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }

        byte[] hashBytes = digest.digest();

        StringBuilder hash = new StringBuilder();

        for (byte b : hashBytes) {
            hash.append(String.format("%02x", b & 0xff));
        }

        return hash.toString();
    }

    // Verify whether the file matches the previously stored hash
    public boolean verifyHash(String filePath, String originalHash)
            throws IOException, NoSuchAlgorithmException {

        if (originalHash == null || originalHash.isBlank()) {
            throw new IllegalArgumentException("Original hash is required.");
        }

        String currentHash = generateHash(filePath);

        return MessageDigest.isEqual(
                currentHash.getBytes(java.nio.charset.StandardCharsets.US_ASCII),
                originalHash.toLowerCase().getBytes(
                        java.nio.charset.StandardCharsets.US_ASCII)
        );
    }
}