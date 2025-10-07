/**
 * Credential Manager
 * Copyright (c) 2025 LegacyCorp Inc.
 *
 * Manages secure storage and retrieval of encrypted credentials
 * Replaces hardcoded credentials with encrypted configuration
 *
 * @author Security Team
 * @version 2.0
 */
package com.company.legacy.Security;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class CredentialManager {

    private static CredentialManager instance;
    private Properties credentials;
    private static final String CREDENTIALS_FILE = "config/credentials.encrypted";

    private CredentialManager() {
        credentials = new Properties();
        loadCredentials();
    }

    /**
     * Get singleton instance
     */
    public static synchronized CredentialManager getInstance() {
        if (instance == null) {
            instance = new CredentialManager();
        }
        return instance;
    }

    /**
     * Load encrypted credentials from file
     */
    private void loadCredentials() {
        try {
            FileInputStream fis = new FileInputStream(CREDENTIALS_FILE);
            credentials.load(fis);
            fis.close();
        } catch (IOException e) {
            System.err.println("WARNING: Could not load encrypted credentials file: " + e.getMessage());
            System.err.println("Credentials file should be at: " + CREDENTIALS_FILE);
        }
    }

    /**
     * Get decrypted credential value
     * @param key The credential key
     * @return Decrypted credential value
     */
    public String getCredential(String key) {
        String encryptedValue = credentials.getProperty(key);
        if (encryptedValue == null || encryptedValue.isEmpty()) {
            return null;
        }

        try {
            return CredentialEncryptor.decrypt(encryptedValue);
        } catch (Exception e) {
            System.err.println("ERROR: Failed to decrypt credential '" + key + "': " + e.getMessage());
            return null;
        }
    }

    /**
     * Store encrypted credential
     * @param key The credential key
     * @param value The plain text value to encrypt and store
     */
    public void setCredential(String key, String value) throws Exception {
        String encrypted = CredentialEncryptor.encrypt(value);
        credentials.setProperty(key, encrypted);
    }

    /**
     * Save credentials to file
     */
    public void saveCredentials() throws IOException {
        FileOutputStream fos = new FileOutputStream(CREDENTIALS_FILE);
        credentials.store(fos, "Encrypted Credentials - DO NOT EDIT MANUALLY");
        fos.close();
    }

    /**
     * Validate user credentials
     * @param username Username to validate
     * @param password Password to validate
     * @return true if credentials are valid
     */
    public boolean validateCredentials(String username, String password) {
        if (username == null || password == null) {
            return false;
        }

        // Make username case-insensitive for credential lookup
        String normalizedUsername = username.toLowerCase().trim();
        String storedPassword = getCredential("user." + normalizedUsername + ".password");
        return password.equals(storedPassword);
    }

    /**
     * Check if a username exists (case-insensitive)
     */
    public boolean userExists(String username) {
        if (username == null) {
            return false;
        }

        String normalizedUsername = username.toLowerCase().trim();
        String[] validUsernames = getValidUsernames();

        for (String validUser : validUsernames) {
            if (validUser.toLowerCase().trim().equals(normalizedUsername)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get all valid usernames
     */
    public String[] getValidUsernames() {
        String usernamesStr = getCredential("system.usernames");
        if (usernamesStr == null || usernamesStr.isEmpty()) {
            return new String[0];
        }
        return usernamesStr.split(",");
    }
}
