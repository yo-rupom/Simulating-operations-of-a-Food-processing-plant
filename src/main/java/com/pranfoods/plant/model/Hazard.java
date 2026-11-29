package com.pranfoods.plant.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Transaction class representing a reported workplace hazard (hazards.bin).
 */
public class Hazard implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String hazardId;
    private String hazardType;
    private String location;
    private String severity; // Low, Medium, High, Critical
    private String description;
    private String status;   // Open, Under Review, Resolved, Closed
    private LocalDate reportedDate;
    private LocalTime reportedTime;
    private String reportedBy;
    private String actionTaken;
    private String updatedBy;
    private LocalDateTime updatedAt;
    private String linkedInspectionId;

    public Hazard(String hazardId, String hazardType, String location, String severity,
                  String description, String status, LocalDate reportedDate, LocalTime reportedTime,
                  String reportedBy) {
        this.hazardId = hazardId;
        this.hazardType = hazardType;
        this.location = location;
        this.severity = severity;
        this.description = description;
        this.status = status;
        this.reportedDate = reportedDate;
        this.reportedTime = reportedTime;
        this.reportedBy = reportedBy;
        this.actionTaken = "";
    }

    public String getHazardId() {
        return hazardId;
    }

    public String getHazardType() {
        return hazardType;
    }

    public void setHazardType(String hazardType) {
        this.hazardType = hazardType;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getReportedDate() {
        return reportedDate;
    }

    public void setReportedDate(LocalDate reportedDate) {
        this.reportedDate = reportedDate;
    }

    public LocalTime getReportedTime() {
        return reportedTime;
    }

    public void setReportedTime(LocalTime reportedTime) {
        this.reportedTime = reportedTime;
    }

    public String getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(String reportedBy) {
        this.reportedBy = reportedBy;
    }

    public String getActionTaken() {
        return actionTaken;
    }

    public void setActionTaken(String actionTaken) {
        this.actionTaken = actionTaken;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getLinkedInspectionId() {
        return linkedInspectionId;
    }

    public void setLinkedInspectionId(String linkedInspectionId) {
        this.linkedInspectionId = linkedInspectionId;
    }
}
