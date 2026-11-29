package com.pranfoods.plant.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a planned production run on a production line (production_schedule.bin).
 * Used to check scheduling clashes when planning machine maintenance.
 */
public class ProductionSchedule implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String scheduleId;
    private String productionLine;
    private LocalDate scheduleDate;
    private String timeSlot;
    private String batchId;
    private String status;

    public ProductionSchedule(String scheduleId, String productionLine, LocalDate scheduleDate,
                              String timeSlot, String batchId, String status) {
        this.scheduleId = scheduleId;
        this.productionLine = productionLine;
        this.scheduleDate = scheduleDate;
        this.timeSlot = timeSlot;
        this.batchId = batchId;
        this.status = status;
    }

    public String getScheduleId() {
        return scheduleId;
    }

    public String getProductionLine() {
        return productionLine;
    }

    public LocalDate getScheduleDate() {
        return scheduleDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public String getBatchId() {
        return batchId;
    }

    public String getStatus() {
        return status;
    }
}
