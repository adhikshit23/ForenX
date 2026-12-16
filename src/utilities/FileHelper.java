package utilities;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

public class FileHelper {
    private final Path storageDirectory;

    public FileHelper() {
        this(Paths.get("storage"));
    }

    public FileHelper(Path storageDirectory) {
        this.storageDirectory = storageDirectory.toAbsolutePath().normalize();
    }

    // Check whether a file exists
    public boolean fileExists(String filePath) {

        if (filePath == null || filePath.isBlank()) return false;
        try {
            return Files.isRegularFile(Paths.get(filePath));
        } catch (InvalidPathException e) {
            return false;
        }
    }

    // Store an evidence file
    public String storeFile(String sourcePath) throws IOException {

        if (!fileExists(sourcePath)) throw new IOException("Source evidence file does not exist.");
        Path source = Paths.get(sourcePath).toAbsolutePath().normalize();

        if (!Files.isRegularFile(source)) {
            throw new IOException("Source evidence file does not exist.");
        }

        // Create storage directory

        Files.createDirectories(storageDirectory);

        // Generate a unique filename
        String originalName = source.getFileName().toString();

        String uniqueName = UUID.randomUUID() + "_" + originalName;

        Path destination = storageDirectory.resolve(uniqueName);

        // Copy the file without modifying the original
        Files.copy(source, destination);

        return destination.toAbsolutePath().toString();
    }

    // Get file size in bytes
    public long getFileSize(String filePath) throws IOException {

        Path path = Paths.get(filePath);

        if (!Files.isRegularFile(path)) {
            throw new IOException("File not found.");
        }

        return Files.size(path);
    }

    // Get original filename
    public String getFileName(String filePath) {

        return Paths.get(filePath).getFileName().toString();
    }

    // Get absolute file path
    public String getAbsolutePath(String filePath) {

        return Paths.get(filePath).toAbsolutePath().normalize().toString();
    }
}
