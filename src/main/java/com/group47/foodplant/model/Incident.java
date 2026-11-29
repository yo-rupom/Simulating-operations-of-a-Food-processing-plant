package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * Incident representing plant incidents in incidents.bin.
 * Reviewed by Plant Manager (Goal 6).
 */
public class Incident implements Serializable {
    private static final long serialVersionUID = 1L;

    private String incidentId;
    private String category;    // "Production", "Safety", "Machinery"
    private String description;
    private String status;      // "Open", "Under Review", "Reviewed", "Under Investigation", "Escalated", "Closed"
    private String severity;    // "Low", "Medium", "High", "Critical"
    private String occurredAt;  // date string
    private String reporter;
    private String location;
    private String linkedEntity; // machine ID or batch ID
    private String managerDecision;
    private String managerComments;
    private String reviewedAt;
    private String reviewedBy;

    public Incident() {
    }

    public Incident(String incidentId, String category, String description, String status, String severity, String occurredAt, String reporter, String location, String linkedEntity) {
        this.incidentId = incidentId;
        this.category = category;
        this.description = description;
        this.status = status;
        this.severity = severity;
        this.occurredAt = occurredAt;
        this.reporter = reporter;
        this.location = location;
        this.linkedEntity = linkedEntity;
        this.managerDecision = "";
        this.managerComments = "";
        this.reviewedAt = "";
        this.reviewedBy = "";
    }

    public String getIncidentId() {
        return incidentId;
    }

    public void setIncidentId(String incidentId) {
        this.incidentId = incidentId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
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

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(String occurredAt) {
        this.occurredAt = occurredAt;
    }

    public String getReporter() {
        return reporter;
    }

    public void setReporter(String reporter) {
        this.reporter = reporter;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getLinkedEntity() {
        return linkedEntity;
    }

    public void setLinkedEntity(String linkedEntity) {
        this.linkedEntity = linkedEntity;
    }

    public String getManagerDecision() {
        return managerDecision;
    }

    public void setManagerDecision(String managerDecision) {
        this.managerDecision = managerDecision;
    }

    public String getManagerComments() {
        return managerComments;
    }

    public void setManagerComments(String managerComments) {
        this.managerComments = managerComments;
    }

    public String getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(String reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    @Override
    public String toString() {
        return incidentId + " [" + severity + "] " + category + " - " + status;
    }
}
