package com.pranfoods.plant.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Transaction class representing a safety inspection (safety_inspections.bin).
 */
public class SafetyInspection implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String inspectionId;
    private LocalDate inspectionDate;
    private String area;
    private String result; // Pass, Minor Issues, Fail
    private String notes;
    private String inspectorId;
    private String inspectorName;

    public SafetyInspection(String inspectionId, LocalDate inspectionDate, String area,
                            String result, String notes, String inspectorId, String inspectorName) {
        this.inspectionId = inspectionId;
        this.inspectionDate = inspectionDate;
        this.area = area;
        this.result = result;
        this.notes = notes;
        this.inspectorId = inspectorId;
        this.inspectorName = inspectorName;
    }

    public String getInspectionId() {
        return inspectionId;
    }

    public LocalDate getInspectionDate() {
        return inspectionDate;
    }

    public void setInspectionDate(LocalDate inspectionDate) {
        this.inspectionDate = inspectionDate;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getInspectorId() {
        return inspectorId;
    }

    public void setInspectorId(String inspectorId) {
        this.inspectorId = inspectorId;
    }

    public String getInspectorName() {
        return inspectorName;
    }

    public void setInspectorName(String inspectorName) {
        this.inspectorName = inspectorName;
    }
}
