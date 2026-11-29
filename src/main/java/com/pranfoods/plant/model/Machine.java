package com.pranfoods.plant.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Master class representing a machine in the Pran Foods plant (stored in machines.bin).
 */
public class Machine implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String machineId;
    private String name;
    private String productionLine;
    private String location;
    private String status; // Running, Idle, Under Maintenance, Faulty
    private String specification;
    private LocalDate installationDate;
    private LocalDate lastMaintenanceDate;
    private LocalDate nextMaintenanceDueDate;
    private LocalDate previousDueDate;

    public Machine(String machineId, String name, String productionLine, String location,
                   String status, String specification, LocalDate installationDate,
                   LocalDate lastMaintenanceDate, LocalDate nextMaintenanceDueDate) {
        this.machineId = machineId;
        this.name = name;
        this.productionLine = productionLine;
        this.location = location;
        this.status = status;
        this.specification = specification;
        this.installationDate = installationDate;
        this.lastMaintenanceDate = lastMaintenanceDate;
        this.nextMaintenanceDueDate = nextMaintenanceDueDate;
        this.previousDueDate = nextMaintenanceDueDate;
    }

    public String getMachineId() {
        return machineId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getProductionLine() {
        return productionLine;
    }

    public void setProductionLine(String productionLine) {
        this.productionLine = productionLine;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSpecification() {
        return specification;
    }

    public void setSpecification(String specification) {
        this.specification = specification;
    }

    public LocalDate getInstallationDate() {
        return installationDate;
    }

    public void setInstallationDate(LocalDate installationDate) {
        this.installationDate = installationDate;
    }

    public LocalDate getLastMaintenanceDate() {
        return lastMaintenanceDate;
    }

    public void setLastMaintenanceDate(LocalDate lastMaintenanceDate) {
        this.lastMaintenanceDate = lastMaintenanceDate;
    }

    public LocalDate getNextMaintenanceDueDate() {
        return nextMaintenanceDueDate;
    }

    public void setNextMaintenanceDueDate(LocalDate nextMaintenanceDueDate) {
        this.nextMaintenanceDueDate = nextMaintenanceDueDate;
    }

    public LocalDate getPreviousDueDate() {
        return previousDueDate;
    }

    public void setPreviousDueDate(LocalDate previousDueDate) {
        this.previousDueDate = previousDueDate;
    }

    @Override
    public String toString() {
        return machineId + " - " + name + " (" + status + ")";
    }
}
