package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * PlantReport snapshot stored in reports.bin (Plant Manager Goal 5).
 */
public class PlantReport implements Serializable {
    private static final long serialVersionUID = 1L;

    private String title;
    private String type;         // "Production", "Inventory", "Quality", "Maintenance", "Safety"
    private String period;       // "November 2026", etc.
    private String generatedAt;  // date string
    private String summaryText;
    private int totalRecords;
    private int exceptionRecords;

    public PlantReport() {
    }

    public PlantReport(String title, String type, String period, String generatedAt, String summaryText, int totalRecords, int exceptionRecords) {
        this.title = title;
        this.type = type;
        this.period = period;
        this.generatedAt = generatedAt;
        this.summaryText = summaryText;
        this.totalRecords = totalRecords;
        this.exceptionRecords = exceptionRecords;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public String getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(String generatedAt) {
        this.generatedAt = generatedAt;
    }

    public String getSummaryText() {
        return summaryText;
    }

    public void setSummaryText(String summaryText) {
        this.summaryText = summaryText;
    }

    public int getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(int totalRecords) {
        this.totalRecords = totalRecords;
    }

    public int getExceptionRecords() {
        return exceptionRecords;
    }

    public void setExceptionRecords(int exceptionRecords) {
        this.exceptionRecords = exceptionRecords;
    }

    @Override
    public String toString() {
        return title + " [" + type + ", " + period + "]";
    }
}
