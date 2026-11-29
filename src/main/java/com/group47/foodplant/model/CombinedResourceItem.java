package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * CombinedResourceItem for Goal 7 TableView (combining ResourceRequest and PurchaseOrder).
 */
public class CombinedResourceItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private String itemId;
    private String recordType; // "Material", "Maintenance", "Operational", "Purchase Order"
    private double amount;
    private String party;      // requester or supplier
    private String budgetMonth;
    private String status;
    private String justification;

    public CombinedResourceItem() {
    }

    public CombinedResourceItem(String itemId, String recordType, double amount, String party, String budgetMonth, String status, String justification) {
        this.itemId = itemId;
        this.recordType = recordType;
        this.amount = amount;
        this.party = party;
        this.budgetMonth = budgetMonth;
        this.status = status;
        this.justification = justification;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getRecordType() {
        return recordType;
    }

    public void setRecordType(String recordType) {
        this.recordType = recordType;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getParty() {
        return party;
    }

    public void setParty(String party) {
        this.party = party;
    }

    public String getBudgetMonth() {
        return budgetMonth;
    }

    public void setBudgetMonth(String budgetMonth) {
        this.budgetMonth = budgetMonth;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getJustification() {
        return justification;
    }

    public void setJustification(String justification) {
        this.justification = justification;
    }

    @Override
    public String toString() {
        return itemId + " (" + recordType + ", " + amount + " BDT)";
    }
}
