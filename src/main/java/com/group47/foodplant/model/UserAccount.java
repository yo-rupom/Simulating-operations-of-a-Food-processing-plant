package com.group47.foodplant.model;
import java.io.Serializable;
public class UserAccount implements Serializable {
    private static final long serialVersionUID = 1L;
    private String userId;
    private String passwordHash;
    private String role;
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
