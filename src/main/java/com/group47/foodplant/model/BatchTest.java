package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * BatchTest recorded by QC Officer (quality_tests.bin).
 */
public class BatchTest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String testId;
    private String batchId;
    private int sampleCount;
    private double meanWeight;
    private double ph;
    private double moisture;
    private int appearanceScore; // 1 to 5
    private String verdict;       // "Pass" or "Fail"
    private String officerId;
    private String timestamp;
    private String remarks;

    public BatchTest() {
    }

    public BatchTest(String testId, String batchId, int sampleCount, double meanWeight, double ph, double moisture, int appearanceScore, String verdict, String officerId, String timestamp, String remarks) {
        this.testId = testId;
        this.batchId = batchId;
        this.sampleCount = sampleCount;
        this.meanWeight = meanWeight;
        this.ph = ph;
        this.moisture = moisture;
        this.appearanceScore = appearanceScore;
        this.verdict = verdict;
        this.officerId = officerId;
        this.timestamp = timestamp;
        this.remarks = remarks;
    }

    public String getTestId() {
        return testId;
    }

    public void setTestId(String testId) {
        this.testId = testId;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public int getSampleCount() {
        return sampleCount;
    }

    public void setSampleCount(int sampleCount) {
        this.sampleCount = sampleCount;
    }

    public double getMeanWeight() {
        return meanWeight;
    }

    public void setMeanWeight(double meanWeight) {
        this.meanWeight = meanWeight;
    }

    public double getPh() {
        return ph;
    }

    public void setPh(double ph) {
        this.ph = ph;
    }

    public double getMoisture() {
        return moisture;
    }

    public void setMoisture(double moisture) {
        this.moisture = moisture;
    }

    public int getAppearanceScore() {
        return appearanceScore;
    }

    public void setAppearanceScore(int appearanceScore) {
        this.appearanceScore = appearanceScore;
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

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    @Override
    public String toString() {
        return testId + " - Batch " + batchId + " (" + verdict + ")";
    }
}
