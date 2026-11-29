package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * UserSession created upon successful login.
 */
public class UserSession implements Serializable {
    private static final long serialVersionUID = 1L;

    private String token;
    private String createdAt;
    private String status;
    private String userId;
    private String role;

    public UserSession() {
    }

    public UserSession(String token, String createdAt, String status, String userId, String role) {
        this.token = token;
        this.createdAt = createdAt;
        this.status = status;
        this.userId = userId;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "UserSession{" +
                "token='" + token + '\'' +
                ", userId='" + userId + '\'' +
                ", role='" + role + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
