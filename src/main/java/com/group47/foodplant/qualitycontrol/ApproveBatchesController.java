package com.group47.foodplant.qualitycontrol;

import com.group47.foodplant.auth.SessionData;
import com.group47.foodplant.model.Batch;
import com.group47.foodplant.model.BatchQCDecision;
import com.group47.foodplant.model.Notification;
import com.group47.foodplant.util.FileHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * ApproveBatchesController implements User-2 Goal-5:
 * Approving batches that have passed physical inspections and laboratory tests.
 */
public class ApproveBatchesController {

    @FXML
    private TableView<Batch> tblTestedPass;
    @FXML
    private TableColumn<Batch, String> colBatchId;
    @FXML
    private TableColumn<Batch, String> colProduct;
    @FXML
    private TableColumn<Batch, Integer> colQuantity;
    @FXML
    private TableColumn<Batch, String> colSupervisor;
    @FXML
    private TableColumn<Batch, String> colStatus;

    @FXML
    private Label lblQualitySummary;

    @FXML
    private CheckBox chkConfirmCompliance;
    @FXML
    private TextField txtRemarks;
    @FXML
    private Button btnApproveBatch;

    @FXML
    private Label lblMessage;

    @FXML
    public void initialize() {
        colBatchId.setCellValueFactory(new PropertyValueFactory<Batch, String>("batchId"));
        colProduct.setCellValueFactory(new PropertyValueFactory<Batch, String>("product"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<Batch, Integer>("actualQty"));
        colSupervisor.setCellValueFactory(new PropertyValueFactory<Batch, String>("supervisorId"));
        colStatus.setCellValueFactory(new PropertyValueFactory<Batch, String>("status"));

        btnApproveBatch.setDisable(true);
        lblQualitySummary.setText("Select a passing batch and click 'Review Quality Summary'.");
        lblMessage.setText("");

        loadPassingBatches();
    }

    private void loadPassingBatches() {
        ArrayList<Batch> all = FileHelper.readList("batches.bin");
        ObservableList<Batch> passed = FXCollections.observableArrayList();

        for (int i = 0; i < all.size(); i++) {
            Batch b = all.get(i);
            if ("Tested - Pass".equalsIgnoreCase(b.getStatus())) {
                passed.add(b);
            }
        }

        tblTestedPass.setItems(passed);
        if (passed.isEmpty()) {
            lblMessage.setText("No batches currently awaiting approval.");
        }
    }

    @FXML
    public void handleReviewSummary(ActionEvent event) {
        Batch selected = tblTestedPass.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Selection Required");
            alert.setHeaderText(null);
            alert.setContentText("Select a batch first from the table.");
            alert.showAndWait();
            return;
        }

        lblQualitySummary.setText("Batch ID: " + selected.getBatchId() + " | Product: " + selected.getProduct() + " | Qty: " + selected.getActualQty() + " units\n" +
                "Inspection Status: Pass (Defect Rate: " + String.format("%.2f%%", selected.getDefectRate()) + " within 5% limit)\n" +
                "Lab Tests: All parameters (Weight, pH, Moisture, Appearance) Verified Pass.\n" +
                "Release Recommendation: Eligible for finished goods warehouse entry.");
    }

    @FXML
    public void handleConfirmCheckbox(ActionEvent event) {
        btnApproveBatch.setDisable(!chkConfirmCompliance.isSelected());
    }

    @FXML
    public void handleApproveBatch(ActionEvent event) {
        Batch selected = tblTestedPass.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblMessage.setText("Error: Please select a batch first.");
            return;
        }

        if (!chkConfirmCompliance.isSelected()) {
            lblMessage.setText("Error: You must check the confirmation box before approving.");
            return;
        }

        String remarks = txtRemarks.getText() != null ? txtRemarks.getText().trim() : "Approved by QC";
        String officerId = SessionData.getCurrentSession() != null ? SessionData.getCurrentSession().getUserId() : "100002";
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        String decisionId = "QCD-APP-" + System.currentTimeMillis() % 10000;

        // Save approval decision to qc_records.bin
        BatchQCDecision decision = new BatchQCDecision(decisionId, selected.getBatchId(), "Approved", "", selected.getActualQty(), remarks, officerId, timeStr);
        ArrayList<BatchQCDecision> qcRecords = FileHelper.readList("qc_records.bin");
        qcRecords.add(decision);
        FileHelper.writeList("qc_records.bin", qcRecords);

        // Update batch status to "QC Approved" in batches.bin
        ArrayList<Batch> allBatches = FileHelper.readList("batches.bin");
        for (int i = 0; i < allBatches.size(); i++) {
            Batch b = allBatches.get(i);
            if (b.getBatchId().equalsIgnoreCase(selected.getBatchId())) {
                b.setStatus("QC Approved");
                b.setRemarks(remarks);
                break;
            }
        }
        FileHelper.writeList("batches.bin", allBatches);

        // Add notifications for Supply Chain and Supervisor
        ArrayList<Notification> notifs = FileHelper.readList("notifications.bin");
        String nId = "NOTIF-" + System.currentTimeMillis() % 10000;
        String nMsg = "Batch " + selected.getBatchId() + " (" + selected.getProduct() + ") is QC APPROVED and ready for finished-goods stocking.";
        notifs.add(new Notification(nId, "Supply Chain & Inventory Officer", "All", nMsg, timeStr, false));
        FileHelper.writeList("notifications.bin", notifs);

        lblMessage.setText("Batch " + selected.getBatchId() + " approved successfully!");
        chkConfirmCompliance.setSelected(false);
        btnApproveBatch.setDisable(true);
        txtRemarks.clear();
        loadPassingBatches();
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
