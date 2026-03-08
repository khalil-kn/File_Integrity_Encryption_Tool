package core;

import java.io.FileInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Responsible for computing cryptographic hashes of files.
 * Supports MD5, SHA-256, and SHA-512 algorithms.
 */
public class HashEngine {

    // --- Supported algorithms ---
    public static final String MD5    = "MD5";
    public static final String SHA256 = "SHA-256";
    public static final String SHA512 = "SHA-512";

    /**
     * Computes the hash of a file using the specified algorithm.
     * @param filePath  path to the file
     * @param algorithm hashing algorithm (use HashEngine constants)
     * @return hex string of the hash
     */
    public String compute(String filePath, String algorithm) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance(algorithm);

        try (FileInputStream fis = new FileInputStream(filePath)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }

        byte[] hashBytes = digest.digest();
        return bytesToHex(hashBytes);
    }

    /**
     * Computes all three hashes (MD5, SHA-256, SHA-512) for a file at once.
     * @param filePath path to the file
     * @return a Map with algorithm name as key and hash as value
     */
    public Map<String, String> computeAll(String filePath) throws IOException, NoSuchAlgorithmException {
        Map<String, String> results = new LinkedHashMap<>();
        results.put(MD5,    compute(filePath, MD5));
        results.put(SHA256, compute(filePath, SHA256));
        results.put(SHA512, compute(filePath, SHA512));
        return results;
    }

    /**
     * Converts a byte array into a readable hexadecimal string.
     * Private because it's an internal helper — no other class needs it.
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}