package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * Machine in machines.bin.
 */
public class Machine implements Serializable {
    private static final long serialVersionUID = 1L;

    private String machineId;
    private String name;
    private String status; // "Available", "Running", "Faulty", "Under Maintenance"
    private String location;
    private String nextMaintenanceDate;
    private double downtimeHours;
    private String downtimeReason;

    public Machine() {
    }

    public Machine(String machineId, String name, String status, String location, String nextMaintenanceDate, double downtimeHours, String downtimeReason) {
        this.machineId = machineId;
        this.name = name;
        this.status = status;
        this.location = location;
        this.nextMaintenanceDate = nextMaintenanceDate;
        this.downtimeHours = downtimeHours;
        this.downtimeReason = downtimeReason;
    }

    public String getMachineId() {
        return machineId;
    }

    public void setMachineId(String machineId) {
        this.machineId = machineId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getNextMaintenanceDate() {
        return nextMaintenanceDate;
    }

    public void setNextMaintenanceDate(String nextMaintenanceDate) {
        this.nextMaintenanceDate = nextMaintenanceDate;
    }

    public double getDowntimeHours() {
        return downtimeHours;
    }

    public void setDowntimeHours(double downtimeHours) {
        this.downtimeHours = downtimeHours;
    }

    public String getDowntimeReason() {
        return downtimeReason;
    }

    public void setDowntimeReason(String downtimeReason) {
        this.downtimeReason = downtimeReason;
    }

    @Override
    public String toString() {
        return name + " (" + machineId + ") - " + status;
    }
}
