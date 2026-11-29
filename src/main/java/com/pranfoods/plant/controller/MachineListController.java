package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.Machine;
import com.pranfoods.plant.model.MaintenanceRequest;
import com.pranfoods.plant.util.BinaryFileHelper;
import com.pranfoods.plant.util.SceneSwitcher;
import com.pranfoods.plant.util.ValidationHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * User 7, Goal 1: View, filter, sort, and inspect all plant machines.
 */
public class MachineListController {

    @FXML private TableView<Machine> tblMachines;
    @FXML private TableColumn<Machine, String> colId;
    @FXML private TableColumn<Machine, String> colName;
    @FXML private TableColumn<Machine, String> colLine;
    @FXML private TableColumn<Machine, String> colLocation;
    @FXML private TableColumn<Machine, String> colStatus;
    @FXML private TableColumn<Machine, LocalDate> colLastMaint;
    @FXML private TableColumn<Machine, LocalDate> colNextDue;

    @FXML private Label lblTotal;
    @FXML private Label lblRunning;
    @FXML private Label lblMaintenance;
    @FXML private Label lblFaulty;
    @FXML private Label lblError;
    @FXML private Label lblMessage;

    @FXML private PieChart pieStatus;
    @FXML private ComboBox<String> cmbStatus;
    @FXML private RadioButton rbById;
    @FXML private RadioButton rbByName;
    @FXML private ToggleGroup tgSearch;
    @FXML private CheckBox chkOverdueOnly;
    @FXML private TextField txtSearch;
    @FXML private TextArea taDetails;

    private ArrayList<Machine> allMachines = new ArrayList<Machine>();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<Machine, String>("machineId"));
        colName.setCellValueFactory(new PropertyValueFactory<Machine, String>("name"));
        colLine.setCellValueFactory(new PropertyValueFactory<Machine, String>("productionLine"));
        colLocation.setCellValueFactory(new PropertyValueFactory<Machine, String>("location"));
        colStatus.setCellValueFactory(new PropertyValueFactory<Machine, String>("status"));
        colLastMaint.setCellValueFactory(new PropertyValueFactory<Machine, LocalDate>("lastMaintenanceDate"));
        colNextDue.setCellValueFactory(new PropertyValueFactory<Machine, LocalDate>("nextMaintenanceDueDate"));

        setupRowColors();

        cmbStatus.getItems().addAll("All", "Running", "Idle", "Under Maintenance", "Faulty");
        cmbStatus.setValue("All");
        rbById.setSelected(true);

        allMachines = BinaryFileHelper.readList("machines.bin");
        tblMachines.setPlaceholder(new Label("Click Search or Reset to view machine records."));
        tblMachines.setItems(FXCollections.observableArrayList());
        updateSummaryAndChart(new ArrayList<Machine>());
    }

    private void setupRowColors() {
        tblMachines.setRowFactory(new Callback<TableView<Machine>, TableRow<Machine>>() {
            @Override
            public TableRow<Machine> call(TableView<Machine> tableView) {
                return new TableRow<Machine>() {
                    @Override
                    protected void updateItem(Machine item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setStyle("");
                        } else if ("Faulty".equals(item.getStatus())) {
                            setStyle("-fx-background-color: #ffcccc;");
                        } else if ("Under Maintenance".equals(item.getStatus())) {
                            setStyle("-fx-background-color: #fff3cd;");
                        } else if ("Running".equals(item.getStatus())) {
                            setStyle("-fx-background-color: #d4edda;");
                        } else {
                            setStyle("");
                        }
                    }
                };
            }
        });
    }

    @FXML
    private void handleSearch(ActionEvent event) {
        lblError.setText("");
        String keyword = txtSearch.getText() == null ? "" : txtSearch.getText().trim();

        if (!ValidationHelper.isValidSearchText(keyword)) {
            lblError.setText("Only letters, digits, spaces, and hyphen allowed (max 30 chars)");
            return;
        }

        String selectedStatus = cmbStatus.getValue();
        boolean overdueOnly = chkOverdueOnly.isSelected();
        boolean searchById = rbById.isSelected();
        LocalDate today = LocalDate.now();

        ArrayList<Machine> filtered = new ArrayList<Machine>();
        for (Machine m : allMachines) {
            if (selectedStatus != null && !"All".equals(selectedStatus)) {
                if (!selectedStatus.equals(m.getStatus())) {
                    continue;
                }
            }
            if (overdueOnly) {
                if (m.getNextMaintenanceDueDate() == null || !m.getNextMaintenanceDueDate().isBefore(today)) {
                    continue;
                }
            }
            if (!keyword.isEmpty()) {
                String lower = keyword.toLowerCase();
                if (searchById) {
                    if (!m.getMachineId().toLowerCase().contains(lower)) {
                        continue;
                    }
                } else {
                    if (!m.getName().toLowerCase().contains(lower)) {
                        continue;
                    }
                }
            }
            filtered.add(m);
        }

        if (filtered.isEmpty()) {
            tblMachines.setPlaceholder(new Label("No machines match your search"));
        }
        refreshTableAndStats(filtered);
        lblMessage.setText("Matches found: " + filtered.size());
    }

    @FXML
    private void handleResetFilter(ActionEvent event) {
        cmbStatus.setValue("All");
        rbById.setSelected(true);
        chkOverdueOnly.setSelected(false);
        txtSearch.clear();
        lblError.setText("");
        lblMessage.setText("");
        tblMachines.getItems().clear();
        tblMachines.setPlaceholder(new Label("Click Search to view machine records."));
        updateSummaryAndChart(new ArrayList<Machine>());
        taDetails.clear();
    }

    @FXML
    private void handleViewDetails(ActionEvent event) {
        Machine selected = tblMachines.getSelectionModel().getSelectedItem();
        if (selected == null) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a machine row first.");
            return;
        }

        ArrayList<MaintenanceRequest> requests = BinaryFileHelper.readList("maintenance_requests.bin");
        int openCount = 0;
        for (MaintenanceRequest r : requests) {
            if (r.getMachineId().equals(selected.getMachineId())
                    && ("Pending".equals(r.getStatus()) || "In Progress".equals(r.getStatus()))) {
                openCount++;
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Machine ID: ").append(selected.getMachineId()).append("\n");
        sb.append("Name: ").append(selected.getName()).append("\n");
        sb.append("Line / Location: ").append(selected.getProductionLine()).append(" | ").append(selected.getLocation()).append("\n");
        sb.append("Status: ").append(selected.getStatus()).append("\n");
        sb.append("Installation Date: ").append(selected.getInstallationDate()).append("\n");
        sb.append("Specification: ").append(selected.getSpecification()).append("\n");
        sb.append("Open Maintenance Requests: ").append(openCount);
        taDetails.setText(sb.toString());
    }

    private void refreshTableAndStats(ArrayList<Machine> list) {
        ObservableList<Machine> obs = FXCollections.observableArrayList(list);
        tblMachines.setItems(obs);
        updateSummaryAndChart(list);
    }

    private void updateSummaryAndChart(ArrayList<Machine> list) {
        int running = 0;
        int maint = 0;
        int faulty = 0;
        int idle = 0;

        for (Machine m : list) {
            if ("Running".equals(m.getStatus())) {
                running++;
            } else if ("Under Maintenance".equals(m.getStatus())) {
                maint++;
            } else if ("Faulty".equals(m.getStatus())) {
                faulty++;
            } else {
                idle++;
            }
        }

        lblTotal.setText("Total: " + list.size());
        lblRunning.setText("Running: " + running);
        lblMaintenance.setText("Under Maint: " + maint);
        lblFaulty.setText("Faulty: " + faulty);

        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
        if (running > 0) chartData.add(new PieChart.Data("Running (" + running + ")", running));
        if (idle > 0) chartData.add(new PieChart.Data("Idle (" + idle + ")", idle));
        if (maint > 0) chartData.add(new PieChart.Data("Under Maint (" + maint + ")", maint));
        if (faulty > 0) chartData.add(new PieChart.Data("Faulty (" + faulty + ")", faulty));
        pieStatus.setData(chartData);
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event, "MaintenanceDashboard.fxml", "Pran Foods - Maintenance Technician Dashboard");
    }
}
