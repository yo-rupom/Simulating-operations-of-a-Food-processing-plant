package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * MaterialTest recorded by QC Officer (rm_tests.bin).
 */
public class MaterialTest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String testId;
    private String grnNo;
    private String lineId;
    private String testDate;
    private double moisturePercent;
    private double foreignMatterPercent;
    private double phValue;
    private String verdict; // "Pass" or "Fail"
    private String officerId;
    private String timestamp;
    private int retestNo;

    public MaterialTest() {
    }

    public MaterialTest(String testId, String grnNo, String lineId, String testDate, double moisturePercent, double foreignMatterPercent, double phValue, String verdict, String officerId, String timestamp, int retestNo) {
        this.testId = testId;
        this.grnNo = grnNo;
        this.lineId = lineId;
        this.testDate = testDate;
        this.moisturePercent = moisturePercent;
        this.foreignMatterPercent = foreignMatterPercent;
        this.phValue = phValue;
        this.verdict = verdict;
        this.officerId = officerId;
        this.timestamp = timestamp;
        this.retestNo = retestNo;
    }

    public String getTestId() {
        return testId;
    }

    public void setTestId(String testId) {
        this.testId = testId;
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

    public String getTestDate() {
        return testDate;
    }

    public void setTestDate(String testDate) {
        this.testDate = testDate;
    }

    public double getMoisturePercent() {
        return moisturePercent;
    }

    public void setMoisturePercent(double moisturePercent) {
        this.moisturePercent = moisturePercent;
    }

    public double getForeignMatterPercent() {
        return foreignMatterPercent;
    }

    public void setForeignMatterPercent(double foreignMatterPercent) {
        this.foreignMatterPercent = foreignMatterPercent;
    }

    public double getPhValue() {
        return phValue;
    }

    public void setPhValue(double phValue) {
        this.phValue = phValue;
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

    public int getRetestNo() {
        return retestNo;
    }

    public void setRetestNo(int retestNo) {
        this.retestNo = retestNo;
    }

    @Override
    public String toString() {
        return testId + " (" + verdict + ")";
    }
}
