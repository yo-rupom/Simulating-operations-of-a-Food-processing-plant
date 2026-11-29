package com.pranfoods.plant.model;

import java.io.Serializable;

/**
 * Represents a spare part and quantity used inside a RepairRecord (Composition).
 */
public class PartUsage implements Serializable {
    private static final long serialVersionUID = 1L;

    private String partId;
    private String partName;
    private int quantityUsed;

    public PartUsage(String partId, String partName, int quantityUsed) {
        this.partId = partId;
        this.partName = partName;
        this.quantityUsed = quantityUsed;
    }

    public String getPartId() {
        return partId;
    }

    public void setPartId(String partId) {
        this.partId = partId;
    }

    public String getPartName() {
        return partName;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    public int getQuantityUsed() {
        return quantityUsed;
    }

    public void setQuantityUsed(int quantityUsed) {
        this.quantityUsed = quantityUsed;
    }

    @Override
    public String toString() {
        return partName + " x" + quantityUsed;
    }
}
