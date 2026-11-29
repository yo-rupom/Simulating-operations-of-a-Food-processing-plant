package com.pranfoods.plant.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/**
 * Wrapper used in ScheduleTraining TableView for CheckBox participant selection.
 */
public class SelectableParticipant {

    private final String userId;
    private final String name;
    private final String department;
    private final BooleanProperty selected;

    public SelectableParticipant(String userId, String name, String department) {
        this.userId = userId;
        this.name = name;
        this.department = department;
        this.selected = new SimpleBooleanProperty(false);
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public boolean isSelected() {
        return selected.get();
    }

    public void setSelected(boolean selected) {
        this.selected.set(selected);
    }

    public BooleanProperty selectedProperty() {
        return selected;
    }
}
