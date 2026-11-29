package com.pranfoods.plant.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Replacement entry for expired emergency equipment (replacement_list.bin).
 */
public class ReplacementItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String equipmentId;
    private String equipmentName;
    private String location;
    private LocalDate expiryDate;
    private LocalDate flaggedDate;
    private String status;

    public ReplacementItem(String equipmentId, String equipmentName, String location,
                           LocalDate expiryDate, LocalDate flaggedDate, String status) {
        this.equipmentId = equipmentId;
        this.equipmentName = equipmentName;
        this.location = location;
        this.expiryDate = expiryDate;
        this.flaggedDate = flaggedDate;
        this.status = status;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public String getLocation() {
        return location;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public LocalDate getFlaggedDate() {
        return flaggedDate;
    }

    public String getStatus() {
        return status;
    }
}
