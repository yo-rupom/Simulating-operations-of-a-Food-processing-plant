package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * AttentionItem model for Plant Overview (Goal 1).
 * Displays low stock, faulty machines, failed batches, open incidents.
 */
public class AttentionItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private String item;
    private String area;
    private String severity; // Normal, Warning, Critical
    private String since;
    private String description;
    private String responsiblePerson;

    public AttentionItem() {
    }

    public AttentionItem(String item, String area, String severity, String since, String description, String responsiblePerson) {
        this.item = item;
        this.area = area;
        this.severity = severity;
        this.since = since;
        this.description = description;
        this.responsiblePerson = responsiblePerson;
    }

    public String getItem() {
        return item;
    }

    public void setItem(String item) {
        this.item = item;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getSince() {
        return since;
    }

    public void setSince(String since) {
        this.since = since;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getResponsiblePerson() {
        return responsiblePerson;
    }

    public void setResponsiblePerson(String responsiblePerson) {
        this.responsiblePerson = responsiblePerson;
    }

    @Override
    public String toString() {
        return item + " (" + severity + ")";
    }
}
