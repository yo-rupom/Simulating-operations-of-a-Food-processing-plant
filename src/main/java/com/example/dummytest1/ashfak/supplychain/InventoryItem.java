package com.example.dummytest1.ashfak.supplychain;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Raw material or supply stored in materials.bin.
 */
public class InventoryItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private String itemId;
    private String itemName;
    private String category;
    private String unit;
    private double currentQuantity;
    private double quarantineQuantity;
    private double minimumStockLevel;
    private String storageLocation;
    private int minShelfLifeDays;
    private ArrayList<MaterialLot> lots;

    public InventoryItem(String itemId, String itemName, String category, String unit,
                         double currentQuantity, double quarantineQuantity, double minimumStockLevel,
                         String storageLocation, int minShelfLifeDays) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.category = category;
        this.unit = unit;
        this.currentQuantity = currentQuantity;
        this.quarantineQuantity = quarantineQuantity;
        this.minimumStockLevel = minimumStockLevel;
        this.storageLocation = storageLocation;
        this.minShelfLifeDays = minShelfLifeDays;
        this.lots = new ArrayList<MaterialLot>();
    }

    public boolean isLowStock() {
        return currentQuantity < minimumStockLevel;
    }

    public void recalculateTotalsFromLots() {
        double avail = 0.0;
        double quar = 0.0;
        for (int i = 0; i < lots.size(); i++) {
            MaterialLot lot = lots.get(i);
            avail += lot.getAvailableQuantity();
            quar += lot.getQuarantinedQuantity();
        }
        this.currentQuantity = avail;
        this.quarantineQuantity = quar;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public double getCurrentQuantity() {
        return currentQuantity;
    }

    public void setCurrentQuantity(double currentQuantity) {
        this.currentQuantity = currentQuantity;
    }

    public double getQuarantineQuantity() {
        return quarantineQuantity;
    }

    public void setQuarantineQuantity(double quarantineQuantity) {
        this.quarantineQuantity = quarantineQuantity;
    }

    public double getMinimumStockLevel() {
        return minimumStockLevel;
    }

    public void setMinimumStockLevel(double minimumStockLevel) {
        this.minimumStockLevel = minimumStockLevel;
    }

    public String getStorageLocation() {
        return storageLocation;
    }

    public void setStorageLocation(String storageLocation) {
        this.storageLocation = storageLocation;
    }

    public int getMinShelfLifeDays() {
        return minShelfLifeDays;
    }

    public void setMinShelfLifeDays(int minShelfLifeDays) {
        this.minShelfLifeDays = minShelfLifeDays;
    }

    public ArrayList<MaterialLot> getLots() {
        if (lots == null) {
            lots = new ArrayList<MaterialLot>();
        }
        return lots;
    }

    public void setLots(ArrayList<MaterialLot> lots) {
        this.lots = lots;
    }

    @Override
    public String toString() {
        return itemId + " - " + itemName + " (" + unit + ")";
    }
}
