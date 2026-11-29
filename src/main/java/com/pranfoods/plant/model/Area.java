package com.pranfoods.plant.model;

import java.io.Serializable;

/**
 * Master class representing a plant area (stored in areas.bin).
 */
public class Area implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String areaId;
    private String areaName;

    public Area(String areaId, String areaName) {
        this.areaId = areaId;
        this.areaName = areaName;
    }

    public String getAreaId() {
        return areaId;
    }

    public String getAreaName() {
        return areaName;
    }

    public void setAreaName(String areaName) {
        this.areaName = areaName;
    }

    @Override
    public String toString() {
        return areaName;
    }
}
