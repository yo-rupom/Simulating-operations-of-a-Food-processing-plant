package com.pranfoods.plant.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Low-stock alert entry stored in low_stock.bin for Supply Chain & Inventory Officer.
 */
public class LowStockItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String itemId;
    private String itemName;
    private String source; // Spare Part, PPE
    private int currentQuantity;
    private int minimumLevel;
    private LocalDate flaggedDate;

    public LowStockItem(String itemId, String itemName, String source,
                        int currentQuantity, int minimumLevel, LocalDate flaggedDate) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.source = source;
        this.currentQuantity = currentQuantity;
        this.minimumLevel = minimumLevel;
        this.flaggedDate = flaggedDate;
    }

    public String getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public String getSource() {
        return source;
    }

    public int getCurrentQuantity() {
        return currentQuantity;
    }

    public void setCurrentQuantity(int currentQuantity) {
        this.currentQuantity = currentQuantity;
    }

    public int getMinimumLevel() {
        return minimumLevel;
    }

    public void setMinimumLevel(int minimumLevel) {
        this.minimumLevel = minimumLevel;
    }

    public LocalDate getFlaggedDate() {
        return flaggedDate;
    }

    public void setFlaggedDate(LocalDate flaggedDate) {
        this.flaggedDate = flaggedDate;
    }
}
