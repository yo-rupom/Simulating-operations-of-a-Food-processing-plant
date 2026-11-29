package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * QualityAmendment added to an existing quality record without changing original (Goal-8).
 */
public class QualityAmendment implements Serializable {
    private static final long serialVersionUID = 1L;

    private String recordId;
    private String recordType;
    private String reason;
    private String amendedAt;
    private String officerId;
    private String amendmentNote;

    public QualityAmendment() {
    }

    public QualityAmendment(String recordId, String recordType, String reason, String amendedAt, String officerId, String amendmentNote) {
        this.recordId = recordId;
        this.recordType = recordType;
        this.reason = reason;
        this.amendedAt = amendedAt;
        this.officerId = officerId;
        this.amendmentNote = amendmentNote;
    }

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    public String getRecordType() {
        return recordType;
    }

    public void setRecordType(String recordType) {
        this.recordType = recordType;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getAmendedAt() {
        return amendedAt;
    }

    public void setAmendedAt(String amendedAt) {
        this.amendedAt = amendedAt;
    }

    public String getOfficerId() {
        return officerId;
    }

    public void setOfficerId(String officerId) {
        this.officerId = officerId;
    }

    public String getAmendmentNote() {
        return amendmentNote;
    }

    public void setAmendmentNote(String amendmentNote) {
        this.amendmentNote = amendmentNote;
    }

    @Override
    public String toString() {
        return "Amendment on " + recordId + " by " + officerId;
    }
}
