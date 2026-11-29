package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * ResourceRequest in requests.bin.
 * Approved/rejected by Plant Manager (Goal 7).
 */
public class ResourceRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String requestId;
    private String type;         // "Material", "Maintenance", "Operational"
    private double amount;
    private String status;       // "Pending", "Approved", "Rejected"
    private String budgetMonth;  // e.g. "November 2026"
    private String justification;
    private String requesterId;
    private String approverId;
    private String remarks;
    private String timestamp;

    public ResourceRequest() {
    }

    public ResourceRequest(String requestId, String type, double amount, String status, String budgetMonth, String justification, String requesterId) {
        this.requestId = requestId;
        this.type = type;
        this.amount = amount;
        this.status = status;
        this.budgetMonth = budgetMonth;
        this.justification = justification;
        this.requesterId = requesterId;
        this.approverId = "";
        this.remarks = "";
        this.timestamp = "";
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getBudgetMonth() {
        return budgetMonth;
    }

    public void setBudgetMonth(String budgetMonth) {
        this.budgetMonth = budgetMonth;
    }

    public String getJustification() {
        return justification;
    }

    public void setJustification(String justification) {
        this.justification = justification;
    }

    public String getRequesterId() {
        return requesterId;
    }

    public void setRequesterId(String requesterId) {
        this.requesterId = requesterId;
    }

    public String getApproverId() {
        return approverId;
    }

    public void setApproverId(String approverId) {
        this.approverId = approverId;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return requestId + " (" + type + " - " + amount + " BDT)";
    }
}
