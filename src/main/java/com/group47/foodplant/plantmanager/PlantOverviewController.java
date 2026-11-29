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
 * PlantOverviewController implements User-1 Goal-1:
 * Consolidated view of production, inventory, machines, quality, and safety KPIs.
 */
public class PlantOverviewController {

    @FXML
    private Label lblProductionKpi;
    @FXML
    private Label lblInventoryKpi;
    @FXML
    private Label lblMachinesKpi;
    @FXML
    private Label lblQualityKpi;
    @FXML
    private Label lblSafetyKpi;

    @FXML
    private ComboBox<String> cmbPeriod;

    @FXML
    private RadioButton rbMachines;
    @FXML
    private RadioButton rbQuality;
    @FXML
    private RadioButton rbInventory;

    @FXML
    private PieChart chartDistribution;

    @FXML
    private TableView<AttentionItem> tblAttention;
    @FXML
    private TableColumn<AttentionItem, String> colItem;
    @FXML
    private TableColumn<AttentionItem, String> colArea;
    @FXML
    private TableColumn<AttentionItem, String> colSeverity;
    @FXML
    private TableColumn<AttentionItem, String> colSince;

    @FXML
    private Label lblDetailInfo;

    private ToggleGroup chartToggleGroup;

    @FXML
    public void initialize() {
        // Setup TableView columns using textbook PropertyValueFactory
        colItem.setCellValueFactory(new PropertyValueFactory<AttentionItem, String>("item"));
        colArea.setCellValueFactory(new PropertyValueFactory<AttentionItem, String>("area"));
        colSeverity.setCellValueFactory(new PropertyValueFactory<AttentionItem, String>("severity"));
        colSince.setCellValueFactory(new PropertyValueFactory<AttentionItem, String>("since"));

        // Setup ComboBox
        cmbPeriod.setItems(FXCollections.observableArrayList("Today", "This Week", "This Month"));
        cmbPeriod.setValue("This Month");

        // Setup ToggleGroup for Chart RadioButtons
        chartToggleGroup = new ToggleGroup();
        rbMachines.setToggleGroup(chartToggleGroup);
        rbQuality.setToggleGroup(chartToggleGroup);
        rbInventory.setToggleGroup(chartToggleGroup);
        rbMachines.setSelected(true);

        lblDetailInfo.setText("Select an item above to view details.");

        // Load all data
        loadDashboardData();
    }

    @FXML
    public void handleRefresh(ActionEvent event) {
        loadDashboardData();
    }

    @FXML
    public void handlePeriodChange(ActionEvent event) {
        loadDashboardData();
    }

    @FXML
    public void handleChartCategoryChange(ActionEvent event) {
        updatePieChart();
    }

    @FXML
    public void handleViewDetails(ActionEvent event) {
        AttentionItem selected = tblAttention.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Selection Required");
            alert.setHeaderText(null);
            alert.setContentText("Select an item first from the Attention Items table.");
            alert.showAndWait();
            return;
        }

        lblDetailInfo.setText("Item: " + selected.getItem() + "\n" +
                "Area: " + selected.getArea() + " | Severity: " + selected.getSeverity() + " | Since: " + selected.getSince() + "\n" +
                "Description: " + selected.getDescription() + "\n" +
                "Responsible Person: " + selected.getResponsiblePerson());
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

    private void loadDashboardData() {
        ArrayList<Batch> batches = FileHelper.readList("batches.bin");
        ArrayList<Material> materials = FileHelper.readList("materials.bin");
        ArrayList<Machine> machines = FileHelper.readList("machines.bin");
        ArrayList<Incident> incidents = FileHelper.readList("incidents.bin");
        ArrayList<BatchQCDecision> qcRecords = FileHelper.readList("qc_records.bin");

        // 1. Calculate Production KPIs
        int totalUnits = 0;
        int runningBatches = 0;
        int completedBatches = 0;
        for (int i = 0; i < batches.size(); i++) {
            Batch b = batches.get(i);
            totalUnits += b.getActualQty();
            if ("Running".equalsIgnoreCase(b.getStatus())) {
                runningBatches++;
            } else if ("Stocked".equalsIgnoreCase(b.getStatus()) || "QC Approved".equalsIgnoreCase(b.getStatus())) {
                completedBatches++;
            }
        }
        lblProductionKpi.setText(totalUnits + " units | Running: " + runningBatches + ", Completed: " + completedBatches);

        // 2. Inventory KPI
        int lowStockCount = 0;
        for (int i = 0; i < materials.size(); i++) {
            Material m = materials.get(i);
            if (m.isLowStock()) {
                lowStockCount++;
            }
        }
        lblInventoryKpi.setText(materials.size() + " materials (" + lowStockCount + " Low/Short)");

        // 3. Machines KPI
        int availableMachines = 0;
        int runningMachines = 0;
        int faultyMachines = 0;
        int maintMachines = 0;
        for (int i = 0; i < machines.size(); i++) {
            Machine m = machines.get(i);
            if ("Available".equalsIgnoreCase(m.getStatus())) availableMachines++;
            else if ("Running".equalsIgnoreCase(m.getStatus())) runningMachines++;
            else if ("Faulty".equalsIgnoreCase(m.getStatus())) faultyMachines++;
            else if ("Under Maintenance".equalsIgnoreCase(m.getStatus())) maintMachines++;
        }
        lblMachinesKpi.setText("Available: " + availableMachines + ", Running: " + runningMachines + ", Faulty: " + faultyMachines);

        // 4. Quality KPI
        int approvedQc = 0;
        int rejectedQc = 0;
        for (int i = 0; i < qcRecords.size(); i++) {
            BatchQCDecision q = qcRecords.get(i);
            if ("Approved".equalsIgnoreCase(q.getDecision())) approvedQc++;
            else if ("Rejected".equalsIgnoreCase(q.getDecision())) rejectedQc++;
        }
        int totalQc = approvedQc + rejectedQc;
        double passRate = totalQc > 0 ? ((double) approvedQc / totalQc) * 100 : 100.0;
        lblQualityKpi.setText(String.format("%.1f%% Pass Rate (%d Decisions)", passRate, totalQc));

        // 5. Safety KPI
        int openIncidents = 0;
        for (int i = 0; i < incidents.size(); i++) {
            Incident inc = incidents.get(i);
            if (!"Closed".equalsIgnoreCase(inc.getStatus())) {
                openIncidents++;
            }
        }
        lblSafetyKpi.setText(openIncidents + " Open Incidents");

        // 6. Build Attention Items table
        ObservableList<AttentionItem> attentionList = FXCollections.observableArrayList();

        // Add low stock materials
        for (int i = 0; i < materials.size(); i++) {
            Material m = materials.get(i);
            if (m.isLowStock()) {
                attentionList.add(new AttentionItem(
                        m.getName(),
                        m.getStorageLocation(),
                        "Warning",
                        "Current: " + m.getQuantity() + " " + m.getUnit(),
                        "Material stock fell below threshold (" + m.getMinimumStock() + " " + m.getUnit() + ")",
                        "Supply Chain Officer"
                ));
            }
        }

        // Add faulty or maintenance machines
        for (int i = 0; i < machines.size(); i++) {
            Machine m = machines.get(i);
            if ("Faulty".equalsIgnoreCase(m.getStatus()) || "Under Maintenance".equalsIgnoreCase(m.getStatus())) {
                attentionList.add(new AttentionItem(
                        m.getName(),
                        m.getLocation(),
                        "Critical",
                        m.getNextMaintenanceDate(),
                        m.getDowntimeReason() + " (Downtime: " + m.getDowntimeHours() + " hrs)",
                        "Maintenance Technician"
                ));
            }
        }

        // Add open incidents
        for (int i = 0; i < incidents.size(); i++) {
            Incident inc = incidents.get(i);
            if (!"Closed".equalsIgnoreCase(inc.getStatus())) {
                attentionList.add(new AttentionItem(
                        inc.getCategory() + " Incident (" + inc.getIncidentId() + ")",
                        inc.getLocation(),
                        inc.getSeverity(),
                        inc.getOccurredAt(),
                        inc.getDescription(),
                        inc.getReporter()
                ));
            }
        }

        tblAttention.setItems(attentionList);

        // Update PieChart
        updatePieChart();
    }

    private void updatePieChart() {
        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();

        if (rbMachines.isSelected()) {
            ArrayList<Machine> machines = FileHelper.readList("machines.bin");
            int avail = 0, run = 0, faulty = 0, maint = 0;
            for (int i = 0; i < machines.size(); i++) {
                Machine m = machines.get(i);
                if ("Available".equalsIgnoreCase(m.getStatus())) avail++;
                else if ("Running".equalsIgnoreCase(m.getStatus())) run++;
                else if ("Faulty".equalsIgnoreCase(m.getStatus())) faulty++;
                else if ("Under Maintenance".equalsIgnoreCase(m.getStatus())) maint++;
            }
            chartData.add(new PieChart.Data("Available (" + avail + ")", avail));
            chartData.add(new PieChart.Data("Running (" + run + ")", run));
            chartData.add(new PieChart.Data("Faulty (" + faulty + ")", faulty));
            chartData.add(new PieChart.Data("Maintenance (" + maint + ")", maint));
            chartDistribution.setTitle("Machines by Status");

        } else if (rbQuality.isSelected()) {
            ArrayList<Batch> batches = FileHelper.readList("batches.bin");
            int approved = 0, rejected = 0, awaiting = 0;
            for (int i = 0; i < batches.size(); i++) {
                Batch b = batches.get(i);
                if ("QC Approved".equalsIgnoreCase(b.getStatus())) approved++;
                else if ("QC Rejected".equalsIgnoreCase(b.getStatus())) rejected++;
                else awaiting++;
            }
            chartData.add(new PieChart.Data("Approved (" + approved + ")", approved));
            chartData.add(new PieChart.Data("Rejected (" + rejected + ")", rejected));
            chartData.add(new PieChart.Data("In Progress/Awaiting (" + awaiting + ")", awaiting));
            chartDistribution.setTitle("Batches by Quality Result");

        } else if (rbInventory.isSelected()) {
            ArrayList<Material> materials = FileHelper.readList("materials.bin");
            int sufficient = 0, low = 0;
            for (int i = 0; i < materials.size(); i++) {
                Material m = materials.get(i);
                if (m.isLowStock()) low++;
                else sufficient++;
            }
            chartData.add(new PieChart.Data("Sufficient (" + sufficient + ")", sufficient));
            chartData.add(new PieChart.Data("Low Stock (" + low + ")", low));
            chartDistribution.setTitle("Materials Stock Level");
        }

        chartDistribution.setData(chartData);
    }
}
