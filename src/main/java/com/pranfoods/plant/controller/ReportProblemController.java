package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.Machine;
import com.pranfoods.plant.model.MaintenanceRequest;
import com.pranfoods.plant.util.BinaryFileHelper;
import com.pranfoods.plant.util.SceneSwitcher;
import com.pranfoods.plant.util.Session;
import com.pranfoods.plant.util.ValidationHelper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleGroup;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * User 7, Goal 2: Report a machine problem and create a maintenance request.
 */
public class ReportProblemController {

    @FXML private ComboBox<Machine> cmbMachine;
    @FXML private RadioButton rbLow;
    @FXML private RadioButton rbMedium;
    @FXML private RadioButton rbHigh;
    @FXML private RadioButton rbCritical;
    @FXML private ToggleGroup tgPriority;
    @FXML private TextArea taDescription;
    @FXML private DatePicker dpDate;
    @FXML private Label lblError;
    @FXML private Label lblSuccess;

    @FXML
    public void initialize() {
        dpDate.setValue(LocalDate.now());
        loadMachines();
    }

    private void loadMachines() {
        cmbMachine.getItems().clear();
        ArrayList<Machine> machines = BinaryFileHelper.readList("machines.bin");
        cmbMachine.getItems().addAll(machines);
    }

    @FXML
    private void handleTextChanged() {
        Session.setUnsavedChanges(true);
    }

    @FXML
    private void handleSubmit(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");

        Machine selectedMachine = cmbMachine.getValue();
        if (selectedMachine == null) {
            lblError.setText("Please select a machine.");
            return;
        }

        if (tgPriority.getSelectedToggle() == null) {
            lblError.setText("Please select a priority level.");
            return;
        }
        RadioButton selectedRb = (RadioButton) tgPriority.getSelectedToggle();
        String priority = selectedRb.getText();

        String desc = taDescription.getText() == null ? "" : taDescription.getText().trim();
        if (desc.length() < 10 || desc.length() > 300) {
            lblError.setText("Description must be between 10 and 300 characters.");
            return;
        }
        if (!ValidationHelper.hasLetterOrDigit(desc)) {
            lblError.setText("Description cannot consist of special characters only.");
            return;
        }

        LocalDate reportDate = dpDate.getValue();
        if (reportDate == null) {
            lblError.setText("Please select a report date.");
            return;
        }
        if (reportDate.isAfter(LocalDate.now())) {
            lblError.setText("Report date cannot be in the future.");
            return;
        }

        ArrayList<MaintenanceRequest> existing = BinaryFileHelper.readList("maintenance_requests.bin");
        for (MaintenanceRequest r : existing) {
            boolean isOpen = "Pending".equals(r.getStatus()) || "In Progress".equals(r.getStatus());
            if (isOpen && r.getMachineId().equals(selectedMachine.getMachineId())
                    && r.getProblemDescription().trim().equalsIgnoreCase(desc)) {
                boolean submitAnyway = SceneSwitcher.showYesNoConfirmation("Duplicate Request Warning",
                        "Open request " + r.getRequestId() + " already exists for this machine. Submit anyway?");
                if (!submitAnyway) {
                    return;
                }
                break;
            }
        }

        String reqId = BinaryFileHelper.generateId("MR", existing.size() + 1);
        String reporterId = Session.getCurrentUser() != null ? Session.getCurrentUser().getUserId() : "700001";
        MaintenanceRequest newRequest = new MaintenanceRequest(
                reqId, selectedMachine.getMachineId(), desc, priority,
                "Pending", reportDate, reporterId, ""
        );

        boolean saved = BinaryFileHelper.appendObject("maintenance_requests.bin", newRequest);
        if (!saved) {
            lblError.setText("Failed to save maintenance request.");
            return;
        }

        if ("Critical".equals(priority)) {
            ArrayList<Machine> machines = BinaryFileHelper.readList("machines.bin");
            for (Machine m : machines) {
                if (m.getMachineId().equals(selectedMachine.getMachineId())) {
                    m.setStatus("Faulty");
                    break;
                }
            }
            BinaryFileHelper.writeList("machines.bin", machines);
        }

        Session.setUnsavedChanges(false);
        lblSuccess.setText("Problem reported successfully. Request ID: " + reqId);
        clearForm();
        loadMachines();
    }

    @FXML
    private void handleReportAnother(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");
        clearForm();
    }

    private void clearForm() {
        cmbMachine.setValue(null);
        if (tgPriority.getSelectedToggle() != null) {
            tgPriority.getSelectedToggle().setSelected(false);
        }
        taDescription.clear();
        dpDate.setValue(LocalDate.now());
        Session.setUnsavedChanges(false);
    }

    @FXML
    private void handleBack(ActionEvent event) {
        Session.setUnsavedChanges(false);
        SceneSwitcher.switchScene(event, "MaintenanceDashboard.fxml", "Pran Foods - Maintenance Technician Dashboard");
    }
}
