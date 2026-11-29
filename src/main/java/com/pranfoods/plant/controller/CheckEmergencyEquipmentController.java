package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.Area;
import com.pranfoods.plant.model.EmergencyEquipment;
import com.pranfoods.plant.model.MaintenanceRequest;
import com.pranfoods.plant.model.ReplacementItem;
import com.pranfoods.plant.util.BinaryFileHelper;
import com.pranfoods.plant.util.SceneSwitcher;
import com.pranfoods.plant.util.Session;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * User 8, Goal 8: Check emergency equipment and mark each item as OK, Needs Repair, or Expired.
 */
public class CheckEmergencyEquipmentController {

    @FXML private TableView<EmergencyEquipment> tblEquipment;
    @FXML private TableColumn<EmergencyEquipment, String> colEqId;
    @FXML private TableColumn<EmergencyEquipment, String> colName;
    @FXML private TableColumn<EmergencyEquipment, String> colLocation;
    @FXML private TableColumn<EmergencyEquipment, LocalDate> colExpiry;
    @FXML private TableColumn<EmergencyEquipment, LocalDate> colLastChecked;
    @FXML private TableColumn<EmergencyEquipment, String> colStatus;

    @FXML private ComboBox<String> cmbLocation;
    @FXML private ComboBox<String> cmbStatusFilter;
    @FXML private CheckBox chkExpiringSoon;

    @FXML private Label lblOk;
    @FXML private Label lblNeedsRepair;
    @FXML private Label lblExpired;
    @FXML private PieChart pieEquipment;

    @FXML private RadioButton rbOk;
    @FXML private RadioButton rbNeedsRepair;
    @FXML private RadioButton rbExpired;
    @FXML private ToggleGroup tgStatus;
    @FXML private TextArea taRemark;
    @FXML private Label lblError;
    @FXML private Label lblSuccess;

    private ArrayList<EmergencyEquipment> allEquipment = new ArrayList<EmergencyEquipment>();

    @FXML
    public void initialize() {
        colEqId.setCellValueFactory(new PropertyValueFactory<EmergencyEquipment, String>("equipmentId"));
        colName.setCellValueFactory(new PropertyValueFactory<EmergencyEquipment, String>("equipmentName"));
        colLocation.setCellValueFactory(new PropertyValueFactory<EmergencyEquipment, String>("location"));
        colExpiry.setCellValueFactory(new PropertyValueFactory<EmergencyEquipment, LocalDate>("expiryDate"));
        colLastChecked.setCellValueFactory(new PropertyValueFactory<EmergencyEquipment, LocalDate>("lastCheckedDate"));
        colStatus.setCellValueFactory(new PropertyValueFactory<EmergencyEquipment, String>("status"));

        setupExpiryHighlight();

        cmbLocation.getItems().add("All");
        ArrayList<Area> areas = BinaryFileHelper.readList("areas.bin");
        for (Area a : areas) {
            cmbLocation.getItems().add(a.getAreaName());
        }
        cmbLocation.setValue("All");

        cmbStatusFilter.getItems().addAll("All", "OK", "Needs Repair", "Expired");
        cmbStatusFilter.setValue("All");

        loadEquipment();
    }

    private void setupExpiryHighlight() {
        tblEquipment.setRowFactory(new Callback<TableView<EmergencyEquipment>, TableRow<EmergencyEquipment>>() {
            @Override
            public TableRow<EmergencyEquipment> call(TableView<EmergencyEquipment> tv) {
                return new TableRow<EmergencyEquipment>() {
                    @Override
                    protected void updateItem(EmergencyEquipment item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null || item.getExpiryDate() == null) {
                            setStyle("");
                        } else {
                            LocalDate today = LocalDate.now();
                            if (item.getExpiryDate().isBefore(today)) {
                                setStyle("-fx-background-color: #ffcccc;");
                            } else if (!item.getExpiryDate().isAfter(today.plusDays(30))) {
                                setStyle("-fx-background-color: #fff3cd;");
                            } else {
                                setStyle("");
                            }
                        }
                    }
                };
            }
        });
    }

    private void loadEquipment() {
        allEquipment = BinaryFileHelper.readList("emergency_equipment.bin");
        refreshView(allEquipment);
    }

    @FXML
    private void handleFilter(ActionEvent event) {
        String locFilter = cmbLocation.getValue();
        String statusFilter = cmbStatusFilter.getValue();
        boolean expiringSoon = chkExpiringSoon.isSelected();
        LocalDate today = LocalDate.now();

        ArrayList<EmergencyEquipment> filtered = new ArrayList<EmergencyEquipment>();
        for (EmergencyEquipment eq : allEquipment) {
            if (locFilter != null && !"All".equals(locFilter) && !locFilter.equals(eq.getLocation())) {
                continue;
            }
            if (statusFilter != null && !"All".equals(statusFilter) && !statusFilter.equals(eq.getStatus())) {
                continue;
            }
            if (expiringSoon) {
                if (eq.getExpiryDate() == null || eq.getExpiryDate().isAfter(today.plusDays(30))) {
                    continue;
                }
            }
            filtered.add(eq);
        }
        refreshView(filtered);
    }

    @FXML
    private void handleSaveCheck(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");

        EmergencyEquipment selected = tblEquipment.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblError.setText("Please select an equipment row first.");
            return;
        }
        if (tgStatus.getSelectedToggle() == null) {
            lblError.setText("Please choose OK, Needs Repair, or Expired.");
            return;
        }
        String newStatus = ((RadioButton) tgStatus.getSelectedToggle()).getText();

        String remark = taRemark.getText() == null ? "" : taRemark.getText().trim();
        if (remark.length() > 150) {
            lblError.setText("Remark cannot exceed 150 characters.");
            return;
        }
        if ("Needs Repair".equals(newStatus) && remark.isEmpty()) {
            lblError.setText("Remark is required when marking an item as Needs Repair.");
            return;
        }

        if ("OK".equals(newStatus) && selected.getExpiryDate() != null
                && selected.getExpiryDate().isBefore(LocalDate.now())) {
            lblError.setText("This item is expired and cannot be marked OK.");
            return;
        }

        String officerId = Session.getCurrentUser() != null ? Session.getCurrentUser().getUserId() : "800001";
        for (EmergencyEquipment eq : allEquipment) {
            if (eq.getEquipmentId().equals(selected.getEquipmentId())) {
                eq.setStatus(newStatus);
                eq.setRemark(remark);
                eq.setLastCheckedDate(LocalDate.now());
                eq.setCheckedBy(officerId);
                break;
            }
        }
        BinaryFileHelper.writeList("emergency_equipment.bin", allEquipment);

        if ("Needs Repair".equals(newStatus)) {
            ArrayList<MaintenanceRequest> reqs = BinaryFileHelper.readList("maintenance_requests.bin");
            String reqId = BinaryFileHelper.generateId("MR", reqs.size() + 1);
            BinaryFileHelper.appendObject("maintenance_requests.bin", new MaintenanceRequest(
                    reqId, selected.getEquipmentId(),
                    "Emergency equipment needs repair (" + selected.getEquipmentName() + " at "
                    + selected.getLocation() + "): " + remark,
                    "High", "Pending", LocalDate.now(), officerId, "Auto-created from Safety Check"
            ));
        } else if ("Expired".equals(newStatus)) {
            BinaryFileHelper.appendObject("replacement_list.bin", new ReplacementItem(
                    selected.getEquipmentId(), selected.getEquipmentName(), selected.getLocation(),
                    selected.getExpiryDate(), LocalDate.now(), "Pending Replacement"
            ));
        }

        lblSuccess.setText("Equipment check saved successfully.");
        if (tgStatus.getSelectedToggle() != null) {
            tgStatus.getSelectedToggle().setSelected(false);
        }
        taRemark.clear();
        loadEquipment();
    }

    private void refreshView(ArrayList<EmergencyEquipment> list) {
        tblEquipment.setItems(FXCollections.observableArrayList(list));

        int ok = 0;
        int needsRepair = 0;
        int expired = 0;
        for (EmergencyEquipment eq : list) {
            if ("OK".equals(eq.getStatus())) ok++;
            else if ("Needs Repair".equals(eq.getStatus())) needsRepair++;
            else if ("Expired".equals(eq.getStatus())) expired++;
        }

        lblOk.setText("OK: " + ok);
        lblNeedsRepair.setText("Needs Repair: " + needsRepair);
        lblExpired.setText("Expired: " + expired);

        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
        if (ok > 0) chartData.add(new PieChart.Data("OK (" + ok + ")", ok));
        if (needsRepair > 0) chartData.add(new PieChart.Data("Needs Repair (" + needsRepair + ")", needsRepair));
        if (expired > 0) chartData.add(new PieChart.Data("Expired (" + expired + ")", expired));
        pieEquipment.setData(chartData);
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event, "SafetyDashboard.fxml", "Pran Foods - Safety Officer Dashboard");
    }
}
