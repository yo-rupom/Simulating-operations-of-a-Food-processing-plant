package com.example.dummytest1.ashfak.supplychain;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Raw material issue record stored in issueLog.bin.
 */
public class MaterialIssue implements Serializable {
    private static final long serialVersionUID = 1L;

    private String issueNumber;
    private String batchId;
    private String materialId;
    private String materialName;
    private String lotNumber;
    private double quantity;
    private String receiverName;
    private LocalDate issuedDate;
    private String notes;
    private boolean handedOver;

    public MaterialIssue(String issueNumber, String batchId, String materialId, String materialName,
                         String lotNumber, double quantity, String receiverName,
                         LocalDate issuedDate, String notes, boolean handedOver) {
        this.issueNumber = issueNumber;
        this.batchId = batchId;
        this.materialId = materialId;
        this.materialName = materialName;
        this.lotNumber = lotNumber;
        this.quantity = quantity;
        this.receiverName = receiverName;
        this.issuedDate = issuedDate;
        this.notes = notes;
        this.handedOver = handedOver;
    }

    public String getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(String issueNumber) {
        this.issueNumber = issueNumber;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getMaterialId() {
        return materialId;
    }

    public void setMaterialId(String materialId) {
        this.materialId = materialId;
    }

    public String getMaterialName() {
        return materialName;
    }

    public void setMaterialName(String materialName) {
        this.materialName = materialName;
    }

    public String getLotNumber() {
        return lotNumber;
    }

    public void setLotNumber(String lotNumber) {
        this.lotNumber = lotNumber;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public LocalDate getIssuedDate() {
        return issuedDate;
    }

    public void setIssuedDate(LocalDate issuedDate) {
        this.issuedDate = issuedDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isHandedOver() {
        return handedOver;
    }

    public void setHandedOver(boolean handedOver) {
        this.handedOver = handedOver;
    }
}
