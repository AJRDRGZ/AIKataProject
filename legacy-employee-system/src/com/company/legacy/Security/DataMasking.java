/**
 * Data Masking Utility
 * Copyright (c) 2025 LegacyCorp Inc.
 *
 * Provides PII (Personally Identifiable Information) masking for GDPR compliance
 * Masks sensitive data like SSN, credit cards, etc.
 *
 * @author Security Team
 * @version 2.0
 */
package com.company.legacy.Security;

public class DataMasking {

    /**
     * Helper method to repeat a character (Java 8 compatible)
     */
    private static String repeatChar(char ch, int count) {
        if (count <= 0) return "";
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(ch);
        }
        return sb.toString();
    }

    /**
     * Masks a Social Security Number for display
     * GDPR/Privacy Compliance: Only shows last 4 digits
     *
     * Examples:
     *   "123-45-6789" -> "***-**-6789"
     *   "123456789"   -> "*****6789"
     *
     * @param ssn The full SSN
     * @return Masked SSN with only last 4 digits visible
     */
    public static String maskSSN(String ssn) {
        if (ssn == null || ssn.isEmpty()) {
            return "";
        }

        // Remove any formatting (dashes, spaces)
        String cleanSSN = ssn.replaceAll("[^0-9]", "");

        if (cleanSSN.length() < 4) {
            // If less than 4 digits, mask everything
            return repeatChar('*', ssn.length());
        }

        // Show only last 4 digits
        String lastFour = cleanSSN.substring(cleanSSN.length() - 4);

        // Check if original had dashes
        if (ssn.contains("-")) {
            // Format: ***-**-6789
            return "***-**-" + lastFour;
        } else {
            // Format: *****6789
            int maskLength = cleanSSN.length() - 4;
            return repeatChar('*', maskLength) + lastFour;
        }
    }

    /**
     * Masks a credit card number
     * Only shows last 4 digits
     *
     * @param cardNumber The credit card number
     * @return Masked card number
     */
    public static String maskCreditCard(String cardNumber) {
        if (cardNumber == null || cardNumber.isEmpty()) {
            return "";
        }

        String cleanCard = cardNumber.replaceAll("[^0-9]", "");

        if (cleanCard.length() < 4) {
            return repeatChar('*', cardNumber.length());
        }

        String lastFour = cleanCard.substring(cleanCard.length() - 4);
        return "**** **** **** " + lastFour;
    }

    /**
     * Masks an email address
     * Shows first 2 chars and domain
     *
     * Example: "john.doe@example.com" -> "jo****@example.com"
     *
     * @param email The email address
     * @return Masked email
     */
    public static String maskEmail(String email) {
        if (email == null || email.isEmpty() || !email.contains("@")) {
            return "";
        }

        String[] parts = email.split("@");
        if (parts.length != 2) {
            return "***@***";
        }

        String localPart = parts[0];
        String domain = parts[1];

        if (localPart.length() <= 2) {
            return "**@" + domain;
        }

        String masked = localPart.substring(0, 2) + "****";
        return masked + "@" + domain;
    }

    /**
     * Masks a phone number
     * Shows only last 4 digits
     *
     * Example: "(555) 123-4567" -> "***-***-4567"
     *
     * @param phone The phone number
     * @return Masked phone number
     */
    public static String maskPhoneNumber(String phone) {
        if (phone == null || phone.isEmpty()) {
            return "";
        }

        String cleanPhone = phone.replaceAll("[^0-9]", "");

        if (cleanPhone.length() < 4) {
            return repeatChar('*', phone.length());
        }

        String lastFour = cleanPhone.substring(cleanPhone.length() - 4);
        return "***-***-" + lastFour;
    }

    /**
     * Check if user has permission to view unmasked PII
     * For now, only admin users can view full SSN
     *
     * @param username The current user
     * @param dataType Type of data (ssn, salary, etc.)
     * @return true if user can view unmasked data
     */
    public static boolean canViewUnmaskedData(String username, String dataType) {
        if (username == null) {
            return false;
        }

        // Only admin can view full SSN (case-insensitive)
        if ("ssn".equalsIgnoreCase(dataType)) {
            return "admin".equalsIgnoreCase(username);
        }

        // HR and admin can view salaries (case-insensitive)
        if ("salary".equalsIgnoreCase(dataType)) {
            return "admin".equalsIgnoreCase(username) || "hr".equalsIgnoreCase(username);
        }

        return false;
    }

    /**
     * Get masked or full data based on permissions
     *
     * @param ssn The full SSN
     * @param username Current user
     * @return Masked or full SSN based on permissions
     */
    public static String getSSNForDisplay(String ssn, String username) {
        if (canViewUnmaskedData(username, "ssn")) {
            return ssn; // Admin can see full SSN
        }
        return maskSSN(ssn); // Everyone else sees masked version
    }

    /**
     * Checks if a string appears to be a valid SSN format
     *
     * @param ssn The SSN to validate
     * @return true if format is valid
     */
    public static boolean isValidSSNFormat(String ssn) {
        if (ssn == null || ssn.isEmpty()) {
            return false;
        }

        // Remove formatting
        String clean = ssn.replaceAll("[^0-9]", "");

        // SSN should be exactly 9 digits
        return clean.length() == 9;
    }
}
