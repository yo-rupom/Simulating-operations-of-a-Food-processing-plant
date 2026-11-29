package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.User;
import com.pranfoods.plant.util.SceneSwitcher;
import com.pranfoods.plant.util.Session;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Dashboard controller for User 7: Maintenance Technician.
 */
public class MaintenanceDashboardController {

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
    private void handleViewMachineList(ActionEvent event) {
        SceneSwitcher.switchScene(event, "MachineList.fxml", "User 7 Goal 1 - Machine List");
    }

    @FXML
    private void handleReportProblem(ActionEvent event) {
        SceneSwitcher.switchScene(event, "ReportProblem.fxml", "User 7 Goal 2 - Report Machine Problem");
    }

    @FXML
    private void handleViewRequests(ActionEvent event) {
        SceneSwitcher.switchScene(event, "ViewRequests.fxml", "User 7 Goal 3 - Maintenance Requests");
    }

    @FXML
    private void handleUpdateStatus(ActionEvent event) {
        SceneSwitcher.switchScene(event, "UpdateRequestStatus.fxml", "User 7 Goal 4 - Update Request Status");
    }

    @FXML
    private void handleRecordRepair(ActionEvent event) {
        SceneSwitcher.switchScene(event, "RecordRepair.fxml", "User 7 Goal 5 - Record Repair Details");
    }

    @FXML
    private void handleScheduleMaintenance(ActionEvent event) {
        SceneSwitcher.switchScene(event, "ScheduleMaintenance.fxml", "User 7 Goal 6 - Schedule Maintenance");
    }

    @FXML
    private void handleRecordSpareParts(ActionEvent event) {
        SceneSwitcher.switchScene(event, "SpareParts.fxml", "User 7 Goal 7 - Manage Spare Parts");
    }

    @FXML
    private void handleViewHistory(ActionEvent event) {
        SceneSwitcher.switchScene(event, "MaintenanceHistory.fxml", "User 7 Goal 8 - Maintenance History");
    }

    @FXML
    private void handleSignOut(ActionEvent event) {
        SceneSwitcher.handleSignOut(event);
    }
}
