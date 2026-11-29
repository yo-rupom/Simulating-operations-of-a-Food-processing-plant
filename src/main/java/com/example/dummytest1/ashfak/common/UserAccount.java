package com.example.dummytest1.ashfak.common;

import java.io.Serializable;

/**
 * Stores login credentials and role information in users.bin.
 */
public class UserAccount implements Serializable {
    private static final long serialVersionUID = 1L;

    private String userId;
    private String name;
    private String role;
    private String password;
    private String status;
    private int failedLoginCount;

    public UserAccount(String userId, String name, String role, String password, String status) {
        this.userId = userId;
        this.name = name;
        this.role = role;
        this.password = password;
        this.status = status;
        this.failedLoginCount = 0;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getFailedLoginCount() {
        return failedLoginCount;
    }

    public void setFailedLoginCount(int failedLoginCount) {
        this.failedLoginCount = failedLoginCount;
    }

    @Override
    public String toString() {
        return userId + " - " + name + " (" + role + ")";
    }
}
