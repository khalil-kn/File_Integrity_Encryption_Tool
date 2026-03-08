package service;

import core.HashEngine;
import core.FileManager;
import model.FileRecord;

import java.util.Map;

/**
 * Orchestrates file integrity operations.
 * Coordinates between HashEngine and FileManager to provide high-level integrity checks.
 */
public class IntegrityService {

    private final HashEngine hashEngine;
    private final FileManager fileManager;

    /**
     * Constructs an IntegrityService with its required dependencies.
     */
    public IntegrityService() {
        this.hashEngine = new HashEngine();
        this.fileManager = new FileManager();
    }

    /**
     * Generates a FileRecord for a given file using the specified algorithm.
     *
     * @param filePath  path to the file
     * @param algorithm hashing algorithm (use HashEngine constants)
     * @return FileRecord containing path, hash, algorithm, and timestamp
     * @throws Exception if the file does not exist or hashing fails
     */
    public FileRecord generateRecord(String filePath, String algorithm) throws Exception {
        if (!fileManager.fileExists(filePath)) {
            throw new IllegalArgumentException("File not found: " + filePath);
        }
        String hash = hashEngine.compute(filePath, algorithm);
        return new FileRecord(filePath, hash, algorithm);
    }

    /**
     * Computes all three hashes for a file and returns them as a map.
     *
     * @param filePath path to the file
     * @return map of algorithm name to hash value
     * @throws Exception if the file does not exist or hashing fails
     */
    public Map<String, String> generateAllHashes(String filePath) throws Exception {
        if (!fileManager.fileExists(filePath)) {
            throw new IllegalArgumentException("File not found: " + filePath);
        }
        return hashEngine.computeAll(filePath);
    }

    /**
     * Verifies a file's current hash against a previously saved FileRecord.
     * Returns true if the file is unchanged, false if it has been tampered with.
     *
     * @param filePath   path to the file to verify
     * @param savedRecord the baseline FileRecord to compare against
     * @return true if hashes match, false if file has been modified
     * @throws Exception if the file does not exist or hashing fails
     */
    public boolean verifyFile(String filePath, FileRecord savedRecord) throws Exception {
        if (!fileManager.fileExists(filePath)) {
            throw new IllegalArgumentException("File not found: " + filePath);
        }
        String currentHash = hashEngine.compute(filePath, savedRecord.getAlgorithm());
        return currentHash.equals(savedRecord.getHash());
    }

    /**
     * Returns a formatted summary of a file's metadata and all its hashes.
     *
     * @param filePath path to the file
     * @return formatted string with file name, size, and all hashes
     * @throws Exception if the file does not exist or hashing fails
     */
    public String getFileSummary(String filePath) throws Exception {
        if (!fileManager.fileExists(filePath)) {
            throw new IllegalArgumentException("File not found: " + filePath);
        }

        Map<String, String> hashes = hashEngine.computeAll(filePath);
        StringBuilder sb = new StringBuilder();

        sb.append("File     : ").append(fileManager.getFileName(filePath)).append("\n");
        sb.append("Size     : ").append(fileManager.getFileSize(filePath)).append("\n");
        sb.append("Location : ").append(fileManager.getParentDirectory(filePath)).append("\n");
        sb.append("─".repeat(60)).append("\n");

        for (Map.Entry<String, String> entry : hashes.entrySet()) {
            sb.append(entry.getKey()).append(" : ").append(entry.getValue()).append("\n");
        }

        return sb.toString();
    }
}