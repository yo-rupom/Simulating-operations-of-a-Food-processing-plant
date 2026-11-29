package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * Material in inventory (materials.bin).
 */
public class Material implements Serializable {
    private static final long serialVersionUID = 1L;

    private String materialId;
    private String name;
    private double quantity;
    private double minimumStock;
    private String unit;
    private String category;
    private String storageLocation;
    private double quarantinedQty;

    public Material() {
    }

    public Material(String materialId, String name, double quantity, double minimumStock, String unit, String category, String storageLocation) {
        this.materialId = materialId;
        this.name = name;
        this.quantity = quantity;
        this.minimumStock = minimumStock;
        this.unit = unit;
        this.category = category;
        this.storageLocation = storageLocation;
        this.quarantinedQty = 0.0;
    }

    public String getMaterialId() {
        return materialId;
    }

    public void setMaterialId(String materialId) {
        this.materialId = materialId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public double getMinimumStock() {
        return minimumStock;
    }

    public void setMinimumStock(double minimumStock) {
        this.minimumStock = minimumStock;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getStorageLocation() {
        return storageLocation;
    }

    public void setStorageLocation(String storageLocation) {
        this.storageLocation = storageLocation;
    }

    public double getQuarantinedQty() {
        return quarantinedQty;
    }

    public void setQuarantinedQty(double quarantinedQty) {
        this.quarantinedQty = quarantinedQty;
    }

    public boolean isLowStock() {
        return this.quantity <= this.minimumStock;
    }

    @Override
    public String toString() {
        return name + " (" + quantity + " " + unit + ")";
    }
}
