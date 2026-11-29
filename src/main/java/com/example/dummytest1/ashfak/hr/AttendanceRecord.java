package com.example.dummytest1.ashfak.hr;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Daily employee attendance record stored in attendance.bin.
 */
public class AttendanceRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String recordId;
    private String employeeId;
    private String employeeName;
    private String department;
    private LocalDate date;
    private String shiftName;
    private String status;
    private String checkInTime;
    private String checkOutTime;
    private double workedHours;
    private double overtimeHours;
    private boolean earlyLeave;
    private String remarks;
    private String correctionNote;

    public AttendanceRecord(String recordId, String employeeId, String employeeName, String department,
                            LocalDate date, String shiftName, String status, String checkInTime,
                            String checkOutTime, double workedHours, double overtimeHours,
                            boolean earlyLeave, String remarks, String correctionNote) {
        this.recordId = recordId;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.department = department;
        this.date = date;
        this.shiftName = shiftName;
        this.status = status;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.workedHours = workedHours;
        this.overtimeHours = overtimeHours;
        this.earlyLeave = earlyLeave;
        this.remarks = remarks;
        this.correctionNote = correctionNote;
    }

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(String checkInTime) {
        this.checkInTime = checkInTime;
    }

    public String getCheckOutTime() {
        return checkOutTime;
    }

    public void setCheckOutTime(String checkOutTime) {
        this.checkOutTime = checkOutTime;
    }

    public double getWorkedHours() {
        return workedHours;
    }

    public void setWorkedHours(double workedHours) {
        this.workedHours = workedHours;
    }

    public double getOvertimeHours() {
        return overtimeHours;
    }

    public void setOvertimeHours(double overtimeHours) {
        this.overtimeHours = overtimeHours;
    }

    public boolean isEarlyLeave() {
        return earlyLeave;
    }

    public void setEarlyLeave(boolean earlyLeave) {
        this.earlyLeave = earlyLeave;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getCorrectionNote() {
        return correctionNote;
    }

    public void setCorrectionNote(String correctionNote) {
        this.correctionNote = correctionNote;
    }
}
