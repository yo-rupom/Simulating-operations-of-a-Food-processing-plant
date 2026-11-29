package com.example.dummytest1.ashfak.common;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Quality control approval/rejection record saved in qc_records.bin.
 */
public class QcRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String recordId;
    private String batchId;
    private String decision;
    private int approvedQuantity;
    private String officerId;
    private LocalDate recordedDate;
    private String remarks;

    public QcRecord(String recordId, String batchId, String decision, int approvedQuantity,
                    String officerId, LocalDate recordedDate, String remarks) {
        this.recordId = recordId;
        this.batchId = batchId;
        this.decision = decision;
        this.approvedQuantity = approvedQuantity;
        this.officerId = officerId;
        this.recordedDate = recordedDate;
        this.remarks = remarks;
    }

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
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

    public int getApprovedQuantity() {
        return approvedQuantity;
    }

    public void setApprovedQuantity(int approvedQuantity) {
        this.approvedQuantity = approvedQuantity;
    }

    public String getOfficerId() {
        return officerId;
    }

    public void setOfficerId(String officerId) {
        this.officerId = officerId;
    }

    public LocalDate getRecordedDate() {
        return recordedDate;
    }

    public void setRecordedDate(LocalDate recordedDate) {
        this.recordedDate = recordedDate;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
