package com.group47.foodplant.qualitycontrol;

import com.group47.foodplant.auth.SessionData;
import com.group47.foodplant.model.Batch;
import com.group47.foodplant.model.BatchInspection;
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
 * InspectBatchesController implements User-2 Goal-3:
 * Physical inspection of production batches with sampling plan and defect count.
 */
public class InspectBatchesController {

    @FXML
    private TableView<Batch> tblBatches;
    @FXML
    private TableColumn<Batch, String> colBatchId;
    @FXML
    private TableColumn<Batch, String> colProduct;
    @FXML
    private TableColumn<Batch, Integer> colActualQty;
    @FXML
    private TableColumn<Batch, String> colSupervisor;
    @FXML
    private TableColumn<Batch, String> colStatus;

    @FXML
    private Label lblSelectedBatch;

    @FXML
    private RadioButton rbInProcess;
    @FXML
    private RadioButton rbFinalInspection;

    @FXML
    private ComboBox<String> cmbSamplingPlan;
    @FXML
    private TextField txtSampleSize;

    @FXML
    private CheckBox chkAppearance;
    @FXML
    private CheckBox chkColour;
    @FXML
    private CheckBox chkOdour;
    @FXML
    private CheckBox chkSeal;
    @FXML
    private CheckBox chkLabel;
    @FXML
    private CheckBox chkForeignMatter;

    @FXML
    private TextField txtDefects;
    @FXML
    private Label lblVerdict;
    @FXML
    private PieChart chartDefects;

    @FXML
    private Label lblMessage;

    private ToggleGroup inspTypeGroup;

    @FXML
    public void initialize() {
        colBatchId.setCellValueFactory(new PropertyValueFactory<Batch, String>("batchId"));
        colProduct.setCellValueFactory(new PropertyValueFactory<Batch, String>("product"));
        colActualQty.setCellValueFactory(new PropertyValueFactory<Batch, Integer>("actualQty"));
        colSupervisor.setCellValueFactory(new PropertyValueFactory<Batch, String>("supervisorId"));
        colStatus.setCellValueFactory(new PropertyValueFactory<Batch, String>("status"));

        inspTypeGroup = new ToggleGroup();
        rbInProcess.setToggleGroup(inspTypeGroup);
        rbFinalInspection.setToggleGroup(inspTypeGroup);
        rbFinalInspection.setSelected(true);

        cmbSamplingPlan.setItems(FXCollections.observableArrayList("5%", "10%", "Custom"));
        cmbSamplingPlan.setValue("10%");

        lblSelectedBatch.setText("Select a batch from the table and click 'Start Inspection'.");
        lblVerdict.setText("Verdict: Pending");
        lblMessage.setText("");

        loadBatches();
    }

    private void loadBatches() {
        ArrayList<Batch> all = FileHelper.readList("batches.bin");
        ObservableList<Batch> eligible = FXCollections.observableArrayList();

        for (int i = 0; i < all.size(); i++) {
            Batch b = all.get(i);
            if ("Running".equalsIgnoreCase(b.getStatus()) || "Awaiting QC".equalsIgnoreCase(b.getStatus())) {
                eligible.add(b);
            }
        }

        tblBatches.setItems(eligible);
        if (eligible.isEmpty()) {
            lblMessage.setText("No batches currently available for inspection.");
        }
    }

    @FXML
    public void handleStartInspection(ActionEvent event) {
        Batch selected = tblBatches.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Selection Required");
            alert.setHeaderText(null);
            alert.setContentText("Select a batch first from the table.");
            alert.showAndWait();
            return;
        }

        lblSelectedBatch.setText("Inspecting Batch: " + selected.getBatchId() + " (" + selected.getProduct() + ") | Qty: " + selected.getActualQty() + " | Status: " + selected.getStatus());

        calculateSampleSize(selected);
    }

    @FXML
    public void handleSamplingPlanChange(ActionEvent event) {
        Batch selected = tblBatches.getSelectionModel().getSelectedItem();
        if (selected != null) {
            calculateSampleSize(selected);
        }
    }

    private void calculateSampleSize(Batch b) {
        String plan = cmbSamplingPlan.getValue();
        int size = 50;
        if ("5%".equalsIgnoreCase(plan)) {
            size = (int) Math.ceil(b.getActualQty() * 0.05);
        } else if ("10%".equalsIgnoreCase(plan)) {
            size = (int) Math.ceil(b.getActualQty() * 0.10);
        }
        txtSampleSize.setText(String.valueOf(size));
    }

    @FXML
    public void handleSubmitInspection(ActionEvent event) {
        Batch selected = tblBatches.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblMessage.setText("Error: Please select a batch first.");
            return;
        }

        int sampleSize = 0;
        int defects = 0;
        try {
            sampleSize = Integer.parseInt(txtSampleSize.getText().trim());
            defects = Integer.parseInt(txtDefects.getText().trim());
            if (sampleSize <= 0 || sampleSize > selected.getActualQty()) {
                lblMessage.setText("Error: Sample size must be positive and not above batch quantity.");
                return;
            }
            if (defects < 0 || defects > sampleSize) {
                lblMessage.setText("Error: Defective count cannot exceed sample size.");
                return;
            }
        } catch (NumberFormatException e) {
            lblMessage.setText("Error: Sample size and defects must be valid integers.");
            return;
        }

        // Defect rate %
        double defectRate = ((double) defects / sampleSize) * 100.0;
        double acceptableLimit = 5.0; // 5% limit
        String verdict = defectRate <= acceptableLimit ? "Within limit" : "Exceeds limit";
        lblVerdict.setText("Defect Rate: " + String.format("%.2f%%", defectRate) + " (" + verdict + ")");

        // Update PieChart
        int goodSamples = sampleSize - defects;
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        pieData.add(new PieChart.Data("Good Units (" + goodSamples + ")", goodSamples));
        pieData.add(new PieChart.Data("Defects (" + defects + ")", defects));
        chartDefects.setData(pieData);
        chartDefects.setTitle("Sample Quality Distribution");

        // Save inspection record to batch_inspections.bin
        String inspId = "BINSP-" + System.currentTimeMillis() % 10000;
        String type = rbFinalInspection.isSelected() ? "Final inspection" : "In-process inspection";
        String officerId = SessionData.getCurrentSession() != null ? SessionData.getCurrentSession().getUserId() : "100002";
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

        StringBuilder chk = new StringBuilder();
        if (chkAppearance.isSelected()) chk.append("Appearance; ");
        if (chkColour.isSelected()) chk.append("Colour; ");
        if (chkOdour.isSelected()) chk.append("Odour; ");
        if (chkSeal.isSelected()) chk.append("Seal; ");
        if (chkLabel.isSelected()) chk.append("Label; ");
        if (chkForeignMatter.isSelected()) chk.append("No foreign matter; ");

        BatchInspection bInsp = new BatchInspection(inspId, selected.getBatchId(), type, sampleSize, chk.toString(), defects, defectRate, verdict, officerId, timeStr);

        ArrayList<BatchInspection> inspections = FileHelper.readList("batch_inspections.bin");
        inspections.add(bInsp);
        FileHelper.writeList("batch_inspections.bin", inspections);

        // Update batch status in batches.bin
        ArrayList<Batch> allBatches = FileHelper.readList("batches.bin");
        for (int i = 0; i < allBatches.size(); i++) {
            Batch b = allBatches.get(i);
            if (b.getBatchId().equalsIgnoreCase(selected.getBatchId())) {
                b.setDefectCount(defects);
                b.setDefectRate(defectRate);
                if (rbFinalInspection.isSelected()) {
                    b.setStatus("Inspected - Pending Tests");
                }
                break;
            }
        }
        FileHelper.writeList("batches.bin", allBatches);

        lblMessage.setText("Inspection saved successfully! Batch status updated to Inspected - Pending Tests.");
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
