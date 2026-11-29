package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * ReprocessingRequest created by QC Officer (reprocess_requests.bin).
 */
public class ReprocessingRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String requestId;
    private String batchId;
    private String reason;
    private String action; // Re-mix, Re-cook, Re-pack, Re-label, Re-sort
    private String priority; // Normal, Urgent
    private String instructions;
    private String officerId;
    private String status; // "Requested", "In Progress", "Completed"
    private String timestamp;

    public ReprocessingRequest() {
    }

    public ReprocessingRequest(String requestId, String batchId, String reason, String action, String priority, String instructions, String officerId, String status, String timestamp) {
        this.requestId = requestId;
        this.batchId = batchId;
        this.reason = reason;
        this.action = action;
        this.priority = priority;
        this.instructions = instructions;
        this.officerId = officerId;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public String getOfficerId() {
        return officerId;
    }

    public void setOfficerId(String officerId) {
        this.officerId = officerId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return requestId + " - Batch " + batchId + " (" + action + ")";
    }
}
