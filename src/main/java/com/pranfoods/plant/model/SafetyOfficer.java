package com.pranfoods.plant.model;

/**
 * User 8: Safety Officer.
 * Inherits Employee and overrides getDashboardFxml() for role-based routing.
 */
public class SafetyOfficer extends Employee {
    private static final long serialVersionUID = 1L;

    public SafetyOfficer(String userId, String password, String name,
                         String department, String section, String designation, String phone, boolean active) {
        super(userId, password, name, "Safety Officer", department, section, designation, phone, active);
    }

    @Override
    public String getDashboardFxml() {
        return "SafetyDashboard.fxml";
    }
}
