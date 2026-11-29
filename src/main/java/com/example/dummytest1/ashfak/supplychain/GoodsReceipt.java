package com.example.dummytest1.ashfak.supplychain;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Goods Receipt Note (GRN) stored in goodsReceipts.bin.
 */
public class GoodsReceipt implements Serializable {
    private static final long serialVersionUID = 1L;

    private String grnNumber;
    private String poNumber;
    private String challanNumber;
    private LocalDate deliveryDate;
    private String receiverName;
    private String recordedBy;
    private ArrayList<GoodsReceiptLine> lines;

    public GoodsReceipt(String grnNumber, String poNumber, String challanNumber,
                        LocalDate deliveryDate, String receiverName, String recordedBy,
                        ArrayList<GoodsReceiptLine> lines) {
        this.grnNumber = grnNumber;
        this.poNumber = poNumber;
        this.challanNumber = challanNumber;
        this.deliveryDate = deliveryDate;
        this.receiverName = receiverName;
        this.recordedBy = recordedBy;
        this.lines = lines;
    }

    public String getGrnNumber() {
        return grnNumber;
    }

    public void setGrnNumber(String grnNumber) {
        this.grnNumber = grnNumber;
    }

    public String getPoNumber() {
        return poNumber;
    }

    public void setPoNumber(String poNumber) {
        this.poNumber = poNumber;
    }

    public String getChallanNumber() {
        return challanNumber;
    }

    public void setChallanNumber(String challanNumber) {
        this.challanNumber = challanNumber;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(String recordedBy) {
        this.recordedBy = recordedBy;
    }

    public ArrayList<GoodsReceiptLine> getLines() {
        return lines;
    }

    public void setLines(ArrayList<GoodsReceiptLine> lines) {
        this.lines = lines;
    }
}
