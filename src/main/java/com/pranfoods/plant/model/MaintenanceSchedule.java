package com.pranfoods.plant.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Transaction class storing scheduled preventive/inspection/calibration activities (maintenance_schedule.bin).
 */
public class MaintenanceSchedule implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String scheduleId;
    private String machineId;
    private String maintenanceType; // Preventive, Inspection, Calibration
    private LocalDate scheduleDate;
    private String timeSlot;
    private String notes;
    private String status; // Scheduled, Completed, Cancelled
    private String createdBy;

    private transient String machineNameDisplay;

    public MaintenanceSchedule(String scheduleId, String machineId, String maintenanceType,
                               LocalDate scheduleDate, String timeSlot, String notes,
                               String status, String createdBy) {
        this.scheduleId = scheduleId;
        this.machineId = machineId;
        this.maintenanceType = maintenanceType;
        this.scheduleDate = scheduleDate;
        this.timeSlot = timeSlot;
        this.notes = notes;
        this.status = status;
        this.createdBy = createdBy;
    }

    public String getScheduleId() {
        return scheduleId;
    }

    public String getMachineId() {
        return machineId;
    }

    public void setMachineId(String machineId) {
        this.machineId = machineId;
    }

    public String getMaintenanceType() {
        return maintenanceType;
    }

    public void setMaintenanceType(String maintenanceType) {
        this.maintenanceType = maintenanceType;
    }

    public LocalDate getScheduleDate() {
        return scheduleDate;
    }

    public void setScheduleDate(LocalDate scheduleDate) {
        this.scheduleDate = scheduleDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getMachineNameDisplay() {
        return machineNameDisplay != null ? machineNameDisplay : machineId;
    }

    public void setMachineNameDisplay(String machineNameDisplay) {
        this.machineNameDisplay = machineNameDisplay;
    }
}
