package com.example.dummytest1.ashfak.supplychain;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Queue entry created for QC inspection in incomingInspections.bin.
 */
public class IncomingInspection implements Serializable {
    private static final long serialVersionUID = 1L;

    private String grnNumber;
    private String lineId;
    private String materialName;
    private String supplierName;
    private String lotNumber;
    private double quantity;
    private LocalDate receivedDate;
    private String status;

    public IncomingInspection(String grnNumber, String lineId, String materialName,
                              String supplierName, String lotNumber, double quantity,
                              LocalDate receivedDate, String status) {
        this.grnNumber = grnNumber;
        this.lineId = lineId;
        this.materialName = materialName;
        this.supplierName = supplierName;
        this.lotNumber = lotNumber;
        this.quantity = quantity;
        this.receivedDate = receivedDate;
        this.status = status;
    }

    public String getGrnNumber() {
        return grnNumber;
    }

    public void setGrnNumber(String grnNumber) {
        this.grnNumber = grnNumber;
    }

    public String getLineId() {
        return lineId;
    }

    public void setLineId(String lineId) {
        this.lineId = lineId;
    }

    public String getMaterialName() {
        return materialName;
    }

    public void setMaterialName(String materialName) {
        this.materialName = materialName;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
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

    public LocalDate getReceivedDate() {
        return receivedDate;
    }

    public void setReceivedDate(LocalDate receivedDate) {
        this.receivedDate = receivedDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
