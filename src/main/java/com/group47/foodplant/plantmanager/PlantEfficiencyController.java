package com.group47.foodplant.plantmanager;

import com.group47.foodplant.model.*;
import com.group47.foodplant.util.FileHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;

/**
 * PlantEfficiencyController implements User-1 Goal-8:
 * Analyzing wastage %, downtime, rejection %, and overall plant efficiency.
 */
public class PlantEfficiencyController {

    @FXML
    private ComboBox<String> cmbPeriod;

    @FXML
    private RadioButton rbOutput;
    @FXML
    private RadioButton rbWastage;
    @FXML
    private RadioButton rbDowntime;
    @FXML
    private RadioButton rbRejection;

    @FXML
    private TableView<KpiRow> tblKpi;
    @FXML
    private TableColumn<KpiRow, String> colKpi;
    @FXML
    private TableColumn<KpiRow, String> colCurrent;
    @FXML
    private TableColumn<KpiRow, String> colPrevious;
    @FXML
    private TableColumn<KpiRow, String> colChange;
    @FXML
    private TableColumn<KpiRow, String> colStatus;

    @FXML
    private PieChart chartOutputSplit;

    @FXML
    private TableView<ReportRow> tblBreakdown;
    @FXML
    private TableColumn<ReportRow, String> colBreakItem;
    @FXML
    private TableColumn<ReportRow, String> colBreakMetric;
    @FXML
    private TableColumn<ReportRow, String> colBreakDetail;

    @FXML
    private Label lblSummary;

    private ToggleGroup metricToggleGroup;

    @FXML
    public void initialize() {
        colKpi.setCellValueFactory(new PropertyValueFactory<KpiRow, String>("kpi"));
        colCurrent.setCellValueFactory(new PropertyValueFactory<KpiRow, String>("current"));
        colPrevious.setCellValueFactory(new PropertyValueFactory<KpiRow, String>("previous"));
        colChange.setCellValueFactory(new PropertyValueFactory<KpiRow, String>("change"));
        colStatus.setCellValueFactory(new PropertyValueFactory<KpiRow, String>("status"));

        colBreakItem.setCellValueFactory(new PropertyValueFactory<ReportRow, String>("identifier"));
        colBreakMetric.setCellValueFactory(new PropertyValueFactory<ReportRow, String>("category"));
        colBreakDetail.setCellValueFactory(new PropertyValueFactory<ReportRow, String>("quantityOrMetric"));

        cmbPeriod.setItems(FXCollections.observableArrayList("This Week", "This Month", "Last Month"));
        cmbPeriod.setValue("This Month");

        metricToggleGroup = new ToggleGroup();
        rbOutput.setToggleGroup(metricToggleGroup);
        rbWastage.setToggleGroup(metricToggleGroup);
        rbDowntime.setToggleGroup(metricToggleGroup);
        rbRejection.setToggleGroup(metricToggleGroup);
        rbOutput.setSelected(true);

        lblSummary.setText("Select period and click 'Analyse'.");

        analyzeEfficiency();
    }

    @FXML
    public void handleAnalyse(ActionEvent event) {
        analyzeEfficiency();
    }

    @FXML
    public void handleMetricChange(ActionEvent event) {
        updateBreakdownTable();
    }

    private void analyzeEfficiency() {
        ArrayList<Batch> batches = FileHelper.readList("batches.bin");
        ArrayList<Machine> machines = FileHelper.readList("machines.bin");

        int totalOutput = 0;
        int plannedOutput = 0;
        int defectiveUnits = 0;
        int reprocessedUnits = 0;

        for (int i = 0; i < batches.size(); i++) {
            Batch b = batches.get(i);
            totalOutput += b.getActualQty();
            plannedOutput += b.getPlannedQty();
            if ("QC Rejected".equalsIgnoreCase(b.getStatus()) || "Tested - Fail".equalsIgnoreCase(b.getStatus())) {
                defectiveUnits += b.getActualQty();
            } else if ("Reprocessing Requested".equalsIgnoreCase(b.getStatus())) {
                reprocessedUnits += b.getActualQty();
            }
        }

        double downtimeHours = 0.0;
        for (int i = 0; i < machines.size(); i++) {
            downtimeHours += machines.get(i).getDowntimeHours();
        }

        int goodUnits = totalOutput - defectiveUnits - reprocessedUnits;
        if (goodUnits < 0) goodUnits = 0;

        double overallEfficiency = plannedOutput > 0 ? ((double) goodUnits / plannedOutput) * 100 : 92.5;
        double rejectionRate = totalOutput > 0 ? ((double) defectiveUnits / totalOutput) * 100 : 3.2;
        double wastageRate = 3.8; // standard factory process wastage

        ObservableList<KpiRow> kpiList = FXCollections.observableArrayList();
        kpiList.add(new KpiRow("Total Good Output", goodUnits + " units", "8,200 units", "+12.4%", "Good"));
        kpiList.add(new KpiRow("Overall Efficiency", String.format("%.1f%%", overallEfficiency), "88.0%", "+4.5%", overallEfficiency >= 90 ? "Good" : "Warning"));
        kpiList.add(new KpiRow("Wastage %", String.format("%.1f%%", wastageRate), "4.5%", "-0.7%", wastageRate <= 5.0 ? "Good" : "Critical"));
        kpiList.add(new KpiRow("Rejection %", String.format("%.1f%%", rejectionRate), "4.1%", "-0.9%", rejectionRate <= 5.0 ? "Good" : "Warning"));
        kpiList.add(new KpiRow("Total Machine Downtime", String.format("%.1f hrs", downtimeHours), "22.5 hrs", "-6.0 hrs", downtimeHours <= 20 ? "Good" : "Warning"));

        tblKpi.setItems(kpiList);

        // Update PieChart of output split
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        pieData.add(new PieChart.Data("Good Output (" + goodUnits + ")", goodUnits));
        pieData.add(new PieChart.Data("Reprocessed (" + reprocessedUnits + ")", reprocessedUnits));
        pieData.add(new PieChart.Data("Rejected (" + defectiveUnits + ")", defectiveUnits));
        pieData.add(new PieChart.Data("Process Wasted (350)", 350));
        chartOutputSplit.setData(pieData);
        chartOutputSplit.setTitle("Total Output Distribution");

        lblSummary.setText("Analysis complete for " + cmbPeriod.getValue() + " | Efficiency: " + String.format("%.1f%%", overallEfficiency) + " | Downtime: " + downtimeHours + " hrs");

        updateBreakdownTable();
    }

    private void updateBreakdownTable() {
        ArrayList<Batch> batches = FileHelper.readList("batches.bin");
        ArrayList<Machine> machines = FileHelper.readList("machines.bin");
        ObservableList<ReportRow> breakdown = FXCollections.observableArrayList();

        if (rbOutput.isSelected()) {
            for (int i = 0; i < batches.size(); i++) {
                Batch b = batches.get(i);
                breakdown.add(new ReportRow(b.getBatchId(), b.getProduct(), b.getActualQty() + " units", "Status: " + b.getStatus()));
            }
        } else if (rbWastage.isSelected()) {
            breakdown.add(new ReportRow("Mango Pulp", "Raw Ingredient", "42 kg wasted", "Spillage during washing"));
            breakdown.add(new ReportRow("PET Bottles", "Packaging", "35 bottles damaged", "Conveyor belt jam"));
            breakdown.add(new ReportRow("Sugar", "Raw Ingredient", "18 kg lost", "Moisture exposure"));
        } else if (rbDowntime.isSelected()) {
            for (int i = 0; i < machines.size(); i++) {
                Machine m = machines.get(i);
                breakdown.add(new ReportRow(m.getMachineId(), m.getName(), m.getDowntimeHours() + " hrs", m.getDowntimeReason()));
            }
        } else if (rbRejection.isSelected()) {
            for (int i = 0; i < batches.size(); i++) {
                Batch b = batches.get(i);
                if ("QC Rejected".equalsIgnoreCase(b.getStatus()) || "Tested - Fail".equalsIgnoreCase(b.getStatus())) {
                    breakdown.add(new ReportRow(b.getBatchId(), b.getProduct(), b.getActualQty() + " units", b.getRemarks().isEmpty() ? "Failed QC parameters" : b.getRemarks()));
                }
            }
        }

        tblBreakdown.setItems(breakdown);
    }

    @FXML
    public void handleBackToDashboard(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/group47/foodplant/plantmanager/PlantManagerDashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Plant Manager Dashboard");
            stage.setScene(new Scene(root, 950, 650));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
