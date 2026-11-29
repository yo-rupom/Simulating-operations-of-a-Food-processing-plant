package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.User;
import com.pranfoods.plant.util.SceneSwitcher;
import com.pranfoods.plant.util.Session;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Dashboard controller for User 8: Safety Officer.
 */
public class SafetyDashboardController {

    @FXML
    private Label lblWelcome;

    @FXML
    public void initialize() {
        Session.setUnsavedChanges(false);
        Session.clearPrefills();
        User user = Session.getCurrentUser();
        if (user != null) {
            lblWelcome.setText("Welcome, " + user.getName() + " (ID: " + user.getUserId() + ")");
        }
    }

    @FXML
    private void handleRecordInspection(ActionEvent event) {
        SceneSwitcher.switchScene(event, "RecordInspection.fxml", "User 8 Goal 1 - Record Safety Inspection");
    }

    @FXML
    private void handleViewInspections(ActionEvent event) {
        SceneSwitcher.switchScene(event, "ViewInspections.fxml", "User 8 Goal 2 - View Safety Inspections");
    }

    @FXML
    private void handleReportHazard(ActionEvent event) {
        SceneSwitcher.switchScene(event, "ReportHazard.fxml", "User 8 Goal 3 - Report Workplace Hazard");
    }

    @FXML
    private void handleManageHazards(ActionEvent event) {
        SceneSwitcher.switchScene(event, "ManageHazards.fxml", "User 8 Goal 4 - Manage Hazard Reports");
    }

    @FXML
    private void handleRecordIncident(ActionEvent event) {
        SceneSwitcher.switchScene(event, "RecordIncident.fxml", "User 8 Goal 5 - Record Safety Incident");
    }

    @FXML
    private void handleManagePpe(ActionEvent event) {
        SceneSwitcher.switchScene(event, "ManagePpe.fxml", "User 8 Goal 6 - Manage PPE Stock");
    }

    @FXML
    private void handleScheduleTraining(ActionEvent event) {
        SceneSwitcher.switchScene(event, "ScheduleTraining.fxml", "User 8 Goal 7 - Schedule Safety Training");
    }

    @FXML
    private void handleCheckEquipment(ActionEvent event) {
        SceneSwitcher.switchScene(event, "CheckEmergencyEquipment.fxml", "User 8 Goal 8 - Check Emergency Equipment");
    }

    @FXML
    private void handleSignOut(ActionEvent event) {
        SceneSwitcher.handleSignOut(event);
    }
}
