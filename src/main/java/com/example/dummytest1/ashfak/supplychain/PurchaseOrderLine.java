package com.example.dummytest1.ashfak.supplychain;

import java.io.Serializable;

/**
 * Single item line inside a PurchaseOrder.
 */
public class PurchaseOrderLine implements Serializable {
    private static final long serialVersionUID = 1L;

    private String lineId;
    private String materialId;
    private String materialName;
    private String unit;
    private double orderedQuantity;
    private double receivedQuantity;
    private double unitPrice;
    private double lineTotal;

    public PurchaseOrderLine(String lineId, String materialId, String materialName, String unit,
                             double orderedQuantity, double unitPrice) {
        this.lineId = lineId;
        this.materialId = materialId;
        this.materialName = materialName;
        this.unit = unit;
        this.orderedQuantity = orderedQuantity;
        this.receivedQuantity = 0.0;
        this.unitPrice = unitPrice;
        this.lineTotal = orderedQuantity * unitPrice;
    }

    public double getRemainingQuantity() {
        double rem = orderedQuantity - receivedQuantity;
        if (rem < 0) {
            return 0.0;
        }
        return rem;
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

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public double getOrderedQuantity() {
        return orderedQuantity;
    }

    public void setOrderedQuantity(double orderedQuantity) {
        this.orderedQuantity = orderedQuantity;
        this.lineTotal = this.orderedQuantity * this.unitPrice;
    }

    public double getReceivedQuantity() {
        return receivedQuantity;
    }

    public void setReceivedQuantity(double receivedQuantity) {
        this.receivedQuantity = receivedQuantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
        this.lineTotal = this.orderedQuantity * this.unitPrice;
    }

    public double getLineTotal() {
        return lineTotal;
    }

    public void setLineTotal(double lineTotal) {
        this.lineTotal = lineTotal;
    }
}
