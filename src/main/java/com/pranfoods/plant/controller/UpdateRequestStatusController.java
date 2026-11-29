package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.Machine;
import com.pranfoods.plant.model.MaintenanceRequest;
import com.pranfoods.plant.model.RepairRecord;
import com.pranfoods.plant.util.BinaryFileHelper;
import com.pranfoods.plant.util.SceneSwitcher;
import com.pranfoods.plant.util.Session;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * User 7, Goal 4: Update maintenance request status (Pending -> In Progress -> Completed).
 */
public class UpdateRequestStatusController {

    @FXML private TableView<MaintenanceRequest> tblRequests;
    @FXML private TableColumn<MaintenanceRequest, String> colReqId;
    @FXML private TableColumn<MaintenanceRequest, String> colMachine;
    @FXML private TableColumn<MaintenanceRequest, String> colProblem;
    @FXML private TableColumn<MaintenanceRequest, String> colPriority;
    @FXML private TableColumn<MaintenanceRequest, String> colStatus;
    @FXML private TableColumn<MaintenanceRequest, LocalDate> colDate;

    @FXML private ComboBox<String> cmbNewStatus;
    @FXML private TextArea taRemarks;
    @FXML private Label lblError;
    @FXML private Label lblSuccess;
    @FXML private Hyperlink hlRecordRepair;

    private ArrayList<MaintenanceRequest> allRequests = new ArrayList<MaintenanceRequest>();

    @FXML
    public void initialize() {
        colReqId.setCellValueFactory(new PropertyValueFactory<MaintenanceRequest, String>("requestId"));
        colMachine.setCellValueFactory(new PropertyValueFactory<MaintenanceRequest, String>("machineNameDisplay"));
        colProblem.setCellValueFactory(new PropertyValueFactory<MaintenanceRequest, String>("problemDescription"));
        colPriority.setCellValueFactory(new PropertyValueFactory<MaintenanceRequest, String>("priority"));
        colStatus.setCellValueFactory(new PropertyValueFactory<MaintenanceRequest, String>("status"));
        colDate.setCellValueFactory(new PropertyValueFactory<MaintenanceRequest, LocalDate>("reportedDate"));

        cmbNewStatus.getItems().addAll("In Progress", "Completed");
        hlRecordRepair.setVisible(false);

        loadNonCompletedRequests();
    }

    private void loadNonCompletedRequests() {
        allRequests = BinaryFileHelper.readList("maintenance_requests.bin");
        ArrayList<Machine> machines = BinaryFileHelper.readList("machines.bin");

        ArrayList<MaintenanceRequest> openList = new ArrayList<MaintenanceRequest>();
        for (MaintenanceRequest r : allRequests) {
            for (Machine m : machines) {
                if (m.getMachineId().equals(r.getMachineId())) {
                    r.setMachineNameDisplay(m.getMachineId() + " - " + m.getName());
                    break;
                }
            }
            if (!"Completed".equals(r.getStatus())) {
                openList.add(r);
            }
        }

        tblRequests.setItems(FXCollections.observableArrayList(openList));
        if (openList.isEmpty()) {
            tblRequests.setPlaceholder(new Label("All requests are completed"));
        }
    }

    @FXML
    private void handleUpdate(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");
        hlRecordRepair.setVisible(false);

        MaintenanceRequest selected = tblRequests.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblError.setText("Please select a request from the table.");
            return;
        }

        String newStatus = cmbNewStatus.getValue();
        if (newStatus == null) {
            lblError.setText("Please choose a new status.");
            return;
        }

        String remarks = taRemarks.getText() == null ? "" : taRemarks.getText().trim();
        if (remarks.length() > 200) {
            lblError.setText("Remarks cannot exceed 200 characters.");
            return;
        }

        String currentStatus = selected.getStatus();
        boolean validTransition = ("Pending".equals(currentStatus) && "In Progress".equals(newStatus))
                || ("In Progress".equals(currentStatus) && "Completed".equals(newStatus));
        if (!validTransition) {
            lblError.setText("Invalid transition: a Pending request must be set In Progress first.");
            return;
        }

        if ("In Progress".equals(newStatus)) {
            int inProgressCount = 0;
            for (MaintenanceRequest r : allRequests) {
                if ("In Progress".equals(r.getStatus())) {
                    inProgressCount++;
                }
            }
            if (inProgressCount >= 3) {
                lblError.setText("Warning: Maximum limit of 3 In Progress requests reached. Complete one first.");
                return;
            }
        }

        if ("Completed".equals(newStatus)) {
            ArrayList<RepairRecord> repairs = BinaryFileHelper.readList("repair_records.bin");
            boolean hasRepair = false;
            for (RepairRecord rr : repairs) {
                if (rr.getRequestId().equals(selected.getRequestId())) {
                    hasRepair = true;
                    break;
                }
            }
            if (!hasRepair) {
                lblError.setText("Please record the repair first before completing.");
                hlRecordRepair.setVisible(true);
                Session.setPrefillRequestId(selected.getRequestId());
                return;
            }
        }

        for (MaintenanceRequest r : allRequests) {
            if (r.getRequestId().equals(selected.getRequestId())) {
                r.setStatus(newStatus);
                r.setRemarks(remarks);
                r.setLastUpdated(LocalDateTime.now());
                r.setTimelineNotes(r.getTimelineNotes() + "\n" + LocalDate.now() + " -> " + newStatus);
                break;
            }
        }
        BinaryFileHelper.writeList("maintenance_requests.bin", allRequests);

        syncMachineStatus(selected.getMachineId(), newStatus);

        taRemarks.clear();
        cmbNewStatus.setValue(null);
        lblSuccess.setText("Status updated successfully.");
        loadNonCompletedRequests();
    }

    private void syncMachineStatus(String machineId, String newReqStatus) {
        ArrayList<Machine> machines = BinaryFileHelper.readList("machines.bin");
        if ("In Progress".equals(newReqStatus)) {
            for (Machine m : machines) {
                if (m.getMachineId().equals(machineId)) {
                    m.setStatus("Under Maintenance");
                    break;
                }
            }
        } else if ("Completed".equals(newReqStatus)) {
            boolean otherOpenExists = false;
            for (MaintenanceRequest r : allRequests) {
                if (r.getMachineId().equals(machineId) && !"Completed".equals(r.getStatus())) {
                    otherOpenExists = true;
                    break;
                }
            }
            if (!otherOpenExists) {
                for (Machine m : machines) {
                    if (m.getMachineId().equals(machineId)) {
                        m.setStatus("Running");
                        m.setLastMaintenanceDate(LocalDate.now());
                        break;
                    }
                }
            }
        }
        BinaryFileHelper.writeList("machines.bin", machines);
    }

    @FXML
    private void handleOpenRecordRepair(ActionEvent event) {
        SceneSwitcher.switchScene(event, "RecordRepair.fxml", "User 7 Goal 5 - Record Repair Details");
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event, "MaintenanceDashboard.fxml", "Pran Foods - Maintenance Technician Dashboard");
    }
}
