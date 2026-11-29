package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * ProductionTarget representing targets set by Plant Manager (targets.bin).
 */
public class ProductionTarget implements Serializable {
    private static final long serialVersionUID = 1L;

    private String targetId;
    private String product;
    private String periodType; // "Daily" or "Weekly"
    private String startDate;  // dd-MM-yyyy
    private int targetQuantity;
    private String setBy;      // manager ID
    private String status;     // "Active", "Superseded"

    public ProductionTarget() {
    }

    public ProductionTarget(String targetId, String product, String periodType, String startDate, int targetQuantity, String setBy, String status) {
        this.targetId = targetId;
        this.product = product;
        this.periodType = periodType;
        this.startDate = startDate;
        this.targetQuantity = targetQuantity;
        this.setBy = setBy;
        this.status = status;
    }

    public String getTargetId() {
        return targetId;
    }

    public void setTargetId(String targetId) {
        this.targetId = targetId;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public String getPeriodType() {
        return periodType;
    }

    public void setPeriodType(String periodType) {
        this.periodType = periodType;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public int getTargetQuantity() {
        return targetQuantity;
    }

    public void setTargetQuantity(int targetQuantity) {
        this.targetQuantity = targetQuantity;
    }

    public String getSetBy() {
        return setBy;
    }

    public void setSetBy(String setBy) {
        this.setBy = setBy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return targetId + " - " + product + " (" + targetQuantity + " units)";
    }
}
