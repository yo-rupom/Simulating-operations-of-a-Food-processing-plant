package com.pranfoods.plant.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Transaction class storing repair work performed on a machine (repair_records.bin).
 * Composes PartUsage objects.
 */
public class RepairRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String repairId;
    private String requestId;
    private String machineId;
    private String workDone;
    private ArrayList<PartUsage> partsUsed;
    private double cost;
    private LocalDate repairDate;
    private String technicianId;
    private String remarks;

    public RepairRecord(String repairId, String requestId, String machineId, String workDone,
                        ArrayList<PartUsage> partsUsed, double cost, LocalDate repairDate,
                        String technicianId, String remarks) {
        this.repairId = repairId;
        this.requestId = requestId;
        this.machineId = machineId;
        this.workDone = workDone;
        this.partsUsed = partsUsed;
        this.cost = cost;
        this.repairDate = repairDate;
        this.technicianId = technicianId;
        this.remarks = remarks;
    }

    public String getRepairId() {
        return repairId;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getMachineId() {
        return machineId;
    }

    public void setMachineId(String machineId) {
        this.machineId = machineId;
    }

    public String getWorkDone() {
        return workDone;
    }

    public void setWorkDone(String workDone) {
        this.workDone = workDone;
    }

    public ArrayList<PartUsage> getPartsUsed() {
        return partsUsed;
    }

    public void setPartsUsed(ArrayList<PartUsage> partsUsed) {
        this.partsUsed = partsUsed;
    }

    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    public LocalDate getRepairDate() {
        return repairDate;
    }

    public void setRepairDate(LocalDate repairDate) {
        this.repairDate = repairDate;
    }

    public String getTechnicianId() {
        return technicianId;
    }

    public void setTechnicianId(String technicianId) {
        this.technicianId = technicianId;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getPartsSummary() {
        if (partsUsed == null || partsUsed.isEmpty()) {
            return "None";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < partsUsed.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(partsUsed.get(i).toString());
        }
        return sb.toString();
    }
}
