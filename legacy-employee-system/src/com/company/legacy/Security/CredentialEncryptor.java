/**
 * Credential Encryption Utility
 * Copyright (c) 2025 LegacyCorp Inc.
 *
 * Provides AES-256 encryption for sensitive credentials
 * Fixes critical security audit violation
 *
 * @author Security Team
 * @version 2.0
 */
package com.company.legacy.Security;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

public class CredentialEncryptor {

    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String KEY_ALGORITHM = "AES";
    private static final int KEY_LENGTH = 256;
    private static final int ITERATION_COUNT = 65536;

    // Master key derived from environment variable or system property
    // In production, this should come from a secure key management system
    private static final String MASTER_KEY_PROPERTY = "LEGACY_MASTER_KEY";
    private static final String DEFAULT_SALT = "LegacyCorpSecuritySalt2025";

    /**
     * Encrypts a credential using AES-256
     * @param plainText The credential to encrypt
     * @return Base64-encoded encrypted string with IV prefix
     */
    public static String encrypt(String plainText) throws Exception {
        if (plainText == null || plainText.isEmpty()) {
            throw new IllegalArgumentException("Cannot encrypt null or empty string");
        }

        SecretKey secretKey = deriveKey();
        Cipher cipher = Cipher.getInstance(ALGORITHM);

        // Generate random IV for each encryption
        byte[] iv = new byte[16];
        SecureRandom random = new SecureRandom();
        random.nextBytes(iv);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
        byte[] encrypted = cipher.doFinal(plainText.getBytes("UTF-8"));

        // Combine IV and encrypted data
        byte[] combined = new byte[iv.length + encrypted.length];
        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);

        return Base64.getEncoder().encodeToString(combined);
    }

    /**
     * Decrypts an AES-256 encrypted credential
     * @param encryptedText Base64-encoded encrypted string with IV prefix
     * @return Decrypted plain text
     */
    public static String decrypt(String encryptedText) throws Exception {
        if (encryptedText == null || encryptedText.isEmpty()) {
            throw new IllegalArgumentException("Cannot decrypt null or empty string");
        }

        SecretKey secretKey = deriveKey();
        Cipher cipher = Cipher.getInstance(ALGORITHM);

        // Decode Base64
        byte[] combined = Base64.getDecoder().decode(encryptedText);

        // Extract IV and encrypted data
        byte[] iv = new byte[16];
        byte[] encrypted = new byte[combined.length - 16];
        System.arraycopy(combined, 0, iv, 0, 16);
        System.arraycopy(combined, 16, encrypted, 0, encrypted.length);

        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);

        byte[] decrypted = cipher.doFinal(encrypted);
        return new String(decrypted, "UTF-8");
    }

    /**
     * Derives AES key from master password using PBKDF2
     */
    private static SecretKey deriveKey() throws Exception {
        // Try to get master key from environment or system property
        String masterPassword = System.getenv(MASTER_KEY_PROPERTY);
        if (masterPassword == null || masterPassword.isEmpty()) {
            masterPassword = System.getProperty(MASTER_KEY_PROPERTY);
        }

        // Fallback to default for development (should never be used in production)
        if (masterPassword == null || masterPassword.isEmpty()) {
            masterPassword = "LegacySystemMasterKey2025";
            System.err.println("WARNING: Using default master key. Set " + MASTER_KEY_PROPERTY +
                             " environment variable for production!");
        }

        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(
            masterPassword.toCharArray(),
            DEFAULT_SALT.getBytes("UTF-8"),
            ITERATION_COUNT,
            KEY_LENGTH
        );

        SecretKey tmp = factory.generateSecret(spec);
        return new SecretKeySpec(tmp.getEncoded(), KEY_ALGORITHM);
    }

    /**
     * Validates if a string appears to be encrypted
     */
    public static boolean isEncrypted(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }

        // Encrypted values are Base64 encoded and have minimum length
        try {
            byte[] decoded = Base64.getDecoder().decode(value);
            return decoded.length > 16; // Must have at least IV + some data
        } catch (Exception e) {
            return false;
        }
    }
}
