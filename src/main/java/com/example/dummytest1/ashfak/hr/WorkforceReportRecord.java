package com.example.dummytest1.ashfak.hr;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Generated workforce report history metadata stored in reports.bin.
 */
public class WorkforceReportRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String reportId;
    private String reportType;
    private String department;
    private LocalDate fromDate;
    private LocalDate toDate;
    private boolean includeInactive;
    private String generatedBy;
    private LocalDate generatedDate;
    private String summaryText;

    public WorkforceReportRecord(String reportId, String reportType, String department,
                                 LocalDate fromDate, LocalDate toDate, boolean includeInactive,
                                 String generatedBy, LocalDate generatedDate, String summaryText) {
        this.reportId = reportId;
        this.reportType = reportType;
        this.department = department;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.includeInactive = includeInactive;
        this.generatedBy = generatedBy;
        this.generatedDate = generatedDate;
        this.summaryText = summaryText;
    }

    public String getReportId() {
        return reportId;
    }

    public void setReportId(String reportId) {
        this.reportId = reportId;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDate fromDate) {
        this.fromDate = fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }

    public void setToDate(LocalDate toDate) {
        this.toDate = toDate;
    }

    public boolean isIncludeInactive() {
        return includeInactive;
    }

    public void setIncludeInactive(boolean includeInactive) {
        this.includeInactive = includeInactive;
    }

    public String getGeneratedBy() {
        return generatedBy;
    }

    public void setGeneratedBy(String generatedBy) {
        this.generatedBy = generatedBy;
    }

    public LocalDate getGeneratedDate() {
        return generatedDate;
    }

    public void setGeneratedDate(LocalDate generatedDate) {
        this.generatedDate = generatedDate;
    }

    public String getSummaryText() {
        return summaryText;
    }

    public void setSummaryText(String summaryText) {
        this.summaryText = summaryText;
    }
}
