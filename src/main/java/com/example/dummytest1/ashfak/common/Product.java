package com.example.dummytest1.ashfak.common;

import java.io.Serializable;

/**
 * Represents a finished food product manufactured by the plant.
 */
public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String unit;
    private int shelfLifeDays;
    private String requiredStorageType;

    public Product(String id, String name, String unit, int shelfLifeDays, String requiredStorageType) {
        this.id = id;
        this.name = name;
        this.unit = unit;
        this.shelfLifeDays = shelfLifeDays;
        this.requiredStorageType = requiredStorageType;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public int getShelfLifeDays() {
        return shelfLifeDays;
    }

    public void setShelfLifeDays(int shelfLifeDays) {
        this.shelfLifeDays = shelfLifeDays;
    }

    public String getRequiredStorageType() {
        return requiredStorageType;
    }

    public void setRequiredStorageType(String requiredStorageType) {
        this.requiredStorageType = requiredStorageType;
    }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}
