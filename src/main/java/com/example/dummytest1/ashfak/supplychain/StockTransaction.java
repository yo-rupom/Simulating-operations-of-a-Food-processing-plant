package com.example.dummytest1.ashfak.supplychain;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Stock movement audit entry stored in stockTransactions.bin.
 */
public class StockTransaction implements Serializable {
    private static final long serialVersionUID = 1L;

    private String transactionId;
    private String type;
    private String itemId;
    private String itemName;
    private String lotNumber;
    private double quantity;
    private String referenceId;
    private LocalDate recordedDate;
    private String recordedBy;

    public StockTransaction(String transactionId, String type, String itemId, String itemName,
                            String lotNumber, double quantity, String referenceId,
                            LocalDate recordedDate, String recordedBy) {
        this.transactionId = transactionId;
        this.type = type;
        this.itemId = itemId;
        this.itemName = itemName;
        this.lotNumber = lotNumber;
        this.quantity = quantity;
        this.referenceId = referenceId;
        this.recordedDate = recordedDate;
        this.recordedBy = recordedBy;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public String getLotNumber() {
        return lotNumber;
    }

    public void setLotNumber(String lotNumber) {
        this.lotNumber = lotNumber;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public LocalDate getRecordedDate() {
        return recordedDate;
    }

    public void setRecordedDate(LocalDate recordedDate) {
        this.recordedDate = recordedDate;
    }

    public String getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(String recordedBy) {
        this.recordedBy = recordedBy;
    }
}
