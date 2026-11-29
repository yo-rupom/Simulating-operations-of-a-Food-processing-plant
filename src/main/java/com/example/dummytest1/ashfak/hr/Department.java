package com.example.dummytest1.ashfak.hr;

import java.io.Serializable;

/**
 * Plant department record stored in departments.bin.
 * Holds capacity, minimum staffing per shift, and the single departmentHeadId.
 */
public class Department implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private int capacity;
    private int minMorning;
    private int minEvening;
    private int minNight;
    private String departmentHeadId;
    private String allowedDesignations;

    public Department(String id, String name, int capacity, int minMorning, int minEvening,
                      int minNight, String departmentHeadId, String allowedDesignations) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.minMorning = minMorning;
        this.minEvening = minEvening;
        this.minNight = minNight;
        this.departmentHeadId = departmentHeadId;
        this.allowedDesignations = allowedDesignations;
    }

    public int getMinStaffForShift(String shiftName) {
        if ("Morning".equalsIgnoreCase(shiftName)) {
            return minMorning;
        } else if ("Evening".equalsIgnoreCase(shiftName)) {
            return minEvening;
        } else if ("Night".equalsIgnoreCase(shiftName)) {
            return minNight;
        }
        return 1;
    }

    public boolean isDesignationAllowed(String designation) {
        if (allowedDesignations == null || designation == null) {
            return true;
        }
        return allowedDesignations.toLowerCase().contains(designation.toLowerCase());
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getMinMorning() {
        return minMorning;
    }

    public void setMinMorning(int minMorning) {
        this.minMorning = minMorning;
    }

    public int getMinEvening() {
        return minEvening;
    }

    public void setMinEvening(int minEvening) {
        this.minEvening = minEvening;
    }

    public int getMinNight() {
        return minNight;
    }

    public void setMinNight(int minNight) {
        this.minNight = minNight;
    }

    public String getDepartmentHeadId() {
        return departmentHeadId;
    }

    public void setDepartmentHeadId(String departmentHeadId) {
        this.departmentHeadId = departmentHeadId;
    }

    public String getAllowedDesignations() {
        return allowedDesignations;
    }

    public void setAllowedDesignations(String allowedDesignations) {
        this.allowedDesignations = allowedDesignations;
    }

    @Override
    public String toString() {
        return name;
    }
}
