package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * ReportRow model for Goal 5 Plant Reports TableView.
 */
public class ReportRow implements Serializable {
    private static final long serialVersionUID = 1L;

    private String identifier;
    private String category;
    private String quantityOrMetric;
    private String statusOrRemark;

    public ReportRow() {
    }

    public ReportRow(String identifier, String category, String quantityOrMetric, String statusOrRemark) {
        this.identifier = identifier;
        this.category = category;
        this.quantityOrMetric = quantityOrMetric;
        this.statusOrRemark = statusOrRemark;
    }

    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getQuantityOrMetric() {
        return quantityOrMetric;
    }

    public void setQuantityOrMetric(String quantityOrMetric) {
        this.quantityOrMetric = quantityOrMetric;
    }

    public String getStatusOrRemark() {
        return statusOrRemark;
    }

    public void setStatusOrRemark(String statusOrRemark) {
        this.statusOrRemark = statusOrRemark;
    }

    @Override
    public String toString() {
        return identifier + " | " + category + " | " + quantityOrMetric + " | " + statusOrRemark;
    }
}
