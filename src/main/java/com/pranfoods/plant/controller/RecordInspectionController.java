package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.Area;
import com.pranfoods.plant.model.SafetyInspection;
import com.pranfoods.plant.util.BinaryFileHelper;
import com.pranfoods.plant.util.SceneSwitcher;
import com.pranfoods.plant.util.Session;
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
 * User 8, Goal 1: Record the result of a safety inspection in a plant area.
 */
public class RecordInspectionController {

    @FXML private DatePicker dpDate;
    @FXML private ComboBox<String> cmbArea;
    @FXML private RadioButton rbPass;
    @FXML private RadioButton rbMinor;
    @FXML private RadioButton rbFail;
    @FXML private ToggleGroup tgResult;
    @FXML private TextArea taNotes;
    @FXML private Label lblInspector;
    @FXML private Label lblError;
    @FXML private Label lblSuccess;

    @FXML
    public void initialize() {
        dpDate.setValue(LocalDate.now());
        if (Session.getCurrentUser() != null) {
            lblInspector.setText(Session.getCurrentUser().getName() + " (" + Session.getCurrentUser().getUserId() + ")");
        } else {
            lblInspector.setText("Safety Officer (800001)");
        }

        ArrayList<Area> areas = BinaryFileHelper.readList("areas.bin");
        for (Area a : areas) {
            cmbArea.getItems().add(a.getAreaName());
        }
    }

    @FXML
    private void handleTextChanged() {
        Session.setUnsavedChanges(true);
    }

    @FXML
    private void handleSave(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");

        LocalDate date = dpDate.getValue();
        if (date == null) {
            lblError.setText("Please select a valid inspection date.");
            return;
        }
        if (date.isAfter(LocalDate.now())) {
            lblError.setText("Inspection date cannot be in the future.");
            return;
        }

        String area = cmbArea.getValue();
        if (area == null) {
            lblError.setText("Please select a plant area.");
            return;
        }

        if (tgResult.getSelectedToggle() == null) {
            lblError.setText("Please select an inspection result.");
            return;
        }
        String result = ((RadioButton) tgResult.getSelectedToggle()).getText();

        String notes = taNotes.getText() == null ? "" : taNotes.getText().trim();
        if (!"Pass".equals(result)) {
            if (notes.length() < 10 || notes.length() > 300) {
                lblError.setText("Notes (10-300 characters) are required for Minor Issues or Fail.");
                return;
            }
        } else if (notes.length() > 300) {
            lblError.setText("Notes cannot exceed 300 characters.");
            return;
        }

        ArrayList<SafetyInspection> existing = BinaryFileHelper.readList("safety_inspections.bin");
        for (SafetyInspection si : existing) {
            if (si.getArea().equals(area) && date.equals(si.getInspectionDate())) {
                lblError.setText("Inspection for this area is already recorded for this date.");
                return;
            }
        }

        String id = BinaryFileHelper.generateId("SI", existing.size() + 1);
        String inspectorId = Session.getCurrentUser() != null ? Session.getCurrentUser().getUserId() : "800001";
        String inspectorName = Session.getCurrentUser() != null ? Session.getCurrentUser().getName() : "Safety Officer";

        SafetyInspection inspection = new SafetyInspection(
                id, date, area, result, notes, inspectorId, inspectorName
        );
        if (!BinaryFileHelper.appendObject("safety_inspections.bin", inspection)) {
            lblError.setText("Failed to save inspection.");
            return;
        }

        Session.setUnsavedChanges(false);
        lblSuccess.setText("Inspection recorded successfully. ID: " + id);

        if ("Fail".equals(result)) {
            boolean reportHazard = SceneSwitcher.showYesNoConfirmation("Serious Issue Found",
                    "Serious issue found. Report a hazard for this area?");
            if (reportHazard) {
                Session.setPrefillArea(area);
                Session.setPrefillDescription(notes);
                SceneSwitcher.switchScene(event, "ReportHazard.fxml", "User 8 Goal 3 - Report Workplace Hazard");
                return;
            }
        }

        clearForm();
    }

    @FXML
    private void handleRecordAnother(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");
        clearForm();
    }

    private void clearForm() {
        dpDate.setValue(LocalDate.now());
        cmbArea.setValue(null);
        if (tgResult.getSelectedToggle() != null) {
            tgResult.getSelectedToggle().setSelected(false);
        }
        taNotes.clear();
        Session.setUnsavedChanges(false);
    }

    @FXML
    private void handleBack(ActionEvent event) {
        Session.setUnsavedChanges(false);
        SceneSwitcher.switchScene(event, "SafetyDashboard.fxml", "Pran Foods - Safety Officer Dashboard");
    }
}
