package core;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.security.SecureRandom;
import java.security.spec.KeySpec;

/**
 * Handles AES-256-CBC encryption and decryption of files.
 * Uses PBKDF2 key derivation to convert passwords into cryptographic keys.
 */
public class EncryptionEngine {

    private static final int KEY_SIZE   = 256;
    private static final int ITERATIONS = 65536;
    private static final int SALT_SIZE  = 16;
    private static final int IV_SIZE    = 16;

    /**
     * Encrypts a file using AES-256-CBC with a user-provided password.
     * Salt and IV are randomly generated and prepended to the output file.
     *
     * @param inputPath  path to the file to encrypt
     * @param outputPath path where the encrypted file will be saved
     * @param password   password used to derive the encryption key
     * @throws Exception if file I/O or cryptographic operation fails
     */
    public void encrypt(String inputPath, String outputPath, String password) throws Exception {
        byte[] salt = generateRandomBytes(SALT_SIZE);
        byte[] iv   = generateRandomBytes(IV_SIZE);
        SecretKey key = deriveKey(password, salt);

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));

        try (FileInputStream fis  = new FileInputStream(inputPath);
             FileOutputStream fos = new FileOutputStream(outputPath)) {

            fos.write(salt);
            fos.write(iv);

            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                byte[] encryptedChunk = cipher.update(buffer, 0, bytesRead);
                if (encryptedChunk != null) fos.write(encryptedChunk);
            }

            byte[] finalChunk = cipher.doFinal();
            if (finalChunk != null) fos.write(finalChunk);
        }
    }

    /**
     * Decrypts a file that was encrypted by this engine.
     * Reads salt and IV from the beginning of the encrypted file.
     *
     * @param inputPath  path to the encrypted file
     * @param outputPath path where the decrypted file will be saved
     * @param password   password used to derive the decryption key
     * @throws Exception if file I/O, wrong password, or cryptographic operation fails
     */
    public void decrypt(String inputPath, String outputPath, String password) throws Exception {
        try (FileInputStream fis  = new FileInputStream(inputPath);
             FileOutputStream fos = new FileOutputStream(outputPath)) {

            byte[] salt = fis.readNBytes(SALT_SIZE);
            byte[] iv   = fis.readNBytes(IV_SIZE);
            SecretKey key = deriveKey(password, salt);

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));

            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                byte[] decryptedChunk = cipher.update(buffer, 0, bytesRead);
                if (decryptedChunk != null) fos.write(decryptedChunk);
            }

            byte[] finalChunk = cipher.doFinal();
            if (finalChunk != null) fos.write(finalChunk);
        }
    }

    /**
     * Derives a 256-bit AES key from a password and salt using PBKDF2WithHmacSHA256.
     *
     * @param password plain text password provided by the user
     * @param salt     random salt used to prevent precomputed attacks
     * @return a SecretKey ready for use with AES cipher
     * @throws Exception if the key derivation algorithm is unavailable
     */
    private SecretKey deriveKey(String password, byte[] salt) throws Exception {
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_SIZE);
        byte[] keyBytes = factory.generateSecret(spec).getEncoded();
        return new SecretKeySpec(keyBytes, "AES");
    }

    /**
     * Generates cryptographically secure random bytes using SecureRandom.
     *
     * @param size number of random bytes to generate
     * @return byte array filled with random data
     */
    private byte[] generateRandomBytes(int size) {
        byte[] bytes = new byte[size];
        new SecureRandom().nextBytes(bytes);
        return bytes;
    }
}