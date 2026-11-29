package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.Area;
import com.pranfoods.plant.model.Hazard;
import com.pranfoods.plant.model.SafetyInspection;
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
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * User 8, Goal 2: View previous safety inspections, filter them, and compute overall pass rate.
 */
public class ViewInspectionsController {

    @FXML private TableView<SafetyInspection> tblInspections;
    @FXML private TableColumn<SafetyInspection, String> colId;
    @FXML private TableColumn<SafetyInspection, LocalDate> colDate;
    @FXML private TableColumn<SafetyInspection, String> colArea;
    @FXML private TableColumn<SafetyInspection, String> colResult;
    @FXML private TableColumn<SafetyInspection, String> colNotes;
    @FXML private TableColumn<SafetyInspection, String> colInspector;

    @FXML private ComboBox<String> cmbArea;
    @FXML private RadioButton rbAll;
    @FXML private RadioButton rbPass;
    @FXML private RadioButton rbMinor;
    @FXML private RadioButton rbFail;
    @FXML private ToggleGroup tgFilter;
    @FXML private DatePicker dpFrom;
    @FXML private DatePicker dpTo;
    @FXML private CheckBox chkLast30Days;

    @FXML private Label lblPass;
    @FXML private Label lblMinor;
    @FXML private Label lblFail;
    @FXML private Label lblPassRate;
    @FXML private Label lblError;
    @FXML private PieChart pieResults;
    @FXML private TextArea taDetails;

    private ArrayList<SafetyInspection> allInspections = new ArrayList<SafetyInspection>();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<SafetyInspection, String>("inspectionId"));
        colDate.setCellValueFactory(new PropertyValueFactory<SafetyInspection, LocalDate>("inspectionDate"));
        colArea.setCellValueFactory(new PropertyValueFactory<SafetyInspection, String>("area"));
        colResult.setCellValueFactory(new PropertyValueFactory<SafetyInspection, String>("result"));
        colNotes.setCellValueFactory(new PropertyValueFactory<SafetyInspection, String>("notes"));
        colInspector.setCellValueFactory(new PropertyValueFactory<SafetyInspection, String>("inspectorName"));

        setupRowColors();

        cmbArea.getItems().add("All");
        ArrayList<Area> areas = BinaryFileHelper.readList("areas.bin");
        for (Area a : areas) {
            cmbArea.getItems().add(a.getAreaName());
        }
        cmbArea.setValue("All");
        rbAll.setSelected(true);

        allInspections = BinaryFileHelper.readList("safety_inspections.bin");
        sortLatestFirst(allInspections);

        if (allInspections.isEmpty()) {
            tblInspections.setPlaceholder(new Label("No safety inspections recorded yet"));
        }
        refreshTableAndStats(allInspections);
    }

    private void setupRowColors() {
        tblInspections.setRowFactory(new Callback<TableView<SafetyInspection>, TableRow<SafetyInspection>>() {
            @Override
            public TableRow<SafetyInspection> call(TableView<SafetyInspection> tv) {
                return new TableRow<SafetyInspection>() {
                    @Override
                    protected void updateItem(SafetyInspection item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setStyle("");
                        } else if ("Fail".equals(item.getResult())) {
                            setStyle("-fx-background-color: #ffcccc;");
                        } else if ("Minor Issues".equals(item.getResult())) {
                            setStyle("-fx-background-color: #fff3cd;");
                        } else {
                            setStyle("");
                        }
                    }
                };
            }
        });
    }

    private void sortLatestFirst(ArrayList<SafetyInspection> list) {
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = i + 1; j < list.size(); j++) {
                LocalDate d1 = list.get(i).getInspectionDate();
                LocalDate d2 = list.get(j).getInspectionDate();
                if (d1 != null && d2 != null && d2.isAfter(d1)) {
                    SafetyInspection temp = list.get(i);
                    list.set(i, list.get(j));
                    list.set(j, temp);
                }
            }
        }
    }

    @FXML
    private void handleLast30DaysToggle(ActionEvent event) {
        if (chkLast30Days.isSelected()) {
            dpFrom.setValue(LocalDate.now().minusDays(30));
            dpTo.setValue(LocalDate.now());
            dpFrom.setDisable(true);
            dpTo.setDisable(true);
        } else {
            dpFrom.setValue(null);
            dpTo.setValue(null);
            dpFrom.setDisable(false);
            dpTo.setDisable(false);
        }
        handleFilter(event);
    }

    @FXML
    private void handleFilter(ActionEvent event) {
        lblError.setText("");
        LocalDate from = dpFrom.getValue();
        LocalDate to = dpTo.getValue();
        LocalDate today = LocalDate.now();

        if (!chkLast30Days.isSelected()) {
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
        }

        String areaFilter = cmbArea.getValue();
        String resultFilter = "All";
        if (rbPass.isSelected()) resultFilter = "Pass";
        else if (rbMinor.isSelected()) resultFilter = "Minor Issues";
        else if (rbFail.isSelected()) resultFilter = "Fail";

        boolean last30 = chkLast30Days.isSelected();
        LocalDate cutoff30 = today.minusDays(30);

        ArrayList<SafetyInspection> filtered = new ArrayList<SafetyInspection>();
        for (SafetyInspection si : allInspections) {
            if (areaFilter != null && !"All".equals(areaFilter) && !areaFilter.equals(si.getArea())) {
                continue;
            }
            if (!"All".equals(resultFilter) && !resultFilter.equals(si.getResult())) {
                continue;
            }
            if (last30) {
                if (si.getInspectionDate() == null || si.getInspectionDate().isBefore(cutoff30) || si.getInspectionDate().isAfter(today)) {
                    continue;
                }
            } else {
                if (from != null && si.getInspectionDate() != null && si.getInspectionDate().isBefore(from)) {
                    continue;
                }
                if (to != null && si.getInspectionDate() != null && si.getInspectionDate().isAfter(to)) {
                    continue;
                }
            }
            filtered.add(si);
        }

        if (filtered.isEmpty()) {
            tblInspections.setPlaceholder(new Label("No inspections match the filter"));
        }
        refreshTableAndStats(filtered);
    }

    @FXML
    private void handleViewDetails(ActionEvent event) {
        SafetyInspection selected = tblInspections.getSelectionModel().getSelectedItem();
        if (selected == null) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "No Selection", "Please select an inspection row first.");
            return;
        }

        ArrayList<Hazard> hazards = BinaryFileHelper.readList("hazards.bin");
        StringBuilder linked = new StringBuilder();
        for (Hazard h : hazards) {
            if (h.getLocation().equals(selected.getArea()) && selected.getInspectionDate().equals(h.getReportedDate())) {
                linked.append(h.getHazardId()).append(" (").append(h.getHazardType()).append(" - ").append(h.getStatus()).append(")\n");
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Inspection ID: ").append(selected.getInspectionId()).append("\n");
        sb.append("Date: ").append(selected.getInspectionDate()).append(" | Area: ").append(selected.getArea()).append("\n");
        sb.append("Result: ").append(selected.getResult()).append("\n");
        sb.append("Inspector: ").append(selected.getInspectorName()).append(" (").append(selected.getInspectorId()).append(")\n");
        sb.append("Notes: ").append(selected.getNotes()).append("\n");
        sb.append("Linked Hazards: ").append(linked.length() == 0 ? "None" : "\n" + linked.toString());
        taDetails.setText(sb.toString());
    }

    private void refreshTableAndStats(ArrayList<SafetyInspection> list) {
        tblInspections.setItems(FXCollections.observableArrayList(list));

        int pass = 0;
        int minor = 0;
        int fail = 0;
        for (SafetyInspection si : list) {
            if ("Pass".equals(si.getResult())) pass++;
            else if ("Minor Issues".equals(si.getResult())) minor++;
            else if ("Fail".equals(si.getResult())) fail++;
        }

        double passRate = list.isEmpty() ? 0.0 : ((double) pass / list.size()) * 100.0;
        lblPass.setText("Pass: " + pass);
        lblMinor.setText("Minor Issues: " + minor);
        lblFail.setText("Fail: " + fail);
        lblPassRate.setText("Pass Rate: " + String.format("%.1f", passRate) + "%");

        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
        if (pass > 0) chartData.add(new PieChart.Data("Pass (" + pass + ")", pass));
        if (minor > 0) chartData.add(new PieChart.Data("Minor (" + minor + ")", minor));
        if (fail > 0) chartData.add(new PieChart.Data("Fail (" + fail + ")", fail));
        pieResults.setData(chartData);
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event, "SafetyDashboard.fxml", "Pran Foods - Safety Officer Dashboard");
    }
}
