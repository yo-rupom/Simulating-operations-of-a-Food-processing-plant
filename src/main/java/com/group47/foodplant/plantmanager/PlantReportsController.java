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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * PlantReportsController implements User-1 Goal-5:
 * Generating cross-functional reports, filtering exceptions, and saving report snapshots.
 */
public class PlantReportsController {

    @FXML
    private ComboBox<String> cmbReportType;
    @FXML
    private ComboBox<String> cmbFromMonth;
    @FXML
    private ComboBox<String> cmbToMonth;
    @FXML
    private CheckBox chkExceptionsOnly;

    @FXML
    private TableView<ReportRow> tblReport;
    @FXML
    private TableColumn<ReportRow, String> colIdentifier;
    @FXML
    private TableColumn<ReportRow, String> colCategory;
    @FXML
    private TableColumn<ReportRow, String> colQuantity;
    @FXML
    private TableColumn<ReportRow, String> colStatus;

    @FXML
    private PieChart chartReport;
    @FXML
    private TextField txtSnapshotTitle;
    @FXML
    private Label lblReportStatus;

    @FXML
    private TableView<PlantReport> tblSavedSnapshots;
    @FXML
    private TableColumn<PlantReport, String> colSnapTitle;
    @FXML
    private TableColumn<PlantReport, String> colSnapType;
    @FXML
    private TableColumn<PlantReport, String> colSnapPeriod;
    @FXML
    private TableColumn<PlantReport, String> colSnapDate;

    private ObservableList<ReportRow> allRows;

    @FXML
    public void initialize() {
        colIdentifier.setCellValueFactory(new PropertyValueFactory<ReportRow, String>("identifier"));
        colCategory.setCellValueFactory(new PropertyValueFactory<ReportRow, String>("category"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<ReportRow, String>("quantityOrMetric"));
        colStatus.setCellValueFactory(new PropertyValueFactory<ReportRow, String>("statusOrRemark"));

        colSnapTitle.setCellValueFactory(new PropertyValueFactory<PlantReport, String>("title"));
        colSnapType.setCellValueFactory(new PropertyValueFactory<PlantReport, String>("type"));
        colSnapPeriod.setCellValueFactory(new PropertyValueFactory<PlantReport, String>("period"));
        colSnapDate.setCellValueFactory(new PropertyValueFactory<PlantReport, String>("generatedAt"));

        cmbReportType.setItems(FXCollections.observableArrayList("Production", "Inventory", "Quality", "Maintenance", "Safety"));
        cmbReportType.setValue("Production");

        cmbFromMonth.setItems(FXCollections.observableArrayList("October 2026", "November 2026", "December 2026"));
        cmbFromMonth.setValue("November 2026");

        cmbToMonth.setItems(FXCollections.observableArrayList("November 2026", "December 2026"));
        cmbToMonth.setValue("November 2026");

        lblReportStatus.setText("Choose parameters and click 'Generate Report'.");

        loadSavedSnapshots();
        generateReportData();
    }

    @FXML
    public void handleGenerateReport(ActionEvent event) {
        generateReportData();
    }

    private void generateReportData() {
        String type = cmbReportType.getValue();
        if (type == null) return;

        allRows = FXCollections.observableArrayList();
        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();

        if ("Production".equalsIgnoreCase(type)) {
            ArrayList<Batch> batches = FileHelper.readList("batches.bin");
            int pass = 0, fail = 0, running = 0;
            for (int i = 0; i < batches.size(); i++) {
                Batch b = batches.get(i);
                allRows.add(new ReportRow(b.getBatchId(), b.getProduct(), b.getActualQty() + " units", b.getStatus()));
                if ("QC Approved".equalsIgnoreCase(b.getStatus()) || "Tested - Pass".equalsIgnoreCase(b.getStatus())) pass++;
                else if ("QC Rejected".equalsIgnoreCase(b.getStatus()) || "Tested - Fail".equalsIgnoreCase(b.getStatus())) fail++;
                else running++;
            }
            chartData.add(new PieChart.Data("Approved/Passed (" + pass + ")", pass));
            chartData.add(new PieChart.Data("Rejected/Failed (" + fail + ")", fail));
            chartData.add(new PieChart.Data("In-Progress (" + running + ")", running));
            chartReport.setTitle("Batches by Quality Status");

        } else if ("Inventory".equalsIgnoreCase(type)) {
            ArrayList<Material> materials = FileHelper.readList("materials.bin");
            int low = 0, normal = 0;
            for (int i = 0; i < materials.size(); i++) {
                Material m = materials.get(i);
                allRows.add(new ReportRow(m.getMaterialId(), m.getName(), m.getQuantity() + " " + m.getUnit(), m.isLowStock() ? "Low Stock" : "Sufficient"));
                if (m.isLowStock()) low++;
                else normal++;
            }
            chartData.add(new PieChart.Data("Sufficient (" + normal + ")", normal));
            chartData.add(new PieChart.Data("Low Stock (" + low + ")", low));
            chartReport.setTitle("Materials Inventory Status");

        } else if ("Quality".equalsIgnoreCase(type)) {
            ArrayList<BatchQCDecision> qc = FileHelper.readList("qc_records.bin");
            int app = 0, rej = 0;
            for (int i = 0; i < qc.size(); i++) {
                BatchQCDecision q = qc.get(i);
                allRows.add(new ReportRow(q.getDecisionId(), "Batch: " + q.getBatchId(), q.getQuantity() + " units", q.getDecision()));
                if ("Approved".equalsIgnoreCase(q.getDecision())) app++;
                else rej++;
            }
            chartData.add(new PieChart.Data("Approved (" + app + ")", app));
            chartData.add(new PieChart.Data("Rejected (" + rej + ")", rej));
            chartReport.setTitle("Quality Inspection Decisions");

        } else if ("Maintenance".equalsIgnoreCase(type)) {
            ArrayList<Machine> machines = FileHelper.readList("machines.bin");
            int avail = 0, issues = 0;
            for (int i = 0; i < machines.size(); i++) {
                Machine m = machines.get(i);
                allRows.add(new ReportRow(m.getMachineId(), m.getName(), m.getDowntimeHours() + " hrs downtime", m.getStatus()));
                if ("Faulty".equalsIgnoreCase(m.getStatus()) || "Under Maintenance".equalsIgnoreCase(m.getStatus())) issues++;
                else avail++;
            }
            chartData.add(new PieChart.Data("Operational (" + avail + ")", avail));
            chartData.add(new PieChart.Data("Faulty/Maintenance (" + issues + ")", issues));
            chartReport.setTitle("Machinery Health Status");

        } else if ("Safety".equalsIgnoreCase(type)) {
            ArrayList<Incident> incidents = FileHelper.readList("incidents.bin");
            int crit = 0, normal = 0;
            for (int i = 0; i < incidents.size(); i++) {
                Incident inc = incidents.get(i);
                allRows.add(new ReportRow(inc.getIncidentId(), inc.getCategory(), inc.getSeverity(), inc.getStatus()));
                if ("Critical".equalsIgnoreCase(inc.getSeverity()) || "High".equalsIgnoreCase(inc.getSeverity())) crit++;
                else normal++;
            }
            chartData.add(new PieChart.Data("High/Critical (" + crit + ")", crit));
            chartData.add(new PieChart.Data("Normal/Medium (" + normal + ")", normal));
            chartReport.setTitle("Incident Severity Breakdown");
        }

        applyExceptionsFilter();
        chartReport.setData(chartData);
        lblReportStatus.setText("Report generated for " + type + " (" + allRows.size() + " total records).");
    }

    @FXML
    public void handleToggleExceptions(ActionEvent event) {
        applyExceptionsFilter();
    }

    private void applyExceptionsFilter() {
        if (allRows == null) return;
        if (chkExceptionsOnly.isSelected()) {
            ObservableList<ReportRow> exceptions = FXCollections.observableArrayList();
            for (int i = 0; i < allRows.size(); i++) {
                ReportRow r = allRows.get(i);
                String status = r.getStatusOrRemark().toLowerCase();
                String metric = r.getQuantityOrMetric().toLowerCase();
                if (status.contains("low") || status.contains("fail") || status.contains("reject") ||
                        status.contains("faulty") || status.contains("critical") || status.contains("high") ||
                        metric.contains("critical")) {
                    exceptions.add(r);
                }
            }
            tblReport.setItems(exceptions);
        } else {
            tblReport.setItems(allRows);
        }
    }

    @FXML
    public void handleSaveSnapshot(ActionEvent event) {
        String title = txtSnapshotTitle.getText() != null ? txtSnapshotTitle.getText().trim() : "";
        if (title.isEmpty()) {
            lblReportStatus.setText("Error: Please enter a snapshot title.");
            return;
        }

        String type = cmbReportType.getValue();
        String period = cmbFromMonth.getValue();
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        int total = allRows != null ? allRows.size() : 0;
        int exc = tblReport.getItems() != null ? tblReport.getItems().size() : 0;

        PlantReport snap = new PlantReport(title, type, period, today, "Summary of " + type + " for " + period, total, exc);

        ArrayList<PlantReport> reports = FileHelper.readList("reports.bin");
        reports.add(snap);
        FileHelper.writeList("reports.bin", reports);

        txtSnapshotTitle.clear();
        loadSavedSnapshots();
        lblReportStatus.setText("Snapshot '" + title + "' saved successfully!");
    }

    private void loadSavedSnapshots() {
        ArrayList<PlantReport> reports = FileHelper.readList("reports.bin");
        ObservableList<PlantReport> obsList = FXCollections.observableArrayList();
        for (int i = 0; i < reports.size(); i++) {
            obsList.add(reports.get(i));
        }
        tblSavedSnapshots.setItems(obsList);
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
