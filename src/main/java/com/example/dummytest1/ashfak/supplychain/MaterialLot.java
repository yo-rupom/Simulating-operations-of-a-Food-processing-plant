package com.example.dummytest1.ashfak.supplychain;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a specific lot of a raw material with its expiry date and stock quantities.
 */
public class MaterialLot implements Serializable {
    private static final long serialVersionUID = 1L;

    private String lotNumber;
    private LocalDate expiryDate;
    private double availableQuantity;
    private double quarantinedQuantity;

    public MaterialLot(String lotNumber, LocalDate expiryDate, double availableQuantity, double quarantinedQuantity) {
        this.lotNumber = lotNumber;
        this.expiryDate = expiryDate;
        this.availableQuantity = availableQuantity;
        this.quarantinedQuantity = quarantinedQuantity;
    }

    public String getLotNumber() {
        return lotNumber;
    }

    public void setLotNumber(String lotNumber) {
        this.lotNumber = lotNumber;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public double getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(double availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public double getQuarantinedQuantity() {
        return quarantinedQuantity;
    }

    public void setQuarantinedQuantity(double quarantinedQuantity) {
        this.quarantinedQuantity = quarantinedQuantity;
    }
}
