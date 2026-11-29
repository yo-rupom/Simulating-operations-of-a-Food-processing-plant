package com.pranfoods.plant.model;

/**
 * Employee extends User with department, section, designation, phone, and active status.
 */
public class Employee extends User {
    private static final long serialVersionUID = 1L;

    private String department;
    private String section;
    private String designation;
    private String phone;
    private boolean active;

    public Employee(String userId, String password, String name, String role,
                    String department, String section, String designation, String phone, boolean active) {
        super(userId, password, name, role);
        this.department = department;
        this.section = section;
        this.designation = designation;
        this.phone = phone;
        this.active = active;
    }

    @Override
    public String getDashboardFxml() {
        return null;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
