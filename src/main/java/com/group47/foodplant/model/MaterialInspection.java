package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * MaterialInspection recorded by QC Officer (rm_inspections.bin).
 */
public class MaterialInspection implements Serializable {
    private static final long serialVersionUID = 1L;

    private String inspectionId;
    private String grnNo;
    private String lineId;
    private String material;
    private double sampleSize;
    private String checklistSummary; // e.g., "Packaging intact, label correct, expiry valid"
    private String disposition;      // "Pass to testing", "Hold", "Reject"
    private String reason;
    private String remarks;
    private String officerId;
    private String timestamp;

    public MaterialInspection() {
    }

    public MaterialInspection(String inspectionId, String grnNo, String lineId, String material, double sampleSize, String checklistSummary, String disposition, String reason, String remarks, String officerId, String timestamp) {
        this.inspectionId = inspectionId;
        this.grnNo = grnNo;
        this.lineId = lineId;
        this.material = material;
        this.sampleSize = sampleSize;
        this.checklistSummary = checklistSummary;
        this.disposition = disposition;
        this.reason = reason;
        this.remarks = remarks;
        this.officerId = officerId;
        this.timestamp = timestamp;
    }

    public String getInspectionId() {
        return inspectionId;
    }

    public void setInspectionId(String inspectionId) {
        this.inspectionId = inspectionId;
    }

    public String getGrnNo() {
        return grnNo;
    }

    public void setGrnNo(String grnNo) {
        this.grnNo = grnNo;
    }

    public String getLineId() {
        return lineId;
    }

    public void setLineId(String lineId) {
        this.lineId = lineId;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public double getSampleSize() {
        return sampleSize;
    }

    public void setSampleSize(double sampleSize) {
        this.sampleSize = sampleSize;
    }

    public String getChecklistSummary() {
        return checklistSummary;
    }

    public void setChecklistSummary(String checklistSummary) {
        this.checklistSummary = checklistSummary;
    }

    public String getDisposition() {
        return disposition;
    }

    public void setDisposition(String disposition) {
        this.disposition = disposition;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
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

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return inspectionId + " (" + disposition + ")";
    }
}
