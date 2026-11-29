package com.pranfoods.plant.util;

/**
 * Simple input validation helper methods using plain loops and Character checks.
 */
public class ValidationHelper {

    /**
     * Checks that a User/Employee ID is exactly 6 digits.
     */
    public static boolean isValidSixDigitId(String text) {
        if (text == null || text.length() != 6) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Validates password: 8 to 20 chars, at least 1 uppercase, 1 lowercase, and 1 digit.
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 20) {
            return false;
        }
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            if (Character.isUpperCase(ch)) {
                hasUpper = true;
            } else if (Character.isLowerCase(ch)) {
                hasLower = true;
            } else if (Character.isDigit(ch)) {
                hasDigit = true;
            }
        }
        return hasUpper && hasLower && hasDigit;
    }

    /**
     * Validates machine search text: alphanumeric, hyphen, and space only, max 30 chars.
     */
    public static boolean isValidSearchText(String text) {
        if (text == null) {
            return true;
        }
        if (text.length() > 30) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (!Character.isLetterOrDigit(ch) && ch != '-' && ch != ' ') {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks whether a string contains at least one letter or digit
     * (rejects strings made of special characters/spaces only).
     */
    public static boolean hasLetterOrDigit(String text) {
        if (text == null) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            if (Character.isLetterOrDigit(text.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Parses a non-negative integer, or returns -1 if invalid.
     */
    public static int parseNonNegativeInt(String text) {
        if (text == null || text.trim().isEmpty()) {
            return -1;
        }
        try {
            int val = Integer.parseInt(text.trim());
            if (val < 0) {
                return -1;
            }
            return val;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Parses a positive integer, or returns -1 if invalid.
     */
    public static int parsePositiveInt(String text) {
        int val = parseNonNegativeInt(text);
        if (val <= 0) {
            return -1;
        }
        return val;
    }

    /**
     * Validates a non-negative decimal number with at most 2 decimal places.
     * Returns -1.0 if invalid.
     */
    public static double parseNonNegativeDecimalMax2(String text) {
        if (text == null || text.trim().isEmpty()) {
            return -1.0;
        }
        String trimmed = text.trim();
        int dotIndex = trimmed.indexOf('.');
        if (dotIndex != -1) {
            String decimals = trimmed.substring(dotIndex + 1);
            if (decimals.length() > 2) {
                return -1.0;
            }
        }
        try {
            double val = Double.parseDouble(trimmed);
            if (val < 0) {
                return -1.0;
            }
            return val;
        } catch (NumberFormatException e) {
            return -1.0;
        }
    }
}
