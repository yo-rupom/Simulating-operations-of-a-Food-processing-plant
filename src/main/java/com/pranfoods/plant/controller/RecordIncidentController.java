package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.Area;
import com.pranfoods.plant.model.Employee;
import com.pranfoods.plant.model.Notification;
import com.pranfoods.plant.model.SafetyIncident;
import com.pranfoods.plant.util.BinaryFileHelper;
import com.pranfoods.plant.util.SceneSwitcher;
import com.pranfoods.plant.util.Session;
import com.pranfoods.plant.util.ValidationHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

/**
 * User 8, Goal 5: Record a safety incident involving an employee.
 */
public class RecordIncidentController {

    @FXML private TextField txtEmployeeId;
    @FXML private ComboBox<String> cmbLocation;
    @FXML private DatePicker dpDate;
    @FXML private ComboBox<String> cmbHour;
    @FXML private ComboBox<String> cmbMinute;
    @FXML private ComboBox<String> cmbIncidentType;
    @FXML private RadioButton rbLow;
    @FXML private RadioButton rbMedium;
    @FXML private RadioButton rbHigh;
    @FXML private RadioButton rbCritical;
    @FXML private ToggleGroup tgSeverity;
    @FXML private CheckBox chkMedicalAttention;
    @FXML private TextArea taDescription;
    @FXML private TextArea taActionTaken;

    @FXML private Label lblStats;
    @FXML private Label lblError;
    @FXML private Label lblSuccess;
    @FXML private PieChart pieIncidentTypes;

    @FXML
    public void initialize() {
        dpDate.setValue(LocalDate.now());

        ArrayList<Area> areas = BinaryFileHelper.readList("areas.bin");
        for (Area a : areas) {
            cmbLocation.getItems().add(a.getAreaName());
        }

        for (int h = 0; h < 24; h++) {
            cmbHour.getItems().add(h < 10 ? "0" + h : String.valueOf(h));
        }
        cmbMinute.getItems().addAll("00", "15", "30", "45");

        cmbIncidentType.getItems().addAll("Injury", "Near Miss", "Property Damage", "Fire");
        updateMonthlySummary();
    }

    @FXML
    private void handleSave(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");

        String empId = txtEmployeeId.getText() == null ? "" : txtEmployeeId.getText().trim();
        if (!ValidationHelper.isValidSixDigitId(empId)) {
            lblError.setText("Employee ID must be exactly 6 digits.");
            return;
        }

        String location = cmbLocation.getValue();
        LocalDate date = dpDate.getValue();
        String hour = cmbHour.getValue();
        String minute = cmbMinute.getValue();
        String incidentType = cmbIncidentType.getValue();

        if (location == null || date == null || hour == null || minute == null || incidentType == null) {
            lblError.setText("Please fill in location, date, time, and incident type.");
            return;
        }
        if (date.isAfter(LocalDate.now())) {
            lblError.setText("Incident date cannot be in the future.");
            return;
        }
        if (tgSeverity.getSelectedToggle() == null) {
            lblError.setText("Please select severity.");
            return;
        }
        String severity = ((RadioButton) tgSeverity.getSelectedToggle()).getText();

        String desc = taDescription.getText() == null ? "" : taDescription.getText().trim();
        if (desc.length() < 10 || desc.length() > 300) {
            lblError.setText("Description must be between 10 and 300 characters.");
            return;
        }

        String actionTaken = taActionTaken.getText() == null ? "" : taActionTaken.getText().trim();
        if (actionTaken.length() > 200) {
            lblError.setText("Action taken cannot exceed 200 characters.");
            return;
        }

        ArrayList<Employee> employees = BinaryFileHelper.readList("employees.bin");
        Employee matchedEmployee = null;
        for (Employee e : employees) {
            if (e.getUserId().equals(empId) && e.isActive()) {
                matchedEmployee = e;
                break;
            }
        }
        if (matchedEmployee == null) {
            lblError.setText("Employee ID not found or employee is inactive.");
            return;
        }

        ArrayList<SafetyIncident> existing = BinaryFileHelper.readList("incidents.bin");
        String incidentId = BinaryFileHelper.generateId("SIN", existing.size() + 1);
        String reporter = Session.getCurrentUser() != null ? Session.getCurrentUser().getUserId() : "800001";

        SafetyIncident incident = new SafetyIncident(
                incidentId, incidentType, matchedEmployee.getUserId(), matchedEmployee.getName(),
                matchedEmployee.getSection(), location, date, hour + ":" + minute,
                severity, chkMedicalAttention.isSelected(), desc, actionTaken, reporter
        );

        if (!BinaryFileHelper.appendObject("incidents.bin", incident)) {
            lblError.setText("Failed to save incident record.");
            return;
        }

        if ("Injury".equals(incidentType)) {
            ArrayList<Notification> notifs = BinaryFileHelper.readList("notifications.bin");
            String n1 = BinaryFileHelper.generateId("NT", notifs.size() + 1);
            String n2 = BinaryFileHelper.generateId("NT", notifs.size() + 2);
            BinaryFileHelper.appendObject("notifications.bin", new Notification(
                    n1, "HR Officer", "600001", "Employee Injury Incident",
                    "Injury reported for " + matchedEmployee.getName() + " (" + empId + ") at " + location,
                    incidentId
            ));
            BinaryFileHelper.appendObject("notifications.bin", new Notification(
                    n2, "Plant Manager", "100001", "Employee Injury Incident",
                    "Injury reported for " + matchedEmployee.getName() + " (" + empId + ") at " + location,
                    incidentId
            ));
        }

        lblSuccess.setText("Incident recorded successfully. ID: " + incidentId);
        updateMonthlySummary();
        clearForm();
    }

    private void updateMonthlySummary() {
        ArrayList<SafetyIncident> incidents = BinaryFileHelper.readList("incidents.bin");
        LocalDate today = LocalDate.now();
        LocalDate lastInjuryDate = null;
        int monthTotal = 0;
        int injuryCount = 0;
        int nearMissCount = 0;
        int propDamageCount = 0;
        int fireCount = 0;

        for (SafetyIncident si : incidents) {
            if ("Injury".equals(si.getIncidentType()) && si.getIncidentDate() != null) {
                if (lastInjuryDate == null || si.getIncidentDate().isAfter(lastInjuryDate)) {
                    lastInjuryDate = si.getIncidentDate();
                }
            }
            if (si.getIncidentDate() != null
                    && si.getIncidentDate().getYear() == today.getYear()
                    && si.getIncidentDate().getMonthValue() == today.getMonthValue()) {
                monthTotal++;
                if ("Injury".equals(si.getIncidentType())) injuryCount++;
                else if ("Near Miss".equals(si.getIncidentType())) nearMissCount++;
                else if ("Property Damage".equals(si.getIncidentType())) propDamageCount++;
                else if ("Fire".equals(si.getIncidentType())) fireCount++;
            }
        }

        String daysText = lastInjuryDate == null ? "No injury recorded"
                : ChronoUnit.DAYS.between(lastInjuryDate, today) + " days";
        lblStats.setText("Days Since Last Injury: " + daysText + "  |  This Month's Incidents: " + monthTotal);

        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
        if (injuryCount > 0) chartData.add(new PieChart.Data("Injury (" + injuryCount + ")", injuryCount));
        if (nearMissCount > 0) chartData.add(new PieChart.Data("Near Miss (" + nearMissCount + ")", nearMissCount));
        if (propDamageCount > 0) chartData.add(new PieChart.Data("Property Damage (" + propDamageCount + ")", propDamageCount));
        if (fireCount > 0) chartData.add(new PieChart.Data("Fire (" + fireCount + ")", fireCount));
        pieIncidentTypes.setData(chartData);
    }

    @FXML
    private void handleRecordAnother(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");
        clearForm();
    }

    private void clearForm() {
        txtEmployeeId.clear();
        cmbLocation.setValue(null);
        dpDate.setValue(LocalDate.now());
        cmbHour.setValue(null);
        cmbMinute.setValue(null);
        cmbIncidentType.setValue(null);
        if (tgSeverity.getSelectedToggle() != null) {
            tgSeverity.getSelectedToggle().setSelected(false);
        }
        chkMedicalAttention.setSelected(false);
        taDescription.clear();
        taActionTaken.clear();
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event, "SafetyDashboard.fxml", "Pran Foods - Safety Officer Dashboard");
    }
}
