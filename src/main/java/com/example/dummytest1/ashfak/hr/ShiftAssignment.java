package com.example.dummytest1.ashfak.hr;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Scheduled employee shift entry stored in shiftAssignments.bin.
 */
public class ShiftAssignment implements Serializable {
    private static final long serialVersionUID = 1L;

    private String assignmentId;
    private String employeeId;
    private String employeeName;
    private String department;
    private LocalDate date;
    private String shiftName;
    private String startTime;
    private String endTime;
    private int hours;
    private String status;
    private boolean needsReview;
    private String assignedBy;

    public ShiftAssignment(String assignmentId, String employeeId, String employeeName, String department,
                           LocalDate date, String shiftName, String startTime, String endTime,
                           int hours, String status, boolean needsReview, String assignedBy) {
        this.assignmentId = assignmentId;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.department = department;
        this.date = date;
        this.shiftName = shiftName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.hours = hours;
        this.status = status;
        this.needsReview = needsReview;
        this.assignedBy = assignedBy;
    }

    public String getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(String assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getShiftName() {
        return shiftName;
    }

    public void setShiftName(String shiftName) {
        this.shiftName = shiftName;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public int getHours() {
        return hours;
    }

    public void setHours(int hours) {
        this.hours = hours;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isNeedsReview() {
        return needsReview;
    }

    public void setNeedsReview(boolean needsReview) {
        this.needsReview = needsReview;
    }

    public String getAssignedBy() {
        return assignedBy;
    }

    public void setAssignedBy(String assignedBy) {
        this.assignedBy = assignedBy;
    }
}
