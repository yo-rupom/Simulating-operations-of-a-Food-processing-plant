package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * UserAccount representing credentials stored in users.bin.
 * Follows the UML Class Diagram exactly.
 */
public class UserAccount implements Serializable {
    private static final long serialVersionUID = 1L;

    private String userId;
    private String passwordHash; // stores password or simple hash as per lab practice
    private String role;         // Plant Manager, Quality Control Officer, etc.
    private boolean active;

    public UserAccount() {
    }

    public UserAccount(String userId, String passwordHash, String role, boolean active) {
        this.userId = userId;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = active;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "UserAccount{" +
                "userId='" + userId + '\'' +
                ", role='" + role + '\'' +
                ", active=" + active +
                '}';
    }
}
