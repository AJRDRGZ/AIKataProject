/**
 * Credential Setup Utility
 * Copyright (c) 2025 LegacyCorp Inc.
 *
 * One-time utility to migrate plain text credentials to encrypted storage
 * Run this once to create the encrypted credentials file
 *
 * @author Security Team
 * @version 2.0
 */
package com.company.legacy.Security;

import java.io.File;

public class CredentialSetup {

    public static void main(String[] args) {
        System.out.println("=== Legacy Employee System - Credential Encryption Setup ===");
        System.out.println();

        try {
            // Create config directory if it doesn't exist
            File configDir = new File("config");
            if (!configDir.exists()) {
                configDir.mkdirs();
                System.out.println("Created config directory");
            }

            CredentialManager manager = CredentialManager.getInstance();

            // Migrate the old hardcoded credentials to encrypted storage
            System.out.println("Encrypting user credentials...");

            // Admin user
            manager.setCredential("user.admin.password", "password123");
            System.out.println("  - Encrypted admin credentials");

            // Manager user
            manager.setCredential("user.manager.password", "manager456");
            System.out.println("  - Encrypted manager credentials");

            // HR user
            manager.setCredential("user.hr.password", "hr789");
            System.out.println("  - Encrypted hr credentials");

            // Store list of valid usernames
            manager.setCredential("system.usernames", "admin,manager,hr");
            System.out.println("  - Encrypted username list");

            // Email credentials (from database.properties)
            manager.setCredential("email.username", "system@company.com");
            manager.setCredential("email.password", "email123");
            System.out.println("  - Encrypted email credentials");

            // Save all encrypted credentials
            manager.saveCredentials();

            System.out.println();
            System.out.println("SUCCESS: Encrypted credentials saved to config/credentials.encrypted");
            System.out.println();
            System.out.println("IMPORTANT SECURITY NOTES:");
            System.out.println("1. The encrypted file is protected by a master key");
            System.out.println("2. Set LEGACY_MASTER_KEY environment variable in production");
            System.out.println("3. Keep the credentials.encrypted file secure");
            System.out.println("4. Do not commit this file to version control");
            System.out.println("5. Rotate credentials regularly");
            System.out.println();
            System.out.println("You can now safely run the application with encrypted credentials.");

        } catch (Exception e) {
            System.err.println("ERROR: Failed to setup encrypted credentials");
            System.err.println(e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
