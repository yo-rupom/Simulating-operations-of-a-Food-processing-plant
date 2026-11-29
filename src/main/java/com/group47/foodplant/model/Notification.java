package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * Notification in notifications.bin for cross-role communication.
 */
public class Notification implements Serializable {
    private static final long serialVersionUID = 1L;

    private String notificationId;
    private String recipientRole; // "Plant Manager", "Quality Control Officer", "Production Supervisor", etc.
    private String recipientId;
    private String message;
    private String timestamp;
    private boolean isRead;

    public Notification() {
    }

    public Notification(String notificationId, String recipientRole, String recipientId, String message, String timestamp, boolean isRead) {
        this.notificationId = notificationId;
        this.recipientRole = recipientRole;
        this.recipientId = recipientId;
        this.message = message;
        this.timestamp = timestamp;
        this.isRead = isRead;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(String notificationId) {
        this.notificationId = notificationId;
    }

    public String getRecipientRole() {
        return recipientRole;
    }

    public void setRecipientRole(String recipientRole) {
        this.recipientRole = recipientRole;
    }

    public String getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    @Override
    public String toString() {
        return "[" + recipientRole + "] " + message;
    }
}
