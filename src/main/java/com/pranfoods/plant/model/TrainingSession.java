package com.pranfoods.plant.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Transaction class representing a scheduled safety training session (training_schedule.bin).
 */
public class TrainingSession implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String trainingId;
    private String trainingName;
    private LocalDate trainingDate;
    private String timeSlot;
    private String venue;
    private ArrayList<String> participantIds;
    private String status; // Scheduled, Completed, Cancelled
    private String createdBy;

    public TrainingSession(String trainingId, String trainingName, LocalDate trainingDate,
                           String timeSlot, String venue, ArrayList<String> participantIds,
                           String status, String createdBy) {
        this.trainingId = trainingId;
        this.trainingName = trainingName;
        this.trainingDate = trainingDate;
        this.timeSlot = timeSlot;
        this.venue = venue;
        this.participantIds = participantIds;
        this.status = status;
        this.createdBy = createdBy;
    }

    public String getTrainingId() {
        return trainingId;
    }

    public String getTrainingName() {
        return trainingName;
    }

    public void setTrainingName(String trainingName) {
        this.trainingName = trainingName;
    }

    public LocalDate getTrainingDate() {
        return trainingDate;
    }

    public void setTrainingDate(LocalDate trainingDate) {
        this.trainingDate = trainingDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public ArrayList<String> getParticipantIds() {
        return participantIds;
    }

    public void setParticipantIds(ArrayList<String> participantIds) {
        this.participantIds = participantIds;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public int getParticipantCount() {
        return participantIds == null ? 0 : participantIds.size();
    }
}
