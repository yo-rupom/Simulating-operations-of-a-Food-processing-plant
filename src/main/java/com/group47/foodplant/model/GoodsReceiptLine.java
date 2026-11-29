package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * GoodsReceiptLine in goodsReceipts.bin representing incoming shipments from suppliers.
 */
public class GoodsReceiptLine implements Serializable {
    private static final long serialVersionUID = 1L;

    private String grnNo;
    private String lineId;
    private String material;
    private String supplier;
    private String lotNo;
    private double quantity;
    private String receivedDate;
    private String inspectionStatus; // "Pending Inspection", "Awaiting Test", "Approved for Use", "On Hold", "Rejected", "Failed Test"
    private String expiryDate;
    private String condition;

    public GoodsReceiptLine() {
    }

    public GoodsReceiptLine(String grnNo, String lineId, String material, String supplier, String lotNo, double quantity, String receivedDate, String inspectionStatus, String expiryDate, String condition) {
        this.grnNo = grnNo;
        this.lineId = lineId;
        this.material = material;
        this.supplier = supplier;
        this.lotNo = lotNo;
        this.quantity = quantity;
        this.receivedDate = receivedDate;
        this.inspectionStatus = inspectionStatus;
        this.expiryDate = expiryDate;
        this.condition = condition;
    }

    public String getGrnNo() {
        return grnNo;
    }

    public void setGrnNo(String grnNo) {
        this.grnNo = grnNo;
    }

    public String getLineId() {
        return lineId;
    }

    public void setLineId(String lineId) {
        this.lineId = lineId;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    public String getLotNo() {
        return lotNo;
    }

    public void setLotNo(String lotNo) {
        this.lotNo = lotNo;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getReceivedDate() {
        return receivedDate;
    }

    public void setReceivedDate(String receivedDate) {
        this.receivedDate = receivedDate;
    }

    public String getInspectionStatus() {
        return inspectionStatus;
    }

    public void setInspectionStatus(String inspectionStatus) {
        this.inspectionStatus = inspectionStatus;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    @Override
    public String toString() {
        return grnNo + " - " + lineId + ": " + material;
    }
}
