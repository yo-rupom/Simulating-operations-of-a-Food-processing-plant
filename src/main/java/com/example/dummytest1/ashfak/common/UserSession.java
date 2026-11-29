package com.example.dummytest1.ashfak.common;

/**
 * Holds the currently logged-in user session in memory.
 */
public class UserSession {
    private static UserAccount currentUser;
    private static String sessionToken;

    public static void login(UserAccount account) {
        currentUser = account;
        sessionToken = "SES-" + account.getUserId() + "-" + System.currentTimeMillis();
    }

    public static void logout() {
        currentUser = null;
        sessionToken = null;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static UserAccount getCurrentUser() {
        return currentUser;
    }

    public static String getCurrentUserId() {
        if (currentUser == null) {
            return "UNKNOWN";
        }
        return currentUser.getUserId();
    }

    public static String getCurrentUserName() {
        if (currentUser == null) {
            return "Guest";
        }
        return currentUser.getName();
    }

    public static String getCurrentRole() {
        if (currentUser == null) {
            return "";
        }
        return currentUser.getRole();
    }

    public static String getSessionToken() {
        return sessionToken;
    }
}
