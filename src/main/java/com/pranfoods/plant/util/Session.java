package com.pranfoods.plant.util;

import com.pranfoods.plant.model.User;

/**
 * Holds the active logged-in user session and simple cross-scene state.
 */
public class Session {

    private static User currentUser;
    private static String sessionToken;
    private static boolean unsavedChanges = false;

    // Optional fields used when jumping from one goal scene to another with prefilled data
    private static String prefillArea;
    private static String prefillDescription;
    private static String prefillRequestId;
    private static String prefillHazardId;

    public static void startSession(User user) {
        currentUser = user;
        int randomCode = (int) (Math.random() * 900000) + 100000;
        sessionToken = "TOKEN-" + user.getUserId() + "-" + randomCode;
        unsavedChanges = false;
    }

    public static void clearSession() {
        currentUser = null;
        sessionToken = null;
        unsavedChanges = false;
        clearPrefills();
    }

    public static void clearPrefills() {
        prefillArea = null;
        prefillDescription = null;
        prefillRequestId = null;
        prefillHazardId = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static String getSessionToken() {
        return sessionToken;
    }

    public static boolean isUnsavedChanges() {
        return unsavedChanges;
    }

    public static void setUnsavedChanges(boolean unsavedChanges) {
        Session.unsavedChanges = unsavedChanges;
    }

    public static String getPrefillArea() {
        return prefillArea;
    }

    public static void setPrefillArea(String prefillArea) {
        Session.prefillArea = prefillArea;
    }

    public static String getPrefillDescription() {
        return prefillDescription;
    }

    public static void setPrefillDescription(String prefillDescription) {
        Session.prefillDescription = prefillDescription;
    }

    public static String getPrefillRequestId() {
        return prefillRequestId;
    }

    public static void setPrefillRequestId(String prefillRequestId) {
        Session.prefillRequestId = prefillRequestId;
    }

    public static String getPrefillHazardId() {
        return prefillHazardId;
    }

    public static void setPrefillHazardId(String prefillHazardId) {
        Session.prefillHazardId = prefillHazardId;
    }
}
