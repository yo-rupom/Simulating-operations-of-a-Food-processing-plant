package com.example.dummytest1.ashfak.common;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Notification entry saved in notifications.bin for cross-user alerts.
 */
public class Notification implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String recipientId;
    private String type;
    private String message;
    private String referenceId;
    private LocalDateTime createdAt;
    private boolean read;

    public Notification(String id, String recipientId, String type, String message,
                        String referenceId, LocalDateTime createdAt, boolean read) {
        this.id = id;
        this.recipientId = recipientId;
        this.type = type;
        this.message = message;
        this.referenceId = referenceId;
        this.createdAt = createdAt;
        this.read = read;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }
}
