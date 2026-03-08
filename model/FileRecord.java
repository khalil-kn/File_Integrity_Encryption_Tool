package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a snapshot of a file's integrity state.
 * Stores the file path, its computed hash, the algorithm used, and the timestamp.
 */
public class FileRecord {

    // --- Fields ---
    private String filePath;
    private String hash;
    private String algorithm;
    private String timestamp;

    // --- Constructor ---
    public FileRecord(String filePath, String hash, String algorithm) {
        this.filePath = filePath;
        this.hash = hash;
        this.algorithm = algorithm;
        this.timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    // --- Getters ---
    public String getFilePath() { return filePath; }
    public String getHash()     { return hash; }
    public String getAlgorithm(){ return algorithm; }
    public String getTimestamp(){ return timestamp; }

    // --- Utility ---
    @Override
    public String toString() {
        return "[" + algorithm + "] " + filePath + " | " + hash + " | " + timestamp;
    }
}