package model;

/**
 * Holds the result of an encryption or decryption operation.
 * Acts as a response object passed back to the service and UI layers.
 */
public class EncryptionResult {

    // --- Fields ---
    private String outputPath;
    private String algorithm;
    private boolean success;
    private String message;

    // --- Constructor ---
    public EncryptionResult(String outputPath, String algorithm, boolean success, String message) {
        this.outputPath = outputPath;
        this.algorithm = algorithm;
        this.success = success;
        this.message = message;
    }

    // --- Getters ---
    public String getOutputPath()  { return outputPath; }
    public String getAlgorithm()   { return algorithm; }
    public boolean isSuccess()     { return success; }
    public String getMessage()     { return message; }

    // --- Utility ---
    @Override
    public String toString() {
        String status = success ? "SUCCESS" : "FAILED";
        return "[" + status + "] " + algorithm + " → " + outputPath + " | " + message;
    }
}