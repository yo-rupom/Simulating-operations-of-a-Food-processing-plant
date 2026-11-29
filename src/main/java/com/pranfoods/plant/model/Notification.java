package com.pranfoods.plant.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Shared notification record stored in notifications.bin.
 */
public class Notification implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String notificationId;
    private String targetRole;
    private String targetUserId;
    private String title;
    private String message;
    private String referenceId;
    private boolean cleared;
    private LocalDateTime createdAt;

    public Notification(String notificationId, String targetRole, String targetUserId,
                        String title, String message, String referenceId) {
        this.notificationId = notificationId;
        this.targetRole = targetRole;
        this.targetUserId = targetUserId;
        this.title = title;
        this.message = message;
        this.referenceId = referenceId;
        this.cleared = false;
        this.createdAt = LocalDateTime.now();
    }

    public String getNotificationId() {
        return notificationId;
    }

    public String getTargetRole() {
        return targetRole;
    }

    public void setTargetRole(String targetRole) {
        this.targetRole = targetRole;
    }

    public String getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(String targetUserId) {
        this.targetUserId = targetUserId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public boolean isCleared() {
        return cleared;
    }

    public void setCleared(boolean cleared) {
        this.cleared = cleared;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
