package com.example.dummytest1.ashfak.common;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a production batch tracked across Production, Inventory, and QC.
 */
public class Batch implements Serializable {
    private static final long serialVersionUID = 1L;

    private String batchId;
    private String productId;
    private String productName;
    private int plannedQuantity;
    private String shift;
    private String status;
    private String supervisorId;
    private String supervisorName;
    private LocalDate plannedStartDate;
    private int finalOutput;
    private LocalDate manufacturedDate;

    public Batch(String batchId, String productId, String productName, int plannedQuantity,
                 String shift, String status, String supervisorId, String supervisorName,
                 LocalDate plannedStartDate, int finalOutput, LocalDate manufacturedDate) {
        this.batchId = batchId;
        this.productId = productId;
        this.productName = productName;
        this.plannedQuantity = plannedQuantity;
        this.shift = shift;
        this.status = status;
        this.supervisorId = supervisorId;
        this.supervisorName = supervisorName;
        this.plannedStartDate = plannedStartDate;
        this.finalOutput = finalOutput;
        this.manufacturedDate = manufacturedDate;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getPlannedQuantity() {
        return plannedQuantity;
    }

    public void setPlannedQuantity(int plannedQuantity) {
        this.plannedQuantity = plannedQuantity;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSupervisorId() {
        return supervisorId;
    }

    public void setSupervisorId(String supervisorId) {
        this.supervisorId = supervisorId;
    }

    public String getSupervisorName() {
        return supervisorName;
    }

    public void setSupervisorName(String supervisorName) {
        this.supervisorName = supervisorName;
    }

    public LocalDate getPlannedStartDate() {
        return plannedStartDate;
    }

    public void setPlannedStartDate(LocalDate plannedStartDate) {
        this.plannedStartDate = plannedStartDate;
    }

    public int getFinalOutput() {
        return finalOutput;
    }

    public void setFinalOutput(int finalOutput) {
        this.finalOutput = finalOutput;
    }

    public LocalDate getManufacturedDate() {
        return manufacturedDate;
    }

    public void setManufacturedDate(LocalDate manufacturedDate) {
        this.manufacturedDate = manufacturedDate;
    }

    @Override
    public String toString() {
        return batchId + " (" + productName + " - " + status + ")";
    }
}
