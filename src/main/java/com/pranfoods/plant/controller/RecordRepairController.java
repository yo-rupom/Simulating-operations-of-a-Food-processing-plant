package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.LowStockItem;
import com.pranfoods.plant.model.Machine;
import com.pranfoods.plant.model.MaintenanceRequest;
import com.pranfoods.plant.model.PartUsage;
import com.pranfoods.plant.model.RepairRecord;
import com.pranfoods.plant.model.SparePart;
import com.pranfoods.plant.util.BinaryFileHelper;
import com.pranfoods.plant.util.SceneSwitcher;
import com.pranfoods.plant.util.Session;
import com.pranfoods.plant.util.ValidationHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * User 7, Goal 5: Record details of a repair performed on a machine.
 */
public class RecordRepairController {

    @FXML private ComboBox<MaintenanceRequest> cmbRequest;
    @FXML private TextArea taRepair;
    @FXML private ComboBox<SparePart> cmbPart;
    @FXML private TextField txtQuantity;
    @FXML private TextField txtCost;
    @FXML private DatePicker dpRepairDate;
    @FXML private TextArea taRemarks;

    @FXML private TableView<PartUsage> tblPartsUsed;
    @FXML private TableColumn<PartUsage, String> colPartId;
    @FXML private TableColumn<PartUsage, String> colPartName;
    @FXML private TableColumn<PartUsage, Integer> colPartQty;

    @FXML private Button btnSaveRepair;
    @FXML private Label lblError;
    @FXML private Label lblSuccess;

    private ObservableList<PartUsage> selectedParts = FXCollections.observableArrayList();
    private ArrayList<SparePart> allSpareParts = new ArrayList<SparePart>();

    @FXML
    public void initialize() {
        colPartId.setCellValueFactory(new PropertyValueFactory<PartUsage, String>("partId"));
        colPartName.setCellValueFactory(new PropertyValueFactory<PartUsage, String>("partName"));
        colPartQty.setCellValueFactory(new PropertyValueFactory<PartUsage, Integer>("quantityUsed"));
        tblPartsUsed.setItems(selectedParts);

        dpRepairDate.setValue(LocalDate.now());
        loadFormData();
    }

    private void loadFormData() {
        cmbRequest.getItems().clear();
        ArrayList<MaintenanceRequest> requests = BinaryFileHelper.readList("maintenance_requests.bin");
        String prefillId = Session.getPrefillRequestId();
        MaintenanceRequest preselected = null;

        for (MaintenanceRequest r : requests) {
            if ("In Progress".equals(r.getStatus())) {
                cmbRequest.getItems().add(r);
                if (prefillId != null && prefillId.equals(r.getRequestId())) {
                    preselected = r;
                }
            }
        }
        Session.setPrefillRequestId(null);

        if (cmbRequest.getItems().isEmpty()) {
            lblError.setText("No request is currently In Progress");
            btnSaveRepair.setDisable(true);
        } else {
            btnSaveRepair.setDisable(false);
            if (preselected != null) {
                cmbRequest.setValue(preselected);
            }
        }

        allSpareParts = BinaryFileHelper.readList("spare_parts.bin");
        cmbPart.getItems().clear();
        cmbPart.getItems().addAll(allSpareParts);
    }

    @FXML
    private void handleAddPart(ActionEvent event) {
        lblError.setText("");
        SparePart part = cmbPart.getValue();
        if (part == null) {
            lblError.setText("Please select a spare part to add.");
            return;
        }

        int qty = ValidationHelper.parsePositiveInt(txtQuantity.getText());
        if (qty <= 0) {
            lblError.setText("Part quantity must be a positive integer.");
            return;
        }

        int alreadyAdded = 0;
        for (PartUsage pu : selectedParts) {
            if (pu.getPartId().equals(part.getPartId())) {
                alreadyAdded += pu.getQuantityUsed();
            }
        }

        if (alreadyAdded + qty > part.getQuantity()) {
            lblError.setText("Insufficient stock of " + part.getPartName() + ". Available: " + part.getQuantity());
            return;
        }

        boolean merged = false;
        for (PartUsage pu : selectedParts) {
            if (pu.getPartId().equals(part.getPartId())) {
                pu.setQuantityUsed(pu.getQuantityUsed() + qty);
                tblPartsUsed.refresh();
                merged = true;
                break;
            }
        }
        if (!merged) {
            selectedParts.add(new PartUsage(part.getPartId(), part.getPartName(), qty));
        }

        txtQuantity.clear();
        cmbPart.setValue(null);
        Session.setUnsavedChanges(true);
    }

    @FXML
    private void handleSaveRepair(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");

        MaintenanceRequest req = cmbRequest.getValue();
        if (req == null) {
            lblError.setText("Please select an In Progress maintenance request.");
            return;
        }

        String workDone = taRepair.getText() == null ? "" : taRepair.getText().trim();
        if (workDone.length() < 10 || workDone.length() > 300) {
            lblError.setText("Repair description must be between 10 and 300 characters.");
            return;
        }

        double cost = ValidationHelper.parseNonNegativeDecimalMax2(txtCost.getText());
        if (cost < 0) {
            lblError.setText("Cost must be a number >= 0 with at most 2 decimal places.");
            return;
        }

        LocalDate repairDate = dpRepairDate.getValue();
        if (repairDate == null) {
            lblError.setText("Please select a valid repair date.");
            return;
        }
        if (repairDate.isAfter(LocalDate.now())) {
            lblError.setText("Repair date cannot be in the future.");
            return;
        }
        if (req.getReportedDate() != null && repairDate.isBefore(req.getReportedDate())) {
            lblError.setText("Repair date cannot be earlier than the request date (" + req.getReportedDate() + ").");
            return;
        }

        // Re-verify stock against latest spare_parts.bin
        allSpareParts = BinaryFileHelper.readList("spare_parts.bin");
        for (PartUsage pu : selectedParts) {
            for (SparePart sp : allSpareParts) {
                if (sp.getPartId().equals(pu.getPartId()) && pu.getQuantityUsed() > sp.getQuantity()) {
                    lblError.setText("Insufficient stock of " + sp.getPartName() + ". Available: " + sp.getQuantity());
                    return;
                }
            }
        }

        ArrayList<RepairRecord> repairs = BinaryFileHelper.readList("repair_records.bin");
        String repairId = BinaryFileHelper.generateId("RP", repairs.size() + 1);
        String techId = Session.getCurrentUser() != null ? Session.getCurrentUser().getUserId() : "700001";
        String remarks = taRemarks.getText() == null ? "" : taRemarks.getText().trim();
        ArrayList<PartUsage> partsListCopy = new ArrayList<PartUsage>(selectedParts);

        RepairRecord record = new RepairRecord(repairId, req.getRequestId(), req.getMachineId(),
                workDone, partsListCopy, cost, repairDate, techId, remarks);

        if (!BinaryFileHelper.appendObject("repair_records.bin", record)) {
            lblError.setText("Failed to save repair record.");
            return;
        }

        // Deduct spare parts and flag low stock if needed
        StringBuilder lowStockWarning = new StringBuilder();
        ArrayList<LowStockItem> lowStockList = BinaryFileHelper.readList("low_stock.bin");

        for (PartUsage pu : selectedParts) {
            for (SparePart sp : allSpareParts) {
                if (sp.getPartId().equals(pu.getPartId())) {
                    sp.setQuantity(sp.getQuantity() - pu.getQuantityUsed());
                    sp.setLastUpdated(LocalDate.now());
                    if (sp.getQuantity() <= sp.getReorderLevel()) {
                        if (lowStockWarning.length() > 0) lowStockWarning.append(", ");
                        lowStockWarning.append(sp.getPartName()).append(" (").append(sp.getQuantity()).append(" left)");
                        lowStockList.add(new LowStockItem(sp.getPartId(), sp.getPartName(), "Spare Part",
                                sp.getQuantity(), sp.getReorderLevel(), LocalDate.now()));
                    }
                    break;
                }
            }
        }
        BinaryFileHelper.writeList("spare_parts.bin", allSpareParts);
        if (lowStockWarning.length() > 0) {
            BinaryFileHelper.writeList("low_stock.bin", lowStockList);
            SceneSwitcher.showAlert(javafx.scene.control.Alert.AlertType.WARNING, "Low Stock Warning",
                    "The following parts are at or below reorder level: " + lowStockWarning.toString());
        }

        Session.setUnsavedChanges(false);
        lblSuccess.setText("Repair recorded successfully (" + repairId + ")");

        boolean markCompleted = SceneSwitcher.showYesNoConfirmation("Complete Request",
                "Repair recorded successfully. Mark request " + req.getRequestId() + " as Completed?");
        if (markCompleted) {
            ArrayList<MaintenanceRequest> allRequests = BinaryFileHelper.readList("maintenance_requests.bin");
            for (MaintenanceRequest r : allRequests) {
                if (r.getRequestId().equals(req.getRequestId())) {
                    r.setStatus("Completed");
                    r.setLastUpdated(LocalDateTime.now());
                    r.setTimelineNotes(r.getTimelineNotes() + "\n" + LocalDate.now() + " -> Completed after " + repairId);
                    break;
                }
            }
            BinaryFileHelper.writeList("maintenance_requests.bin", allRequests);

            boolean otherOpen = false;
            for (MaintenanceRequest r : allRequests) {
                if (r.getMachineId().equals(req.getMachineId()) && !"Completed".equals(r.getStatus())) {
                    otherOpen = true;
                    break;
                }
            }
            if (!otherOpen) {
                ArrayList<Machine> machines = BinaryFileHelper.readList("machines.bin");
                for (Machine m : machines) {
                    if (m.getMachineId().equals(req.getMachineId())) {
                        m.setStatus("Running");
                        m.setLastMaintenanceDate(repairDate);
                        break;
                    }
                }
                BinaryFileHelper.writeList("machines.bin", machines);
            }
        }

        clearForm();
        loadFormData();
    }

    private void clearForm() {
        cmbRequest.setValue(null);
        taRepair.clear();
        cmbPart.setValue(null);
        txtQuantity.clear();
        txtCost.clear();
        dpRepairDate.setValue(LocalDate.now());
        taRemarks.clear();
        selectedParts.clear();
    }

    @FXML
    private void handleBack(ActionEvent event) {
        Session.setUnsavedChanges(false);
        SceneSwitcher.switchScene(event, "MaintenanceDashboard.fxml", "Pran Foods - Maintenance Technician Dashboard");
    }
}
