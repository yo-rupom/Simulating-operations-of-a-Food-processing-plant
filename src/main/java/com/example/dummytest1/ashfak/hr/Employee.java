package com.example.dummytest1.ashfak.hr;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Employee master record stored in employees.bin.
 */
public class Employee implements Serializable {
    private static final long serialVersionUID = 1L;

    private String employeeId;
    private String name;
    private String nid;
    private String phone;
    private String email;
    private String address;
    private String gender;
    private String department;
    private String designation;
    private String employmentType;
    private String shift;
    private LocalDate joiningDate;
    private LocalDate employmentEndDate;
    private String status;
    private int annualLeaveBalance;
    private int sickLeaveBalance;
    private int casualLeaveBalance;

    public Employee(String employeeId, String name, String nid, String phone, String email,
                    String address, String gender, String department, String designation,
                    String employmentType, String shift, LocalDate joiningDate,
                    LocalDate employmentEndDate, String status,
                    int annualLeaveBalance, int sickLeaveBalance, int casualLeaveBalance) {
        this.employeeId = employeeId;
        this.name = name;
        this.nid = nid;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.gender = gender;
        this.department = department;
        this.designation = designation;
        this.employmentType = employmentType;
        this.shift = shift;
        this.joiningDate = joiningDate;
        this.employmentEndDate = employmentEndDate;
        this.status = status;
        this.annualLeaveBalance = annualLeaveBalance;
        this.sickLeaveBalance = sickLeaveBalance;
        this.casualLeaveBalance = casualLeaveBalance;
    }

    public int getLeaveBalanceByType(String leaveType) {
        if ("Annual".equalsIgnoreCase(leaveType)) {
            return annualLeaveBalance;
        } else if ("Sick".equalsIgnoreCase(leaveType)) {
            return sickLeaveBalance;
        } else if ("Casual".equalsIgnoreCase(leaveType)) {
            return casualLeaveBalance;
        }
        return 0;
    }

    public void deductLeaveBalance(String leaveType, int days) {
        if ("Annual".equalsIgnoreCase(leaveType)) {
            annualLeaveBalance = Math.max(0, annualLeaveBalance - days);
        } else if ("Sick".equalsIgnoreCase(leaveType)) {
            sickLeaveBalance = Math.max(0, sickLeaveBalance - days);
        } else if ("Casual".equalsIgnoreCase(leaveType)) {
            casualLeaveBalance = Math.max(0, casualLeaveBalance - days);
        }
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNid() {
        return nid;
    }

    public void setNid(String nid) {
        this.nid = nid;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getEmploymentType() {
        return employmentType;
    }

    public void setEmploymentType(String employmentType) {
        this.employmentType = employmentType;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }

    public LocalDate getEmploymentEndDate() {
        return employmentEndDate;
    }

    public void setEmploymentEndDate(LocalDate employmentEndDate) {
        this.employmentEndDate = employmentEndDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getAnnualLeaveBalance() {
        return annualLeaveBalance;
    }

    public void setAnnualLeaveBalance(int annualLeaveBalance) {
        this.annualLeaveBalance = annualLeaveBalance;
    }

    public int getSickLeaveBalance() {
        return sickLeaveBalance;
    }

    public void setSickLeaveBalance(int sickLeaveBalance) {
        this.sickLeaveBalance = sickLeaveBalance;
    }

    public int getCasualLeaveBalance() {
        return casualLeaveBalance;
    }

    public void setCasualLeaveBalance(int casualLeaveBalance) {
        this.casualLeaveBalance = casualLeaveBalance;
    }

    @Override
    public String toString() {
        return employeeId + " - " + name + " (" + department + ")";
    }
}
