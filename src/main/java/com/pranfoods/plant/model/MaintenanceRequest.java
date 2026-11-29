package com.pranfoods.plant.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Transaction class representing a machine maintenance request (maintenance_requests.bin).
 */
public class MaintenanceRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String requestId;
    private String machineId;
    private String problemDescription;
    private String priority; // Low, Medium, High, Critical
    private String status;   // Pending, In Progress, Completed
    private LocalDate reportedDate;
    private String reportedBy;
    private String remarks;
    private LocalDateTime lastUpdated;
    private String timelineNotes;

    // Transient display helper for TableView (loaded from machines.bin)
    private transient String machineNameDisplay;

    public MaintenanceRequest(String requestId, String machineId, String problemDescription,
                              String priority, String status, LocalDate reportedDate,
                              String reportedBy, String remarks) {
        this.requestId = requestId;
        this.machineId = machineId;
        this.problemDescription = problemDescription;
        this.priority = priority;
        this.status = status;
        this.reportedDate = reportedDate;
        this.reportedBy = reportedBy;
        this.remarks = remarks;
        this.lastUpdated = LocalDateTime.now();
        this.timelineNotes = reportedDate + " - Reported (" + status + ") by " + reportedBy;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getMachineId() {
        return machineId;
    }

    public void setMachineId(String machineId) {
        this.machineId = machineId;
    }

    public String getProblemDescription() {
        return problemDescription;
    }

    public void setProblemDescription(String problemDescription) {
        this.problemDescription = problemDescription;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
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

    public String getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(String reportedBy) {
        this.reportedBy = reportedBy;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public String getTimelineNotes() {
        return timelineNotes;
    }

    public void setTimelineNotes(String timelineNotes) {
        this.timelineNotes = timelineNotes;
    }

    public String getMachineNameDisplay() {
        return machineNameDisplay != null ? machineNameDisplay : machineId;
    }

    public void setMachineNameDisplay(String machineNameDisplay) {
        this.machineNameDisplay = machineNameDisplay;
    }

    @Override
    public String toString() {
        return requestId + " [" + machineId + " - " + priority + "]";
    }
}
