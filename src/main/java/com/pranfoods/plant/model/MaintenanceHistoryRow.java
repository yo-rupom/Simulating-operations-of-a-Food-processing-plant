package com.pranfoods.plant.model;

import java.time.LocalDate;

/**
 * Display row model for Maintenance History TableView (User 7, Goal 8).
 */
public class MaintenanceHistoryRow {

    private LocalDate date;
    private LocalDate reportedDate;
    private String machineId;
    private String machineName;
    private String type; // Repair or Scheduled
    private String activity;
    private String repairPerformed;
    private String partsUsed;
    private double cost;
    private String technician;
    private boolean hasParts;
    private String fullDetails;

    public MaintenanceHistoryRow(LocalDate date, LocalDate reportedDate, String machineId,
                                 String machineName, String type, String activity,
                                 String repairPerformed, String partsUsed, double cost,
                                 String technician, boolean hasParts, String fullDetails) {
        this.date = date;
        this.reportedDate = reportedDate;
        this.machineId = machineId;
        this.machineName = machineName;
        this.type = type;
        this.activity = activity;
        this.repairPerformed = repairPerformed;
        this.partsUsed = partsUsed;
        this.cost = cost;
        this.technician = technician;
        this.hasParts = hasParts;
        this.fullDetails = fullDetails;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalDate getReportedDate() {
        return reportedDate;
    }

    public String getMachineId() {
        return machineId;
    }

    public String getMachineName() {
        return machineName;
    }

    public String getType() {
        return type;
    }

    public String getActivity() {
        return activity;
    }

    public String getRepairPerformed() {
        return repairPerformed;
    }

    public String getPartsUsed() {
        return partsUsed;
    }

    public double getCost() {
        return cost;
    }

    public String getTechnician() {
        return technician;
    }

    public boolean isHasParts() {
        return hasParts;
    }

    public String getFullDetails() {
        return fullDetails;
    }
}
