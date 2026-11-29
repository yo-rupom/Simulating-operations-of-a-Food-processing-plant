package com.pranfoods.plant.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Transaction class representing a safety incident involving an employee (incidents.bin).
 * Shared with Plant Manager (User-1, Goal-6).
 */
public class SafetyIncident implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String incidentId;
    private String type;         // "Safety"
    private String incidentType; // Injury, Near Miss, Property Damage, Fire
    private String employeeId;
    private String employeeName;
    private String section;
    private String location;
    private LocalDate incidentDate;
    private String incidentTime;
    private String severity;     // Low, Medium, High, Critical
    private boolean medicalAttention;
    private String description;
    private String actionTaken;
    private String reportedBy;
    private String status;       // Open, Under Investigation, Reviewed, Escalated, Closed

    public SafetyIncident(String incidentId, String incidentType, String employeeId,
                          String employeeName, String section, String location,
                          LocalDate incidentDate, String incidentTime, String severity,
                          boolean medicalAttention, String description, String actionTaken,
                          String reportedBy) {
        this.incidentId = incidentId;
        this.type = "Safety";
        this.incidentType = incidentType;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.section = section;
        this.location = location;
        this.incidentDate = incidentDate;
        this.incidentTime = incidentTime;
        this.severity = severity;
        this.medicalAttention = medicalAttention;
        this.description = description;
        this.actionTaken = actionTaken;
        this.reportedBy = reportedBy;
        this.status = "Open";
    }

    public String getIncidentId() {
        return incidentId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getIncidentType() {
        return incidentType;
    }

    public void setIncidentType(String incidentType) {
        this.incidentType = incidentType;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDate getIncidentDate() {
        return incidentDate;
    }

    public void setIncidentDate(LocalDate incidentDate) {
        this.incidentDate = incidentDate;
    }

    public String getIncidentTime() {
        return incidentTime;
    }

    public void setIncidentTime(String incidentTime) {
        this.incidentTime = incidentTime;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public boolean isMedicalAttention() {
        return medicalAttention;
    }

    public void setMedicalAttention(boolean medicalAttention) {
        this.medicalAttention = medicalAttention;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getActionTaken() {
        return actionTaken;
    }

    public void setActionTaken(String actionTaken) {
        this.actionTaken = actionTaken;
    }

    public String getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(String reportedBy) {
        this.reportedBy = reportedBy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
