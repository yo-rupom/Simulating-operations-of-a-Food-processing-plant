package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.Machine;
import com.pranfoods.plant.model.MaintenanceRequest;
import com.pranfoods.plant.model.RepairRecord;
import com.pranfoods.plant.util.BinaryFileHelper;
import com.pranfoods.plant.util.SceneSwitcher;
import com.pranfoods.plant.util.Session;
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * User 7, Goal 3: View, filter, and inspect maintenance requests.
 */
public class ViewRequestsController {

    @FXML private TableView<MaintenanceRequest> tblRequests;
    @FXML private TableColumn<MaintenanceRequest, String> colReqId;
    @FXML private TableColumn<MaintenanceRequest, String> colMachine;
    @FXML private TableColumn<MaintenanceRequest, String> colProblem;
    @FXML private TableColumn<MaintenanceRequest, String> colPriority;
    @FXML private TableColumn<MaintenanceRequest, String> colStatus;
    @FXML private TableColumn<MaintenanceRequest, LocalDate> colDate;
    @FXML private TableColumn<MaintenanceRequest, String> colReportedBy;

    @FXML private ComboBox<String> cmbStatus;
    @FXML private ComboBox<String> cmbPriority;
    @FXML private DatePicker dpFrom;
    @FXML private DatePicker dpTo;
    @FXML private CheckBox chkOnlyMine;

    @FXML private Label lblPending;
    @FXML private Label lblInProgress;
    @FXML private Label lblCompleted;
    @FXML private Label lblError;
    @FXML private PieChart pieRequestStatus;
    @FXML private TextArea taDetails;

    private ArrayList<MaintenanceRequest> allRequests = new ArrayList<MaintenanceRequest>();

    @FXML
    public void initialize() {
        colReqId.setCellValueFactory(new PropertyValueFactory<MaintenanceRequest, String>("requestId"));
        colMachine.setCellValueFactory(new PropertyValueFactory<MaintenanceRequest, String>("machineNameDisplay"));
        colProblem.setCellValueFactory(new PropertyValueFactory<MaintenanceRequest, String>("problemDescription"));
        colPriority.setCellValueFactory(new PropertyValueFactory<MaintenanceRequest, String>("priority"));
        colStatus.setCellValueFactory(new PropertyValueFactory<MaintenanceRequest, String>("status"));
        colDate.setCellValueFactory(new PropertyValueFactory<MaintenanceRequest, LocalDate>("reportedDate"));
        colReportedBy.setCellValueFactory(new PropertyValueFactory<MaintenanceRequest, String>("reportedBy"));

        cmbStatus.getItems().addAll("All", "Pending", "In Progress", "Completed");
        cmbStatus.setValue("All");
        cmbPriority.getItems().addAll("All", "Critical", "High", "Medium", "Low");
        cmbPriority.setValue("All");

        loadAndShowRequests();
    }

    private void loadAndShowRequests() {
        allRequests = BinaryFileHelper.readList("maintenance_requests.bin");
        ArrayList<Machine> machines = BinaryFileHelper.readList("machines.bin");

        for (MaintenanceRequest req : allRequests) {
            for (Machine m : machines) {
                if (m.getMachineId().equals(req.getMachineId())) {
                    req.setMachineNameDisplay(m.getMachineId() + " - " + m.getName());
                    break;
                }
            }
        }

        sortRequestsByPriorityAndDate(allRequests);

        if (allRequests.isEmpty()) {
            tblRequests.setPlaceholder(new Label("No maintenance requests found"));
        }
        refreshView(allRequests);
    }

    private void sortRequestsByPriorityAndDate(ArrayList<MaintenanceRequest> list) {
        // Simple bubble/selection sort: Critical first, then latest date
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = i + 1; j < list.size(); j++) {
                MaintenanceRequest a = list.get(i);
                MaintenanceRequest b = list.get(j);
                int pA = priorityRank(a.getPriority());
                int pB = priorityRank(b.getPriority());

                boolean shouldSwap = false;
                if (pB < pA) {
                    shouldSwap = true;
                } else if (pB == pA && a.getReportedDate() != null && b.getReportedDate() != null) {
                    if (b.getReportedDate().isAfter(a.getReportedDate())) {
                        shouldSwap = true;
                    }
                }
                if (shouldSwap) {
                    list.set(i, b);
                    list.set(j, a);
                }
            }
        }
    }

    private int priorityRank(String priority) {
        if ("Critical".equals(priority)) return 1;
        if ("High".equals(priority)) return 2;
        if ("Medium".equals(priority)) return 3;
        return 4;
    }

    @FXML
    private void handleApplyFilter(ActionEvent event) {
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

        String statusFilter = cmbStatus.getValue();
        String priorityFilter = cmbPriority.getValue();
        boolean onlyMine = chkOnlyMine.isSelected();
        String myId = Session.getCurrentUser() != null ? Session.getCurrentUser().getUserId() : "";

        ArrayList<MaintenanceRequest> filtered = new ArrayList<MaintenanceRequest>();
        for (MaintenanceRequest r : allRequests) {
            if (statusFilter != null && !"All".equals(statusFilter) && !statusFilter.equals(r.getStatus())) {
                continue;
            }
            if (priorityFilter != null && !"All".equals(priorityFilter) && !priorityFilter.equals(r.getPriority())) {
                continue;
            }
            if (from != null && r.getReportedDate() != null && r.getReportedDate().isBefore(from)) {
                continue;
            }
            if (to != null && r.getReportedDate() != null && r.getReportedDate().isAfter(to)) {
                continue;
            }
            if (onlyMine && !myId.equals(r.getReportedBy())) {
                continue;
            }
            filtered.add(r);
        }

        if (filtered.isEmpty()) {
            tblRequests.setPlaceholder(new Label("No requests match the selected filter"));
        }
        refreshView(filtered);
    }

    @FXML
    private void handleViewDetails(ActionEvent event) {
        MaintenanceRequest selected = tblRequests.getSelectionModel().getSelectedItem();
        if (selected == null) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a request row first.");
            return;
        }

        ArrayList<RepairRecord> repairs = BinaryFileHelper.readList("repair_records.bin");
        RepairRecord linkedRepair = null;
        for (RepairRecord rr : repairs) {
            if (rr.getRequestId().equals(selected.getRequestId())) {
                linkedRepair = rr;
                break;
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Request ID: ").append(selected.getRequestId()).append("\n");
        sb.append("Machine: ").append(selected.getMachineNameDisplay()).append("\n");
        sb.append("Priority: ").append(selected.getPriority()).append(" | Status: ").append(selected.getStatus()).append("\n");
        sb.append("Problem: ").append(selected.getProblemDescription()).append("\n");
        sb.append("Remarks: ").append(selected.getRemarks() == null ? "" : selected.getRemarks()).append("\n");
        sb.append("Timeline: ").append(selected.getTimelineNotes()).append("\n");

        if (linkedRepair != null) {
            sb.append("\n--- Linked Repair Record (").append(linkedRepair.getRepairId()).append(") ---\n");
            sb.append("Work Done: ").append(linkedRepair.getWorkDone()).append("\n");
            sb.append("Parts Used: ").append(linkedRepair.getPartsSummary()).append("\n");
            sb.append("Cost: BDT ").append(linkedRepair.getCost()).append(" | Date: ").append(linkedRepair.getRepairDate());
        } else {
            sb.append("\nNo linked repair record yet.");
        }
        taDetails.setText(sb.toString());
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        cmbStatus.setValue("All");
        cmbPriority.setValue("All");
        dpFrom.setValue(null);
        dpTo.setValue(null);
        chkOnlyMine.setSelected(false);
        lblError.setText("");
        taDetails.clear();
        loadAndShowRequests();
    }

    private void refreshView(ArrayList<MaintenanceRequest> list) {
        tblRequests.setItems(FXCollections.observableArrayList(list));

        int pending = 0;
        int inProgress = 0;
        int completed = 0;
        for (MaintenanceRequest r : list) {
            if ("Pending".equals(r.getStatus())) pending++;
            else if ("In Progress".equals(r.getStatus())) inProgress++;
            else if ("Completed".equals(r.getStatus())) completed++;
        }

        lblPending.setText("Pending: " + pending);
        lblInProgress.setText("In Progress: " + inProgress);
        lblCompleted.setText("Completed: " + completed);

        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
        if (pending > 0) chartData.add(new PieChart.Data("Pending (" + pending + ")", pending));
        if (inProgress > 0) chartData.add(new PieChart.Data("In Progress (" + inProgress + ")", inProgress));
        if (completed > 0) chartData.add(new PieChart.Data("Completed (" + completed + ")", completed));
        pieRequestStatus.setData(chartData);
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event, "MaintenanceDashboard.fxml", "Pran Foods - Maintenance Technician Dashboard");
    }
}
