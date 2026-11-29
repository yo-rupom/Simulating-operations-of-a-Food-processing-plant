package com.pranfoods.plant.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Master class representing a maintenance spare part in spare_parts.bin.
 */
public class SparePart implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String partId;
    private String partName;
    private String compatibleMachineId;
    private int quantity;
    private int reorderLevel;
    private double unitCost;
    private LocalDate lastUpdated;

    public SparePart(String partId, String partName, String compatibleMachineId,
                     int quantity, int reorderLevel, double unitCost, LocalDate lastUpdated) {
        this.partId = partId;
        this.partName = partName;
        this.compatibleMachineId = compatibleMachineId;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
        this.unitCost = unitCost;
        this.lastUpdated = lastUpdated;
    }

    public String getPartId() {
        return partId;
    }

    public String getPartName() {
        return partName;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    public String getCompatibleMachineId() {
        return compatibleMachineId;
    }

    public void setCompatibleMachineId(String compatibleMachineId) {
        this.compatibleMachineId = compatibleMachineId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public double getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(double unitCost) {
        this.unitCost = unitCost;
    }

    public LocalDate getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDate lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    @Override
    public String toString() {
        return partId + " - " + partName + " (Avail: " + quantity + ")";
    }
}
