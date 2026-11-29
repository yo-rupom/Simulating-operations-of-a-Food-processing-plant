package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * Product model.
 */
public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    private String productId;
    private String name;
    private String unit;
    private int maxDailyCapacity;
    private int maxWeeklyCapacity;
    private boolean reprocessable;
    private double acceptableDefectRate; // e.g. 5.0 for 5%

    public Product() {
    }

    public Product(String productId, String name, String unit, int maxDailyCapacity, int maxWeeklyCapacity, boolean reprocessable, double acceptableDefectRate) {
        this.productId = productId;
        this.name = name;
        this.unit = unit;
        this.maxDailyCapacity = maxDailyCapacity;
        this.maxWeeklyCapacity = maxWeeklyCapacity;
        this.reprocessable = reprocessable;
        this.acceptableDefectRate = acceptableDefectRate;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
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

    public int getMaxDailyCapacity() {
        return maxDailyCapacity;
    }

    public void setMaxDailyCapacity(int maxDailyCapacity) {
        this.maxDailyCapacity = maxDailyCapacity;
    }

    public int getMaxWeeklyCapacity() {
        return maxWeeklyCapacity;
    }

    public void setMaxWeeklyCapacity(int maxWeeklyCapacity) {
        this.maxWeeklyCapacity = maxWeeklyCapacity;
    }

    public boolean isReprocessable() {
        return reprocessable;
    }

    public void setReprocessable(boolean reprocessable) {
        this.reprocessable = reprocessable;
    }

    public double getAcceptableDefectRate() {
        return acceptableDefectRate;
    }

    public void setAcceptableDefectRate(double acceptableDefectRate) {
        this.acceptableDefectRate = acceptableDefectRate;
    }

    @Override
    public String toString() {
        return name + " (" + productId + ")";
    }
}
