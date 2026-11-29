package com.example.dummytest1.ashfak.supplychain;

/**
 * Helper table-row class representing calculated raw material requirement for a batch.
 */
public class MaterialRequirementRow {
    private String materialId;
    private String materialName;
    private String unit;
    private double requiredQty;
    private double alreadyIssued;
    private double toIssue;
    private double availableQty;
    private double shortfall;
    private String status;

    public MaterialRequirementRow(String materialId, String materialName, String unit,
                                  double requiredQty, double alreadyIssued, double toIssue,
                                  double availableQty, double shortfall, String status) {
        this.materialId = materialId;
        this.materialName = materialName;
        this.unit = unit;
        this.requiredQty = requiredQty;
        this.alreadyIssued = alreadyIssued;
        this.toIssue = toIssue;
        this.availableQty = availableQty;
        this.shortfall = shortfall;
        this.status = status;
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

    public double getRequiredQty() {
        return requiredQty;
    }

    public void setRequiredQty(double requiredQty) {
        this.requiredQty = requiredQty;
    }

    public double getAlreadyIssued() {
        return alreadyIssued;
    }

    public void setAlreadyIssued(double alreadyIssued) {
        this.alreadyIssued = alreadyIssued;
    }

    public double getToIssue() {
        return toIssue;
    }

    public void setToIssue(double toIssue) {
        this.toIssue = toIssue;
    }

    public double getAvailableQty() {
        return availableQty;
    }

    public void setAvailableQty(double availableQty) {
        this.availableQty = availableQty;
    }

    public double getShortfall() {
        return shortfall;
    }

    public void setShortfall(double shortfall) {
        this.shortfall = shortfall;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
