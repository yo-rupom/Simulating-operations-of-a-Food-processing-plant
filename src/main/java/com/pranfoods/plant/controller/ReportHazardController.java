package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.Area;
import com.pranfoods.plant.model.Hazard;
import com.pranfoods.plant.model.Notification;
import com.pranfoods.plant.util.BinaryFileHelper;
import com.pranfoods.plant.util.SceneSwitcher;
import com.pranfoods.plant.util.Session;
import com.pranfoods.plant.util.ValidationHelper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleGroup;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

/**
 * User 8, Goal 3: Report a workplace hazard with type, location, severity, and description.
 */
public class ReportHazardController {

    @FXML private ComboBox<String> cmbHazardType;
    @FXML private ComboBox<String> cmbLocation;
    @FXML private RadioButton rbLow;
    @FXML private RadioButton rbMedium;
    @FXML private RadioButton rbHigh;
    @FXML private RadioButton rbCritical;
    @FXML private ToggleGroup tgSeverity;
    @FXML private TextArea taDescription;
    @FXML private Label lblError;
    @FXML private Label lblSuccess;
    @FXML private Hyperlink hlManageHazards;

    @FXML
    public void initialize() {
        cmbHazardType.getItems().addAll(
                "Chemical Spill", "Slippery Floor", "Electrical Fault",
                "Fire Risk", "Missing Machine Guard", "Ammonia Leak", "Other"
        );

        ArrayList<Area> areas = BinaryFileHelper.readList("areas.bin");
        for (Area a : areas) {
            cmbLocation.getItems().add(a.getAreaName());
        }

        hlManageHazards.setVisible(false);

        if (Session.getPrefillArea() != null) {
            cmbLocation.setValue(Session.getPrefillArea());
            Session.setPrefillArea(null);
        }
        if (Session.getPrefillDescription() != null) {
            taDescription.setText(Session.getPrefillDescription());
            Session.setPrefillDescription(null);
        }
    }

    @FXML
    private void handleTextChanged() {
        Session.setUnsavedChanges(true);
    }

    @FXML
    private void handleSubmit(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");
        hlManageHazards.setVisible(false);

        String type = cmbHazardType.getValue();
        String location = cmbLocation.getValue();
        if (type == null || location == null) {
            lblError.setText("Please select both hazard type and location.");
            return;
        }
        if (tgSeverity.getSelectedToggle() == null) {
            lblError.setText("Please select a severity level.");
            return;
        }
        String severity = ((RadioButton) tgSeverity.getSelectedToggle()).getText();

        String desc = taDescription.getText() == null ? "" : taDescription.getText().trim();
        if (desc.length() < 10 || desc.length() > 300) {
            lblError.setText("Description must be between 10 and 300 characters.");
            return;
        }
        if (!ValidationHelper.hasLetterOrDigit(desc)) {
            lblError.setText("Description cannot consist of special characters only.");
            return;
        }

        ArrayList<Hazard> existing = BinaryFileHelper.readList("hazards.bin");
        for (Hazard h : existing) {
            boolean isOpen = "Open".equals(h.getStatus()) || "Under Review".equals(h.getStatus());
            if (isOpen && h.getHazardType().equals(type) && h.getLocation().equals(location)) {
                lblError.setText("Open hazard " + h.getHazardId() + " already exists at this location.");
                hlManageHazards.setVisible(true);
                return;
            }
        }

        String hazardId = BinaryFileHelper.generateId("HZ", existing.size() + 1);
        String reporterId = Session.getCurrentUser() != null ? Session.getCurrentUser().getUserId() : "800001";

        Hazard newHazard = new Hazard(
                hazardId, type, location, severity, desc,
                "Open", LocalDate.now(), LocalTime.now(), reporterId
        );
        if (!BinaryFileHelper.appendObject("hazards.bin", newHazard)) {
            lblError.setText("Failed to save hazard report.");
            return;
        }

        if ("High".equals(severity) || "Critical".equals(severity)) {
            ArrayList<Notification> notifs = BinaryFileHelper.readList("notifications.bin");
            String nId1 = BinaryFileHelper.generateId("NT", notifs.size() + 1);
            String nId2 = BinaryFileHelper.generateId("NT", notifs.size() + 2);
            BinaryFileHelper.appendObject("notifications.bin", new Notification(
                    nId1, "Plant Manager", "100001", "High/Critical Hazard Alert",
                    severity + " hazard (" + type + ") reported at " + location, hazardId
            ));
            BinaryFileHelper.appendObject("notifications.bin", new Notification(
                    nId2, "Production Supervisor", "300001", "High/Critical Hazard Alert",
                    severity + " hazard (" + type + ") reported at " + location, hazardId
            ));
        }

        Session.setUnsavedChanges(false);
        lblSuccess.setText("Hazard reported successfully. ID: " + hazardId);
        clearForm();
    }

    @FXML
    private void handleReportAnother(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");
        hlManageHazards.setVisible(false);
        clearForm();
    }

    @FXML
    private void handleOpenManageHazards(ActionEvent event) {
        SceneSwitcher.switchScene(event, "ManageHazards.fxml", "User 8 Goal 4 - Manage Hazard Reports");
    }

    private void clearForm() {
        cmbHazardType.setValue(null);
        cmbLocation.setValue(null);
        if (tgSeverity.getSelectedToggle() != null) {
            tgSeverity.getSelectedToggle().setSelected(false);
        }
        taDescription.clear();
        Session.setUnsavedChanges(false);
    }

    @FXML
    private void handleBack(ActionEvent event) {
        Session.setUnsavedChanges(false);
        SceneSwitcher.switchScene(event, "SafetyDashboard.fxml", "Pran Foods - Safety Officer Dashboard");
    }
}
