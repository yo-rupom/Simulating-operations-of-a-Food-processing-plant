package com.example.dummytest1.ashfak.common;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * High-value purchase order or resource approval request stored in requests.bin.
 */
public class ResourceRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String requestId;
    private String type;
    private String poNumber;
    private String supplierName;
    private double estimatedCost;
    private String requestedBy;
    private String status;
    private LocalDate createdDate;
    private String justification;
    private String remarks;

    public ResourceRequest(String requestId, String type, String poNumber, String supplierName,
                           double estimatedCost, String requestedBy, String status,
                           LocalDate createdDate, String justification, String remarks) {
        this.requestId = requestId;
        this.type = type;
        this.poNumber = poNumber;
        this.supplierName = supplierName;
        this.estimatedCost = estimatedCost;
        this.requestedBy = requestedBy;
        this.status = status;
        this.createdDate = createdDate;
        this.justification = justification;
        this.remarks = remarks;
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

    public String getPoNumber() {
        return poNumber;
    }

    public void setPoNumber(String poNumber) {
        this.poNumber = poNumber;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public double getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(double estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public String getRequestedBy() {
        return requestedBy;
    }

    public void setRequestedBy(String requestedBy) {
        this.requestedBy = requestedBy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    public String getJustification() {
        return justification;
    }

    public void setJustification(String justification) {
        this.justification = justification;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
