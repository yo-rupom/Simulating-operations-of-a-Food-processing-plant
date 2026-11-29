package com.example.dummytest1.ashfak.supplychain;

import java.io.Serializable;

/**
 * Warehouse storage zone with capacity and storage type.
 */
public class WarehouseLocation implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private String storageType;
    private int capacity;
    private int occupiedQuantity;

    public WarehouseLocation(String name, String storageType, int capacity, int occupiedQuantity) {
        this.name = name;
        this.storageType = storageType;
        this.capacity = capacity;
        this.occupiedQuantity = occupiedQuantity;
    }

    public int getAvailableCapacity() {
        return capacity - occupiedQuantity;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStorageType() {
        return storageType;
    }

    public void setStorageType(String storageType) {
        this.storageType = storageType;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getOccupiedQuantity() {
        return occupiedQuantity;
    }

    public void setOccupiedQuantity(int occupiedQuantity) {
        this.occupiedQuantity = occupiedQuantity;
    }

    @Override
    public String toString() {
        return name + " (" + storageType + ", Free: " + getAvailableCapacity() + ")";
    }
}
