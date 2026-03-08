package core;

import java.io.*;
import java.nio.file.*;
import java.text.DecimalFormat;

/**
 * Handles all file system operations for the application.
 * Provides utilities for file validation, copying, deleting, and metadata retrieval.
 */
public class FileManager {

    /**
     * Checks whether a file exists and is a regular file (not a directory).
     *
     * @param filePath path to the file
     * @return true if the file exists and is valid
     */
    public boolean fileExists(String filePath) {
        File file = new File(filePath);
        return file.exists() && file.isFile();
    }

    /**
     * Returns the size of a file in a human-readable format (B, KB, MB, GB).
     *
     * @param filePath path to the file
     * @return formatted size string
     */
    public String getFileSize(String filePath) {
        File file = new File(filePath);
        long bytes = file.length();

        DecimalFormat df = new DecimalFormat("#.##");

        if (bytes < 1024)
            return bytes + " B";
        else if (bytes < 1024 * 1024)
            return df.format(bytes / 1024.0) + " KB";
        else if (bytes < 1024 * 1024 * 1024)
            return df.format(bytes / (1024.0 * 1024)) + " MB";
        else
            return df.format(bytes / (1024.0 * 1024 * 1024)) + " GB";
    }

    /**
     * Returns just the file name from a full path.
     *
     * @param filePath full path to the file
     * @return file name with extension
     */
    public String getFileName(String filePath) {
        return new File(filePath).getName();
    }

    /**
     * Returns the parent directory of a file.
     *
     * @param filePath full path to the file
     * @return parent directory path as string
     */
    public String getParentDirectory(String filePath) {
        return new File(filePath).getParent();
    }

    /**
     * Copies a file from source to destination.
     *
     * @param sourcePath      path to the original file
     * @param destinationPath path where the copy will be saved
     * @throws IOException if the copy operation fails
     */
    public void copyFile(String sourcePath, String destinationPath) throws IOException {
        Files.copy(
                Path.of(sourcePath),
                Path.of(destinationPath),
                StandardCopyOption.REPLACE_EXISTING
        );
    }

    /**
     * Deletes a file from the filesystem.
     *
     * @param filePath path to the file to delete
     * @return true if deletion was successful
     */
    public boolean deleteFile(String filePath) {
        return new File(filePath).delete();
    }

    /**
     * Generates an output file path by appending a suffix before the extension.
     * Example: "report.pdf" + "_encrypted" → "report_encrypted.pdf"
     *
     * @param originalPath original file path
     * @param suffix       string to append before the extension
     * @return new file path with suffix inserted
     */
    public String generateOutputPath(String originalPath, String suffix) {
        int dotIndex = originalPath.lastIndexOf('.');

        if (dotIndex == -1)
            return originalPath + suffix;

        String nameWithoutExtension = originalPath.substring(0, dotIndex);
        String extension = originalPath.substring(dotIndex);
        return nameWithoutExtension + suffix + extension;
    }
}