package com.example.dummytest1.ashfak.hr;

import java.io.Serializable;

/**
 * Shift template stored in shifts.bin (Morning, Evening, Night).
 */
public class ShiftTemplate implements Serializable {
    private static final long serialVersionUID = 1L;

    private String templateId;
    private String shiftName;
    private String startTime;
    private String endTime;
    private int hours;

    public ShiftTemplate(String templateId, String shiftName, String startTime, String endTime, int hours) {
        this.templateId = templateId;
        this.shiftName = shiftName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.hours = hours;
    }

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    public String getShiftName() {
        return shiftName;
    }

    public void setShiftName(String shiftName) {
        this.shiftName = shiftName;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public int getHours() {
        return hours;
    }

    public void setHours(int hours) {
        this.hours = hours;
    }

    @Override
    public String toString() {
        return shiftName + " (" + startTime + " - " + endTime + ")";
    }
}
