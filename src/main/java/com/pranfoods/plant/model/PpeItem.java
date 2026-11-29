package com.pranfoods.plant.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Master class representing Personal Protective Equipment (PPE) stock (ppe.bin).
 */
public class PpeItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String itemId;
    private String itemName;
    private String size;
    private int quantity;
    private int minimumLevel;
    private LocalDate lastUpdated;

    public PpeItem(String itemId, String itemName, String size, int quantity,
                   int minimumLevel, LocalDate lastUpdated) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.size = size;
        this.quantity = quantity;
        this.minimumLevel = minimumLevel;
        this.lastUpdated = lastUpdated;
    }

    public String getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getMinimumLevel() {
        return minimumLevel;
    }

    public void setMinimumLevel(int minimumLevel) {
        this.minimumLevel = minimumLevel;
    }

    public LocalDate getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDate lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
