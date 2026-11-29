package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * Batch representing production batches in batches.bin.
 */
public class Batch implements Serializable {
    private static final long serialVersionUID = 1L;

    private String batchId;
    private String planId;
    private String product;
    private int plannedQty;
    private int actualQty;
    private String status; // "Running", "Awaiting QC", "Inspected - Pending Tests", "Tested - Pass", "Tested - Fail", "QC Approved", "QC Rejected", "Reprocessing Requested", "Stocked"
    private String shift;
    private String supervisorId;
    private String plannedDate;
    private String startDate;
    private String completionDate;
    private int defectCount;
    private double defectRate;
    private int reprocessCount;
    private String remarks;

    public Batch() {
    }

    public Batch(String batchId, String planId, String product, int plannedQty, int actualQty, String status, String shift, String supervisorId, String plannedDate) {
        this.batchId = batchId;
        this.planId = planId;
        this.product = product;
        this.plannedQty = plannedQty;
        this.actualQty = actualQty;
        this.status = status;
        this.shift = shift;
        this.supervisorId = supervisorId;
        this.plannedDate = plannedDate;
        this.reprocessCount = 0;
        this.defectCount = 0;
        this.defectRate = 0.0;
        this.remarks = "";
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getPlanId() {
        return planId;
    }

    public void setPlanId(String planId) {
        this.planId = planId;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public int getPlannedQty() {
        return plannedQty;
    }

    public void setPlannedQty(int plannedQty) {
        this.plannedQty = plannedQty;
    }

    public int getActualQty() {
        return actualQty;
    }

    public void setActualQty(int actualQty) {
        this.actualQty = actualQty;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    public String getSupervisorId() {
        return supervisorId;
    }

    public void setSupervisorId(String supervisorId) {
        this.supervisorId = supervisorId;
    }

    public String getPlannedDate() {
        return plannedDate;
    }

    public void setPlannedDate(String plannedDate) {
        this.plannedDate = plannedDate;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getCompletionDate() {
        return completionDate;
    }

    public void setCompletionDate(String completionDate) {
        this.completionDate = completionDate;
    }

    public int getDefectCount() {
        return defectCount;
    }

    public void setDefectCount(int defectCount) {
        this.defectCount = defectCount;
    }

    public double getDefectRate() {
        return defectRate;
    }

    public void setDefectRate(double defectRate) {
        this.defectRate = defectRate;
    }

    public int getReprocessCount() {
        return reprocessCount;
    }

    public void setReprocessCount(int reprocessCount) {
        this.reprocessCount = reprocessCount;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    @Override
    public String toString() {
        return batchId + " - " + product + " (" + status + ")";
    }
}
