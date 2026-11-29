package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * PurchaseOrder in purchaseOrders.bin.
 * Reviewed by Plant Manager (Goal 7) if >= 50,000 BDT.
 */
public class PurchaseOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    private String orderId;
    private String supplierId;
    private double total;
    private String status;       // "Awaiting Approval", "Open", "Rejected", "Cancelled"
    private String budgetMonth;
    private String orderDate;
    private String expectedDeliveryDate;
    private String notes;
    private String approverId;
    private String remarks;

    public PurchaseOrder() {
    }

    public PurchaseOrder(String orderId, String supplierId, double total, String status, String budgetMonth, String orderDate, String expectedDeliveryDate, String notes) {
        this.orderId = orderId;
        this.supplierId = supplierId;
        this.total = total;
        this.status = status;
        this.budgetMonth = budgetMonth;
        this.orderDate = orderDate;
        this.expectedDeliveryDate = expectedDeliveryDate;
        this.notes = notes;
        this.approverId = "";
        this.remarks = "";
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(String supplierId) {
        this.supplierId = supplierId;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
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

    public String getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }

    public String getExpectedDeliveryDate() {
        return expectedDeliveryDate;
    }

    public void setExpectedDeliveryDate(String expectedDeliveryDate) {
        this.expectedDeliveryDate = expectedDeliveryDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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

    @Override
    public String toString() {
        return orderId + " - " + supplierId + " (" + total + " BDT)";
    }
}
