package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * KpiRow model for Goal 8 Plant Efficiency TableView.
 */
public class KpiRow implements Serializable {
    private static final long serialVersionUID = 1L;

    private String kpi;
    private String current;
    private String previous;
    private String change;
    private String status; // "Good", "Warning", "Critical"

    public KpiRow() {
    }

    public KpiRow(String kpi, String current, String previous, String change, String status) {
        this.kpi = kpi;
        this.current = current;
        this.previous = previous;
        this.change = change;
        this.status = status;
    }

    public String getKpi() {
        return kpi;
    }

    public void setKpi(String kpi) {
        this.kpi = kpi;
    }

    public String getCurrent() {
        return current;
    }

    public void setCurrent(String current) {
        this.current = current;
    }

    public String getPrevious() {
        return previous;
    }

    public void setPrevious(String previous) {
        this.previous = previous;
    }

    public String getChange() {
        return change;
    }

    public void setChange(String change) {
        this.change = change;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return kpi + ": " + current + " (" + status + ")";
    }
}
