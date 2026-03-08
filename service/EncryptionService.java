package service;

import core.EncryptionEngine;
import core.FileManager;
import model.EncryptionResult;

/**
 * Orchestrates file encryption and decryption operations.
 * Coordinates between EncryptionEngine and FileManager to provide high-level encryption workflows.
 */
public class EncryptionService {

    private final EncryptionEngine encryptionEngine;
    private final FileManager fileManager;

    /**
     * Constructs an EncryptionService with its required dependencies.
     */
    public EncryptionService() {
        this.encryptionEngine = new EncryptionEngine();
        this.fileManager = new FileManager();
    }

    /**
     * Encrypts a file and saves the result in the same directory.
     *
     * @param filePath path to the file to encrypt
     * @param password password used to derive the encryption key
     * @return EncryptionResult containing output path, status, and message
     */
    public EncryptionResult encryptFile(String filePath, String password) {
        if (!fileManager.fileExists(filePath)) {
            return new EncryptionResult(null, "AES-256-CBC", false, "File not found: " + filePath);
        }

        String outputPath = fileManager.generateOutputPath(filePath, "_encrypted");

        try {
            encryptionEngine.encrypt(filePath, outputPath, password);
            return new EncryptionResult(outputPath, "AES-256-CBC", true,
                    "File encrypted successfully → " + fileManager.getFileName(outputPath));
        } catch (Exception e) {
            return new EncryptionResult(null, "AES-256-CBC", false,
                    "Encryption failed: " + e.getMessage());
        }
    }

    /**
     * Decrypts a file and saves the result in the same directory.
     *
     * @param filePath path to the encrypted file
     * @param password password used to derive the decryption key
     * @return EncryptionResult containing output path, status, and message
     */
    public EncryptionResult decryptFile(String filePath, String password) {
        if (!fileManager.fileExists(filePath)) {
            return new EncryptionResult(null, "AES-256-CBC", false, "File not found: " + filePath);
        }

        String outputPath = fileManager.generateOutputPath(filePath, "_decrypted");

        try {
            encryptionEngine.decrypt(filePath, outputPath, password);
            return new EncryptionResult(outputPath, "AES-256-CBC", true,
                    "File decrypted successfully → " + fileManager.getFileName(outputPath));
        } catch (Exception e) {
            return new EncryptionResult(null, "AES-256-CBC", false,
                    "Decryption failed: " + e.getMessage());
        }
    }
}