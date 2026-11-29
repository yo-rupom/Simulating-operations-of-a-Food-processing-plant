package com.example.dummytest1.ashfak.hr;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Department transfer log record stored in employeeHistory.bin.
 */
public class DepartmentTransfer implements Serializable {
    private static final long serialVersionUID = 1L;

    private String transferId;
    private String employeeId;
    private String employeeName;
    private String fromDepartment;
    private String toDepartment;
    private LocalDate effectiveDate;
    private String reason;
    private String approvedBy;

    public DepartmentTransfer(String transferId, String employeeId, String employeeName,
                              String fromDepartment, String toDepartment, LocalDate effectiveDate,
                              String reason, String approvedBy) {
        this.transferId = transferId;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.fromDepartment = fromDepartment;
        this.toDepartment = toDepartment;
        this.effectiveDate = effectiveDate;
        this.reason = reason;
        this.approvedBy = approvedBy;
    }

    public String getTransferId() {
        return transferId;
    }

    public void setTransferId(String transferId) {
        this.transferId = transferId;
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

    public String getFromDepartment() {
        return fromDepartment;
    }

    public void setFromDepartment(String fromDepartment) {
        this.fromDepartment = fromDepartment;
    }

    public String getToDepartment() {
        return toDepartment;
    }

    public void setToDepartment(String toDepartment) {
        this.toDepartment = toDepartment;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(LocalDate effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }
}
