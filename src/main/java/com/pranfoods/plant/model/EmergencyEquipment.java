package com.pranfoods.plant.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Master class representing plant emergency equipment (emergency_equipment.bin).
 */
public class EmergencyEquipment implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String equipmentId;
    private String equipmentName;
    private String location;
    private LocalDate expiryDate;
    private LocalDate lastCheckedDate;
    private String status; // OK, Needs Repair, Expired
    private String remark;
    private String checkedBy;

    public EmergencyEquipment(String equipmentId, String equipmentName, String location,
                              LocalDate expiryDate, LocalDate lastCheckedDate, String status,
                              String remark, String checkedBy) {
        this.equipmentId = equipmentId;
        this.equipmentName = equipmentName;
        this.location = location;
        this.expiryDate = expiryDate;
        this.lastCheckedDate = lastCheckedDate;
        this.status = status;
        this.remark = remark;
        this.checkedBy = checkedBy;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public void setEquipmentName(String equipmentName) {
        this.equipmentName = equipmentName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public LocalDate getLastCheckedDate() {
        return lastCheckedDate;
    }

    public void setLastCheckedDate(LocalDate lastCheckedDate) {
        this.lastCheckedDate = lastCheckedDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getCheckedBy() {
        return checkedBy;
    }

    public void setCheckedBy(String checkedBy) {
        this.checkedBy = checkedBy;
    }
}
