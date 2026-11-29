package com.group47.foodplant.qualitycontrol;

import com.group47.foodplant.auth.SessionData;
import com.group47.foodplant.model.Batch;
import com.group47.foodplant.model.BatchTest;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * PerformQualityTestsController implements User-2 Goal-4:
 * Performing laboratory tests (weight, pH, moisture, appearance score) on batch samples.
 */
public class PerformQualityTestsController {

    @FXML
    private TableView<Batch> tblPendingTests;
    @FXML
    private TableColumn<Batch, String> colBatchId;
    @FXML
    private TableColumn<Batch, String> colProduct;
    @FXML
    private TableColumn<Batch, Integer> colQuantity;
    @FXML
    private TableColumn<Batch, String> colStatus;

    @FXML
    private Label lblSelectedBatch;

    @FXML
    private TextField txtSampleCount;
    @FXML
    private TextField txtNetWeight;
    @FXML
    private TextField txtPh;
    @FXML
    private TextField txtMoisture;
    @FXML
    private TextField txtAppearanceScore;
    @FXML
    private TextField txtRemarks;

    @FXML
    private Label lblTestVerdict;
    @FXML
    private PieChart chartTestResults;

    @FXML
    private Label lblMessage;

    private String calculatedVerdict = "";

    @FXML
    public void initialize() {
        colBatchId.setCellValueFactory(new PropertyValueFactory<Batch, String>("batchId"));
        colProduct.setCellValueFactory(new PropertyValueFactory<Batch, String>("product"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<Batch, Integer>("actualQty"));
        colStatus.setCellValueFactory(new PropertyValueFactory<Batch, String>("status"));

        lblSelectedBatch.setText("Select a batch from the table and click 'Start Testing'.");
        lblTestVerdict.setText("Verdict: Pending Calculation");
        lblMessage.setText("");

        loadBatches();
    }

    private void loadBatches() {
        ArrayList<Batch> all = FileHelper.readList("batches.bin");
        ObservableList<Batch> pending = FXCollections.observableArrayList();

        for (int i = 0; i < all.size(); i++) {
            Batch b = all.get(i);
            if ("Inspected - Pending Tests".equalsIgnoreCase(b.getStatus())) {
                pending.add(b);
            }
        }

        tblPendingTests.setItems(pending);
        if (pending.isEmpty()) {
            lblMessage.setText("No batches currently awaiting quality tests.");
        }
    }

    @FXML
    public void handleStartTesting(ActionEvent event) {
        Batch selected = tblPendingTests.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Selection Required");
            alert.setHeaderText(null);
            alert.setContentText("Select a batch first from the table.");
            alert.showAndWait();
            return;
        }

        lblSelectedBatch.setText("Testing Batch: " + selected.getBatchId() + " (" + selected.getProduct() + ") | Qty: " + selected.getActualQty());

        // Fill standard realistic values
        txtSampleCount.setText("10");
        txtNetWeight.setText("250.0");
        txtPh.setText("4.2");
        txtMoisture.setText("9.5");
        txtAppearanceScore.setText("5");
        txtRemarks.setText("Laboratory test batch passed internal QC criteria.");
        lblTestVerdict.setText("Sample values loaded. Click 'Calculate Results'.");
    }

    @FXML
    public void handleCalculateResults(ActionEvent event) {
        int sampleCount = 0;
        double netWeight = 0;
        double ph = 0;
        double moisture = 0;
        int appScore = 0;

        try {
            sampleCount = Integer.parseInt(txtSampleCount.getText().trim());
            netWeight = Double.parseDouble(txtNetWeight.getText().trim());
            ph = Double.parseDouble(txtPh.getText().trim());
            moisture = Double.parseDouble(txtMoisture.getText().trim());
            appScore = Integer.parseInt(txtAppearanceScore.getText().trim());

            if (sampleCount <= 0 || appScore < 1 || appScore > 5) {
                lblTestVerdict.setText("Error: Appearance score must be 1 to 5 and sample count > 0.");
                return;
            }
        } catch (NumberFormatException e) {
            lblTestVerdict.setText("Error: Please enter valid numbers in all test fields.");
            return;
        }

        int within = 0;
        int outside = 0;

        // Weight check: 240g - 260g
        if (netWeight >= 240.0 && netWeight <= 260.0) within++;
        else outside++;

        // pH check: 3.5 - 5.5
        if (ph >= 3.5 && ph <= 5.5) within++;
        else outside++;

        // Moisture: <= 12.0%
        if (moisture <= 12.0) within++;
        else outside++;

        // Appearance >= 3
        if (appScore >= 3) within++;
        else outside++;

        calculatedVerdict = (outside == 0) ? "Pass" : "Fail";
        lblTestVerdict.setText("Verdict: " + calculatedVerdict + " (" + within + " params passed, " + outside + " failed)");

        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
        chartData.add(new PieChart.Data("Within Limits (" + within + ")", within));
        chartData.add(new PieChart.Data("Outside Limits (" + outside + ")", outside));
        chartTestResults.setData(chartData);
        chartTestResults.setTitle("Batch Test Parameters");
    }

    @FXML
    public void handleSaveTestResults(ActionEvent event) {
        Batch selected = tblPendingTests.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblMessage.setText("Error: Please select a batch first.");
            return;
        }

        if (calculatedVerdict.isEmpty()) {
            lblMessage.setText("Error: Please calculate results first before saving.");
            return;
        }

        int sampleCount = Integer.parseInt(txtSampleCount.getText().trim());
        double netWeight = Double.parseDouble(txtNetWeight.getText().trim());
        double ph = Double.parseDouble(txtPh.getText().trim());
        double moisture = Double.parseDouble(txtMoisture.getText().trim());
        int appScore = Integer.parseInt(txtAppearanceScore.getText().trim());
        String remarks = txtRemarks.getText() != null ? txtRemarks.getText().trim() : "";

        String officerId = SessionData.getCurrentSession() != null ? SessionData.getCurrentSession().getUserId() : "100002";
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        String testId = "BT-TST-" + System.currentTimeMillis() % 10000;

        BatchTest bt = new BatchTest(testId, selected.getBatchId(), sampleCount, netWeight, ph, moisture, appScore, calculatedVerdict, officerId, timeStr, remarks);

        ArrayList<BatchTest> testList = FileHelper.readList("quality_tests.bin");
        testList.add(bt);
        FileHelper.writeList("quality_tests.bin", testList);

        // Update batch status to "Tested - Pass" or "Tested - Fail"
        String newStatus = "Pass".equalsIgnoreCase(calculatedVerdict) ? "Tested - Pass" : "Tested - Fail";
        ArrayList<Batch> allBatches = FileHelper.readList("batches.bin");
        for (int i = 0; i < allBatches.size(); i++) {
            Batch b = allBatches.get(i);
            if (b.getBatchId().equalsIgnoreCase(selected.getBatchId())) {
                b.setStatus(newStatus);
                b.setRemarks(remarks);
                break;
            }
        }
        FileHelper.writeList("batches.bin", allBatches);

        lblMessage.setText("Test results saved! Batch status updated to: " + newStatus);
        loadBatches();
    }

    @FXML
    public void handleBackToDashboard(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/group47/foodplant/qualitycontrol/QualityControlDashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Quality Control Officer Dashboard");
            stage.setScene(new Scene(root, 950, 650));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
