package com.pranfoods.plant.model;

/**
 * User 7: Maintenance Technician.
 * Inherits Employee and overrides getDashboardFxml() for role-based routing.
 */
public class MaintenanceTechnician extends Employee {
    private static final long serialVersionUID = 1L;

    public MaintenanceTechnician(String userId, String password, String name,
                                 String department, String section, String designation, String phone, boolean active) {
        super(userId, password, name, "Maintenance Technician", department, section, designation, phone, active);
    }

    @Override
    public String getDashboardFxml() {
        return "MaintenanceDashboard.fxml";
    }
}
