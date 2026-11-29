package com.group47.foodplant.plantmanager;

import com.group47.foodplant.model.Batch;
import com.group47.foodplant.model.PerformanceRow;
import com.group47.foodplant.model.ProductionTarget;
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
 * ProductionPerformanceController implements User-1 Goal-4:
 * Comparing actual batch production against set targets.
 */
public class ProductionPerformanceController {

    @FXML
    private ComboBox<String> cmbProduct;
    @FXML
    private RadioButton rbDaily;
    @FXML
    private RadioButton rbWeekly;
    @FXML
    private ComboBox<String> cmbMonth;

    @FXML
    private CheckBox chkUnderperformingOnly;

    @FXML
    private TableView<PerformanceRow> tblPerformance;
    @FXML
    private TableColumn<PerformanceRow, String> colPeriod;
    @FXML
    private TableColumn<PerformanceRow, Integer> colTarget;
    @FXML
    private TableColumn<PerformanceRow, Integer> colActual;
    @FXML
    private TableColumn<PerformanceRow, Integer> colDifference;
    @FXML
    private TableColumn<PerformanceRow, Double> colAchievement;

    @FXML
    private PieChart chartAchieved;
    @FXML
    private Label lblSummary;
    @FXML
    private Label lblContributingBatches;

    private ToggleGroup periodToggleGroup;
    private ObservableList<PerformanceRow> allRows;

    @FXML
    public void initialize() {
        colPeriod.setCellValueFactory(new PropertyValueFactory<PerformanceRow, String>("period"));
        colTarget.setCellValueFactory(new PropertyValueFactory<PerformanceRow, Integer>("target"));
        colActual.setCellValueFactory(new PropertyValueFactory<PerformanceRow, Integer>("actual"));
        colDifference.setCellValueFactory(new PropertyValueFactory<PerformanceRow, Integer>("difference"));
        colAchievement.setCellValueFactory(new PropertyValueFactory<PerformanceRow, Double>("achievementPercent"));

        periodToggleGroup = new ToggleGroup();
        rbDaily.setToggleGroup(periodToggleGroup);
        rbWeekly.setToggleGroup(periodToggleGroup);
        rbDaily.setSelected(true);

        cmbMonth.setItems(FXCollections.observableArrayList("November 2026", "December 2026"));
        cmbMonth.setValue("November 2026");

        lblSummary.setText("Select filters and click 'Show Performance'.");
        lblContributingBatches.setText("");

        loadProductsWithTargets();
    }

    private void loadProductsWithTargets() {
        ArrayList<ProductionTarget> targets = FileHelper.readList("targets.bin");
        ObservableList<String> products = FXCollections.observableArrayList();

        for (int i = 0; i < targets.size(); i++) {
            String pName = targets.get(i).getProduct();
            if (!products.contains(pName)) {
                products.add(pName);
            }
        }

        cmbProduct.setItems(products);
        if (!products.isEmpty()) {
            cmbProduct.setValue(products.get(0));
        }
    }

    @FXML
    public void handleShowPerformance(ActionEvent event) {
        String product = cmbProduct.getValue();
        if (product == null || product.isEmpty()) {
            lblSummary.setText("Please select a product first.");
            return;
        }

        String periodType = rbDaily.isSelected() ? "Daily" : "Weekly";
        ArrayList<ProductionTarget> targets = FileHelper.readList("targets.bin");
        ArrayList<Batch> batches = FileHelper.readList("batches.bin");

        // Find targets for selected product
        int targetQty = 0;
        for (int i = 0; i < targets.size(); i++) {
            ProductionTarget t = targets.get(i);
            if (t.getProduct().equalsIgnoreCase(product) && t.getPeriodType().equalsIgnoreCase(periodType) && "Active".equalsIgnoreCase(t.getStatus())) {
                targetQty = t.getTargetQuantity();
                break;
            }
        }
        if (targetQty == 0) {
            targetQty = 4000; // fallback standard capacity target
        }

        // Sum actual output for this product
        int totalActual = 0;
        for (int i = 0; i < batches.size(); i++) {
            Batch b = batches.get(i);
            if (b.getProduct().equalsIgnoreCase(product)) {
                totalActual += b.getActualQty();
            }
        }

        allRows = FXCollections.observableArrayList();
        int diff = totalActual - targetQty;
        double achPercent = targetQty > 0 ? ((double) totalActual / targetQty) * 100 : 0.0;

        PerformanceRow row1 = new PerformanceRow(periodType + " Target (" + cmbMonth.getValue() + ")", targetQty, totalActual, diff, Math.round(achPercent * 10.0) / 10.0);
        allRows.add(row1);

        applyFilter();

        // Update PieChart of Achieved vs Remaining
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        pieData.add(new PieChart.Data("Achieved (" + totalActual + ")", totalActual));
        int remaining = targetQty > totalActual ? targetQty - totalActual : 0;
        pieData.add(new PieChart.Data("Remaining (" + remaining + ")", remaining));
        chartAchieved.setData(pieData);
        chartAchieved.setTitle("Achieved vs Remaining Quantity");

        lblSummary.setText("Total Target: " + targetQty + " units | Total Actual: " + totalActual + " units | Achievement: " + String.format("%.1f%%", achPercent));
    }

    @FXML
    public void handleFilterToggle(ActionEvent event) {
        applyFilter();
    }

    private void applyFilter() {
        if (allRows == null) return;
        if (chkUnderperformingOnly.isSelected()) {
            ObservableList<PerformanceRow> filtered = FXCollections.observableArrayList();
            for (int i = 0; i < allRows.size(); i++) {
                if (allRows.get(i).getAchievementPercent() < 100.0) {
                    filtered.add(allRows.get(i));
                }
            }
            tblPerformance.setItems(filtered);
        } else {
            tblPerformance.setItems(allRows);
        }
    }

    @FXML
    public void handleViewContributingBatches(ActionEvent event) {
        String product = cmbProduct.getValue();
        if (product == null) return;

        ArrayList<Batch> batches = FileHelper.readList("batches.bin");
        StringBuilder sb = new StringBuilder("Contributing Batches for " + product + ":\n");
        int count = 0;

        for (int i = 0; i < batches.size(); i++) {
            Batch b = batches.get(i);
            if (b.getProduct().equalsIgnoreCase(product)) {
                sb.append("• ").append(b.getBatchId())
                        .append(" | Supervisor: ").append(b.getSupervisorId())
                        .append(" | Actual Qty: ").append(b.getActualQty())
                        .append(" | Status: ").append(b.getStatus()).append("\n");
                count++;
            }
        }

        if (count == 0) {
            sb.append("No batches recorded for this product yet.");
        }
        lblContributingBatches.setText(sb.toString());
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
