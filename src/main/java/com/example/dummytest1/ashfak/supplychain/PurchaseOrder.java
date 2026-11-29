package com.example.dummytest1.ashfak.supplychain;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

/**
 * Purchase order saved in purchaseOrders.bin.
 */
public class PurchaseOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    private String poNumber;
    private String supplierId;
    private String supplierName;
    private LocalDate orderDate;
    private LocalDate expectedDeliveryDate;
    private String paymentTerms;
    private String notes;
    private String status;
    private double subtotal;
    private double vatAmount;
    private double grandTotal;
    private String createdBy;
    private ArrayList<PurchaseOrderLine> lines;
    private String revisionNote;

    public PurchaseOrder(String poNumber, String supplierId, String supplierName, LocalDate orderDate,
                         LocalDate expectedDeliveryDate, String paymentTerms, String notes,
                         String status, double subtotal, double vatAmount, double grandTotal,
                         String createdBy, ArrayList<PurchaseOrderLine> lines) {
        this.poNumber = poNumber;
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.orderDate = orderDate;
        this.expectedDeliveryDate = expectedDeliveryDate;
        this.paymentTerms = paymentTerms;
        this.notes = notes;
        this.status = status;
        this.subtotal = subtotal;
        this.vatAmount = vatAmount;
        this.grandTotal = grandTotal;
        this.createdBy = createdBy;
        this.lines = lines;
        this.revisionNote = "";
    }

    public long getDaysLeft() {
        if (expectedDeliveryDate == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), expectedDeliveryDate);
    }

    public double getReceivedPercent() {
        if (lines == null || lines.isEmpty()) {
            return 0.0;
        }
        double ordered = 0.0;
        double received = 0.0;
        for (int i = 0; i < lines.size(); i++) {
            PurchaseOrderLine line = lines.get(i);
            ordered += line.getOrderedQuantity();
            received += line.getReceivedQuantity();
        }
        if (ordered <= 0) {
            return 0.0;
        }
        return Math.round((received / ordered) * 1000.0) / 10.0;
    }

    public String getPoNumber() {
        return poNumber;
    }

    public void setPoNumber(String poNumber) {
        this.poNumber = poNumber;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(String supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public LocalDate getExpectedDeliveryDate() {
        return expectedDeliveryDate;
    }

    public void setExpectedDeliveryDate(LocalDate expectedDeliveryDate) {
        this.expectedDeliveryDate = expectedDeliveryDate;
    }

    public String getPaymentTerms() {
        return paymentTerms;
    }

    public void setPaymentTerms(String paymentTerms) {
        this.paymentTerms = paymentTerms;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getVatAmount() {
        return vatAmount;
    }

    public void setVatAmount(double vatAmount) {
        this.vatAmount = vatAmount;
    }

    public double getGrandTotal() {
        return grandTotal;
    }

    public void setGrandTotal(double grandTotal) {
        this.grandTotal = grandTotal;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public ArrayList<PurchaseOrderLine> getLines() {
        return lines;
    }

    public void setLines(ArrayList<PurchaseOrderLine> lines) {
        this.lines = lines;
    }

    public String getRevisionNote() {
        return revisionNote;
    }

    public void setRevisionNote(String revisionNote) {
        this.revisionNote = revisionNote;
    }

    @Override
    public String toString() {
        return poNumber + " - " + supplierName + " (" + status + ")";
    }
}
