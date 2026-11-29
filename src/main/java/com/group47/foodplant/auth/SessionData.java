package com.group47.foodplant.auth;

import com.group47.foodplant.model.UserSession;

/**
 * SessionData holds the active UserSession across the application.
 */
public class SessionData {
    private static UserSession currentSession = null;

    public static UserSession getCurrentSession() {
        return currentSession;
    }

    public static void setCurrentSession(UserSession session) {
        currentSession = session;
    }

    public static boolean isLoggedIn() {
        return currentSession != null && "Active".equals(currentSession.getStatus());
    }

    public static void clearSession() {
        currentSession = null;
    }
}
