package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.Machine;
import com.pranfoods.plant.model.MaintenanceHistoryRow;
import com.pranfoods.plant.model.MaintenanceRequest;
import com.pranfoods.plant.model.MaintenanceSchedule;
import com.pranfoods.plant.model.RepairRecord;
import com.pranfoods.plant.util.BinaryFileHelper;
import com.pranfoods.plant.util.SceneSwitcher;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

/**
 * User 7, Goal 8: View filtered history of past repairs and maintenance schedules with summary figures.
 */
public class MaintenanceHistoryController {

    @FXML private TableView<MaintenanceHistoryRow> tblHistory;
    @FXML private TableColumn<MaintenanceHistoryRow, LocalDate> colDate;
    @FXML private TableColumn<MaintenanceHistoryRow, String> colMachine;
    @FXML private TableColumn<MaintenanceHistoryRow, String> colType;
    @FXML private TableColumn<MaintenanceHistoryRow, String> colActivity;
    @FXML private TableColumn<MaintenanceHistoryRow, String> colRepair;
    @FXML private TableColumn<MaintenanceHistoryRow, String> colParts;
    @FXML private TableColumn<MaintenanceHistoryRow, Double> colCost;
    @FXML private TableColumn<MaintenanceHistoryRow, String> colTechnician;

    @FXML private ComboBox<String> cmbMachine;
    @FXML private RadioButton rbAll;
    @FXML private RadioButton rbRepair;
    @FXML private RadioButton rbSchedule;
    @FXML private ToggleGroup tgHistType;
    @FXML private DatePicker dpFrom;
    @FXML private DatePicker dpTo;
    @FXML private CheckBox chkWithParts;

    @FXML private Label lblTotalRepairs;
    @FXML private Label lblTotalCost;
    @FXML private Label lblAvgTime;
    @FXML private Label lblMostBreakdowns;
    @FXML private Label lblError;
    @FXML private PieChart pieBreakdowns;
    @FXML private TextArea taDetails;

    private ArrayList<MaintenanceHistoryRow> allRows = new ArrayList<MaintenanceHistoryRow>();

    @FXML
    public void initialize() {
        colDate.setCellValueFactory(new PropertyValueFactory<MaintenanceHistoryRow, LocalDate>("date"));
        colMachine.setCellValueFactory(new PropertyValueFactory<MaintenanceHistoryRow, String>("machineName"));
        colType.setCellValueFactory(new PropertyValueFactory<MaintenanceHistoryRow, String>("type"));
        colActivity.setCellValueFactory(new PropertyValueFactory<MaintenanceHistoryRow, String>("activity"));
        colRepair.setCellValueFactory(new PropertyValueFactory<MaintenanceHistoryRow, String>("repairPerformed"));
        colParts.setCellValueFactory(new PropertyValueFactory<MaintenanceHistoryRow, String>("partsUsed"));
        colCost.setCellValueFactory(new PropertyValueFactory<MaintenanceHistoryRow, Double>("cost"));
        colTechnician.setCellValueFactory(new PropertyValueFactory<MaintenanceHistoryRow, String>("technician"));

        cmbMachine.getItems().add("All");
        ArrayList<Machine> machines = BinaryFileHelper.readList("machines.bin");
        for (Machine m : machines) {
            cmbMachine.getItems().add(m.getMachineId() + " - " + m.getName());
        }
        cmbMachine.setValue("All");
        rbAll.setSelected(true);

        buildHistoryRows(machines);
        tblHistory.setPlaceholder(new Label("Click Search to view maintenance history records."));
        tblHistory.setItems(FXCollections.observableArrayList());
        lblTotalRepairs.setText("Total Repairs: 0");
        lblTotalCost.setText("Total Cost: BDT 0.00");
        lblAvgTime.setText("Avg Repair Time: 0.0 days");
        lblMostBreakdowns.setText("Most Breakdowns: N/A");
        pieBreakdowns.setData(FXCollections.observableArrayList());
    }

    private void buildHistoryRows(ArrayList<Machine> machines) {
        allRows.clear();
        ArrayList<RepairRecord> repairs = BinaryFileHelper.readList("repair_records.bin");
        ArrayList<MaintenanceRequest> requests = BinaryFileHelper.readList("maintenance_requests.bin");
        ArrayList<MaintenanceSchedule> schedules = BinaryFileHelper.readList("maintenance_schedule.bin");

        for (RepairRecord rr : repairs) {
            String mName = findMachineName(machines, rr.getMachineId());
            MaintenanceRequest req = findRequest(requests, rr.getRequestId());
            String problem = req != null ? req.getProblemDescription() : "Repair for " + rr.getRequestId();
            LocalDate repDate = req != null ? req.getReportedDate() : rr.getRepairDate();
            boolean hasParts = rr.getPartsUsed() != null && !rr.getPartsUsed().isEmpty();

            String details = "Type: Repair\nRepair ID: " + rr.getRepairId()
                    + "\nRequest ID: " + rr.getRequestId()
                    + "\nMachine: " + mName
                    + "\nReported Date: " + repDate
                    + "\nRepair Date: " + rr.getRepairDate()
                    + "\nProblem: " + problem
                    + "\nWork Done: " + rr.getWorkDone()
                    + "\nParts Used: " + rr.getPartsSummary()
                    + "\nCost: BDT " + rr.getCost()
                    + "\nTechnician: " + rr.getTechnicianId()
                    + "\nRemarks: " + (rr.getRemarks() == null ? "" : rr.getRemarks());

            allRows.add(new MaintenanceHistoryRow(
                    rr.getRepairDate(), repDate, rr.getMachineId(), mName, "Repair",
                    problem, rr.getWorkDone(), rr.getPartsSummary(), rr.getCost(),
                    rr.getTechnicianId(), hasParts, details
            ));
        }

        for (MaintenanceSchedule ms : schedules) {
            if ("Completed".equals(ms.getStatus())) {
                String mName = findMachineName(machines, ms.getMachineId());
                String details = "Type: Scheduled Maintenance (" + ms.getMaintenanceType() + ")"
                        + "\nSchedule ID: " + ms.getScheduleId()
                        + "\nMachine: " + mName
                        + "\nDate: " + ms.getScheduleDate() + " (" + ms.getTimeSlot() + ")"
                        + "\nNotes: " + ms.getNotes()
                        + "\nTechnician: " + ms.getCreatedBy();

                allRows.add(new MaintenanceHistoryRow(
                        ms.getScheduleDate(), ms.getScheduleDate(), ms.getMachineId(), mName, "Schedule",
                        ms.getMaintenanceType() + " Maintenance", ms.getNotes(), "None", 0.0,
                        ms.getCreatedBy(), false, details
                ));
            }
        }

        // Sort latest date first
        for (int i = 0; i < allRows.size() - 1; i++) {
            for (int j = i + 1; j < allRows.size(); j++) {
                LocalDate d1 = allRows.get(i).getDate();
                LocalDate d2 = allRows.get(j).getDate();
                if (d1 != null && d2 != null && d2.isAfter(d1)) {
                    MaintenanceHistoryRow temp = allRows.get(i);
                    allRows.set(i, allRows.get(j));
                    allRows.set(j, temp);
                }
            }
        }
    }

    private String findMachineName(ArrayList<Machine> machines, String id) {
        for (Machine m : machines) {
            if (m.getMachineId().equals(id)) {
                return m.getMachineId() + " - " + m.getName();
            }
        }
        return id;
    }

    private MaintenanceRequest findRequest(ArrayList<MaintenanceRequest> requests, String reqId) {
        for (MaintenanceRequest r : requests) {
            if (r.getRequestId().equals(reqId)) {
                return r;
            }
        }
        return null;
    }

    @FXML
    private void handleSearch(ActionEvent event) {
        lblError.setText("");
        LocalDate from = dpFrom.getValue();
        LocalDate to = dpTo.getValue();
        LocalDate today = LocalDate.now();

        if (from != null && from.isAfter(today)) {
            lblError.setText("From date cannot be in the future.");
            return;
        }
        if (to != null && to.isAfter(today)) {
            lblError.setText("To date cannot be in the future.");
            return;
        }
        if (from != null && to != null && from.isAfter(to)) {
            lblError.setText("From date cannot be after To date.");
            return;
        }

        String machineFilter = cmbMachine.getValue();
        boolean repairOnly = rbRepair.isSelected();
        boolean scheduleOnly = rbSchedule.isSelected();
        boolean withParts = chkWithParts.isSelected();

        ArrayList<MaintenanceHistoryRow> filtered = new ArrayList<MaintenanceHistoryRow>();
        for (MaintenanceHistoryRow row : allRows) {
            if (machineFilter != null && !"All".equals(machineFilter) && !machineFilter.equals(row.getMachineName())) {
                continue;
            }
            if (repairOnly && !"Repair".equals(row.getType())) {
                continue;
            }
            if (scheduleOnly && !"Schedule".equals(row.getType())) {
                continue;
            }
            if (withParts && !row.isHasParts()) {
                continue;
            }
            if (from != null && row.getDate() != null && row.getDate().isBefore(from)) {
                continue;
            }
            if (to != null && row.getDate() != null && row.getDate().isAfter(to)) {
                continue;
            }
            filtered.add(row);
        }

        if (filtered.isEmpty()) {
            tblHistory.setPlaceholder(new Label("No history records match your filter"));
        }
        refreshTableAndSummary(filtered);
    }

    @FXML
    private void handleViewDetails(ActionEvent event) {
        MaintenanceHistoryRow selected = tblHistory.getSelectionModel().getSelectedItem();
        if (selected == null) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a history row first.");
            return;
        }
        taDetails.setText(selected.getFullDetails());
    }

    private void refreshTableAndSummary(ArrayList<MaintenanceHistoryRow> list) {
        tblHistory.setItems(FXCollections.observableArrayList(list));

        int repairCount = 0;
        double totalCost = 0.0;
        long totalDays = 0;

        ArrayList<String> machineNames = new ArrayList<String>();
        ArrayList<Integer> breakdownCounts = new ArrayList<Integer>();

        for (MaintenanceHistoryRow row : list) {
            totalCost += row.getCost();
            if ("Repair".equals(row.getType())) {
                repairCount++;
                if (row.getReportedDate() != null && row.getDate() != null) {
                    long days = ChronoUnit.DAYS.between(row.getReportedDate(), row.getDate());
                    if (days < 0) days = 0;
                    totalDays += days;
                }
                int idx = machineNames.indexOf(row.getMachineName());
                if (idx == -1) {
                    machineNames.add(row.getMachineName());
                    breakdownCounts.add(1);
                } else {
                    breakdownCounts.set(idx, breakdownCounts.get(idx) + 1);
                }
            }
        }

        double avgDays = repairCount == 0 ? 0.0 : ((double) totalDays / repairCount);
        String topMachine = "N/A";
        int maxCount = 0;
        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();

        for (int i = 0; i < machineNames.size(); i++) {
            int c = breakdownCounts.get(i);
            chartData.add(new PieChart.Data(machineNames.get(i) + " (" + c + ")", c));
            if (c > maxCount) {
                maxCount = c;
                topMachine = machineNames.get(i);
            }
        }

        lblTotalRepairs.setText("Total Repairs: " + repairCount);
        lblTotalCost.setText("Total Cost: BDT " + String.format("%.2f", totalCost));
        lblAvgTime.setText("Avg Repair Time: " + String.format("%.1f", avgDays) + " days");
        lblMostBreakdowns.setText("Most Breakdowns: " + topMachine);
        pieBreakdowns.setData(chartData);
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event, "MaintenanceDashboard.fxml", "Pran Foods - Maintenance Technician Dashboard");
    }
}
