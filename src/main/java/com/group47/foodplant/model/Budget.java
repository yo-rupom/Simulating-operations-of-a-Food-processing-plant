package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * Budget allocation in budget.bin.
 */
public class Budget implements Serializable {
    private static final long serialVersionUID = 1L;

    private String month;       // e.g. "November 2026"
    private double allocated;
    private double reserved;

    public Budget() {
    }

    public Budget(String month, double allocated, double reserved) {
        this.month = month;
        this.allocated = allocated;
        this.reserved = reserved;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public double getAllocated() {
        return allocated;
    }

    public void setAllocated(double allocated) {
        this.allocated = allocated;
    }

    public double getReserved() {
        return reserved;
    }

    public void setReserved(double reserved) {
        this.reserved = reserved;
    }

    public double getAvailable() {
        return allocated - reserved;
    }

    @Override
    public String toString() {
        return month + ": Allocated=" + allocated + ", Reserved=" + reserved + ", Available=" + getAvailable();
    }
}
