package com.example.dummytest1.ashfak.supplychain;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Finished goods inventory entry stored in finishedGoods.bin.
 */
public class FinishedGoodsItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String batchId;
    private String productId;
    private String productName;
    private int quantity;
    private LocalDate manufacturedDate;
    private LocalDate expiryDate;
    private String warehouseLocation;
    private String storageType;
    private String remarks;
    private LocalDate receivedDate;

    public FinishedGoodsItem(String id, String batchId, String productId, String productName,
                             int quantity, LocalDate manufacturedDate, LocalDate expiryDate,
                             String warehouseLocation, String storageType, String remarks,
                             LocalDate receivedDate) {
        this.id = id;
        this.batchId = batchId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.manufacturedDate = manufacturedDate;
        this.expiryDate = expiryDate;
        this.warehouseLocation = warehouseLocation;
        this.storageType = storageType;
        this.remarks = remarks;
        this.receivedDate = receivedDate;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDate getManufacturedDate() {
        return manufacturedDate;
    }

    public void setManufacturedDate(LocalDate manufacturedDate) {
        this.manufacturedDate = manufacturedDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getWarehouseLocation() {
        return warehouseLocation;
    }

    public void setWarehouseLocation(String warehouseLocation) {
        this.warehouseLocation = warehouseLocation;
    }

    public String getStorageType() {
        return storageType;
    }

    public void setStorageType(String storageType) {
        this.storageType = storageType;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDate getReceivedDate() {
        return receivedDate;
    }

    public void setReceivedDate(LocalDate receivedDate) {
        this.receivedDate = receivedDate;
    }
}
