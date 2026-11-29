package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * BatchQCDecision recorded by QC Officer (qc_records.bin) for approval or rejection.
 */
public class BatchQCDecision implements Serializable {
    private static final long serialVersionUID = 1L;

    private String decisionId;
    private String batchId;
    private String decision; // "Approved" or "Rejected"
    private String reason;   // reason if rejected
    private int quantity;
    private String remarks;
    private String officerId;
    private String decidedAt;

    public BatchQCDecision() {
    }

    public BatchQCDecision(String decisionId, String batchId, String decision, String reason, int quantity, String remarks, String officerId, String decidedAt) {
        this.decisionId = decisionId;
        this.batchId = batchId;
        this.decision = decision;
        this.reason = reason;
        this.quantity = quantity;
        this.remarks = remarks;
        this.officerId = officerId;
        this.decidedAt = decidedAt;
    }

    public String getDecisionId() {
        return decisionId;
    }

    public void setDecisionId(String decisionId) {
        this.decisionId = decisionId;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getOfficerId() {
        return officerId;
    }

    public void setOfficerId(String officerId) {
        this.officerId = officerId;
    }

    public String getDecidedAt() {
        return decidedAt;
    }

    public void setDecidedAt(String decidedAt) {
        this.decidedAt = decidedAt;
    }

    @Override
    public String toString() {
        return decisionId + " - Batch " + batchId + ": " + decision;
    }
}
