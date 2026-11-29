package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * ProductionPlan representing plans submitted by Supervisor and approved by Plant Manager (plans.bin).
 */
public class ProductionPlan implements Serializable {
    private static final long serialVersionUID = 1L;

    private String planId;
    private String product;
    private int plannedQuantity;
    private String plannedDate;
    private String supervisor;
    private String status; // "Pending Approval", "Approved", "Rejected"
    private String approverId;
    private String approverRemarks;
    private String decisionTimestamp;
    private String rawMaterialsRequired;
    private String machinesRequired;
    private int workersRequired;
    private String expectedDuration;

    public ProductionPlan() {
    }

    public ProductionPlan(String planId, String product, int plannedQuantity, String plannedDate, String supervisor, String status, String rawMaterialsRequired, String machinesRequired, int workersRequired, String expectedDuration) {
        this.planId = planId;
        this.product = product;
        this.plannedQuantity = plannedQuantity;
        this.plannedDate = plannedDate;
        this.supervisor = supervisor;
        this.status = status;
        this.rawMaterialsRequired = rawMaterialsRequired;
        this.machinesRequired = machinesRequired;
        this.workersRequired = workersRequired;
        this.expectedDuration = expectedDuration;
        this.approverId = "";
        this.approverRemarks = "";
        this.decisionTimestamp = "";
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

    public int getPlannedQuantity() {
        return plannedQuantity;
    }

    public void setPlannedQuantity(int plannedQuantity) {
        this.plannedQuantity = plannedQuantity;
    }

    public String getPlannedDate() {
        return plannedDate;
    }

    public void setPlannedDate(String plannedDate) {
        this.plannedDate = plannedDate;
    }

    public String getSupervisor() {
        return supervisor;
    }

    public void setSupervisor(String supervisor) {
        this.supervisor = supervisor;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getApproverId() {
        return approverId;
    }

    public void setApproverId(String approverId) {
        this.approverId = approverId;
    }

    public String getApproverRemarks() {
        return approverRemarks;
    }

    public void setApproverRemarks(String approverRemarks) {
        this.approverRemarks = approverRemarks;
    }

    public String getDecisionTimestamp() {
        return decisionTimestamp;
    }

    public void setDecisionTimestamp(String decisionTimestamp) {
        this.decisionTimestamp = decisionTimestamp;
    }

    public String getRawMaterialsRequired() {
        return rawMaterialsRequired;
    }

    public void setRawMaterialsRequired(String rawMaterialsRequired) {
        this.rawMaterialsRequired = rawMaterialsRequired;
    }

    public String getMachinesRequired() {
        return machinesRequired;
    }

    public void setMachinesRequired(String machinesRequired) {
        this.machinesRequired = machinesRequired;
    }

    public int getWorkersRequired() {
        return workersRequired;
    }

    public void setWorkersRequired(int workersRequired) {
        this.workersRequired = workersRequired;
    }

    public String getExpectedDuration() {
        return expectedDuration;
    }

    public void setExpectedDuration(String expectedDuration) {
        this.expectedDuration = expectedDuration;
    }

    @Override
    public String toString() {
        return planId + " - " + product + " (" + status + ")";
    }
}
