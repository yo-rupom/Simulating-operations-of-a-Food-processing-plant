package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * BatchInspection recorded by QC Officer (batch_inspections.bin).
 */
public class BatchInspection implements Serializable {
    private static final long serialVersionUID = 1L;

    private String inspectionId;
    private String batchId;
    private String type; // "In-process inspection" or "Final inspection"
    private int sampleSize;
    private String checklistSummary;
    private int defectCount;
    private double defectRate;
    private String verdict; // "Within limit" or "Exceeds limit"
    private String officerId;
    private String timestamp;

    public BatchInspection() {
    }

    public BatchInspection(String inspectionId, String batchId, String type, int sampleSize, String checklistSummary, int defectCount, double defectRate, String verdict, String officerId, String timestamp) {
        this.inspectionId = inspectionId;
        this.batchId = batchId;
        this.type = type;
        this.sampleSize = sampleSize;
        this.checklistSummary = checklistSummary;
        this.defectCount = defectCount;
        this.defectRate = defectRate;
        this.verdict = verdict;
        this.officerId = officerId;
        this.timestamp = timestamp;
    }

    public String getInspectionId() {
        return inspectionId;
    }

    public void setInspectionId(String inspectionId) {
        this.inspectionId = inspectionId;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getSampleSize() {
        return sampleSize;
    }

    public void setSampleSize(int sampleSize) {
        this.sampleSize = sampleSize;
    }

    public String getChecklistSummary() {
        return checklistSummary;
    }

    public void setChecklistSummary(String checklistSummary) {
        this.checklistSummary = checklistSummary;
    }

    public int getDefectCount() {
        return defectCount;
    }

    public void setDefectCount(int defectCount) {
        this.defectCount = defectCount;
    }

    public double getDefectRate() {
        return defectRate;
    }

    public void setDefectRate(double defectRate) {
        this.defectRate = defectRate;
    }

    public String getVerdict() {
        return verdict;
    }

    public void setVerdict(String verdict) {
        this.verdict = verdict;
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
        return inspectionId + " - Batch " + batchId + " (" + verdict + ")";
    }
}
