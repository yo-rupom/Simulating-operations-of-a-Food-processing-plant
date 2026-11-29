package com.example.dummytest1.ashfak.supplychain;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Single delivered material line inside a GoodsReceipt (GRN).
 */
public class GoodsReceiptLine implements Serializable {
    private static final long serialVersionUID = 1L;

    private String lineId;
    private String materialId;
    private String materialName;
    private double quantity;
    private String lotNumber;
    private LocalDate expiryDate;
    private String condition;
    private String qcStatus;

    public GoodsReceiptLine(String lineId, String materialId, String materialName, double quantity,
                            String lotNumber, LocalDate expiryDate, String condition, String qcStatus) {
        this.lineId = lineId;
        this.materialId = materialId;
        this.materialName = materialName;
        this.quantity = quantity;
        this.lotNumber = lotNumber;
        this.expiryDate = expiryDate;
        this.condition = condition;
        this.qcStatus = qcStatus;
    }

    public String getLineId() {
        return lineId;
    }

    public void setLineId(String lineId) {
        this.lineId = lineId;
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

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getLotNumber() {
        return lotNumber;
    }

    public void setLotNumber(String lotNumber) {
        this.lotNumber = lotNumber;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public String getQcStatus() {
        return qcStatus;
    }

    public void setQcStatus(String qcStatus) {
        this.qcStatus = qcStatus;
    }
}
