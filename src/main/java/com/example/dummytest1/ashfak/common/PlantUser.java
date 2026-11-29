package com.example.dummytest1.ashfak.common;

import java.io.Serializable;

/**
 * Abstract base class representing a user of the food processing plant system.
 */
public abstract class PlantUser implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String userId;
    protected String name;
    protected String role;
    protected boolean active;

    public PlantUser(String userId, String name, String role, boolean active) {
        this.userId = userId;
        this.name = name;
        this.role = role;
        this.active = active;
    }

    public abstract String getDashboardFxml();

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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return userId + " - " + name + " (" + role + ")";
    }
}
