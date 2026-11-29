package com.pranfoods.plant.model;

import java.io.Serializable;

/**
 * Abstract base class for all plant system users.
 * Demonstrates abstraction, encapsulation, final field, and polymorphism.
 */
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    protected final String userId;
    protected String password;
    protected String name;
    protected String role;

    public User(String userId, String password, String name, String role) {
        this.userId = userId;
        this.password = password;
        this.name = name;
        this.role = role;
    }

    public abstract String getDashboardFxml();

    public boolean verifyPassword(String inputPassword) {
        return this.password != null && this.password.equals(inputPassword);
    }

    public String getUserId() {
        return userId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    @Override
    public String toString() {
        return userId + " - " + name + " (" + role + ")";
    }
}
