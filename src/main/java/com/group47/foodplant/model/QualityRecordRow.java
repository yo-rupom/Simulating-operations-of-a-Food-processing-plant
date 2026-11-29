package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * QualityRecordRow model for Goal 8 Quality Records TableView.
 */
public class QualityRecordRow implements Serializable {
    private static final long serialVersionUID = 1L;

    private String recordId;
    private String item;
    private String date;
    private String result;
    private String officer;
    private String details;

    public QualityRecordRow() {
    }

    public QualityRecordRow(String recordId, String item, String date, String result, String officer, String details) {
        this.recordId = recordId;
        this.item = item;
        this.date = date;
        this.result = result;
        this.officer = officer;
        this.details = details;
    }

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    public String getItem() {
        return item;
    }

    public void setItem(String item) {
        this.item = item;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getOfficer() {
        return officer;
    }

    public void setOfficer(String officer) {
        this.officer = officer;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    @Override
    public String toString() {
        return recordId + " | " + item + " | " + result;
    }
}
