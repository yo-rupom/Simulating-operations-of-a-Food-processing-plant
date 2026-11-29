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
import java.util.Optional;

/**
 * RejectBatchesController implements User-2 Goal-6:
 * Formal rejection of production batches failing quality specifications.
 */
public class RejectBatchesController {

    @FXML
    private TableView<Batch> tblRejectableBatches;
    @FXML
    private TableColumn<Batch, String> colBatchId;
    @FXML
    private TableColumn<Batch, String> colProduct;
    @FXML
    private TableColumn<Batch, Integer> colQuantity;
    @FXML
    private TableColumn<Batch, String> colStatus;
    @FXML
    private TableColumn<Batch, String> colRemarks;

    @FXML
    private Label lblFailedParams;

    @FXML
    private ComboBox<String> cmbRejectionReason;
    @FXML
    private TextField txtRemarks;

    @FXML
    private Button btnRouteToReprocessing;
    @FXML
    private Label lblMessage;

    @FXML
    public void initialize() {
        colBatchId.setCellValueFactory(new PropertyValueFactory<Batch, String>("batchId"));
        colProduct.setCellValueFactory(new PropertyValueFactory<Batch, String>("product"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<Batch, Integer>("actualQty"));
        colStatus.setCellValueFactory(new PropertyValueFactory<Batch, String>("status"));
        colRemarks.setCellValueFactory(new PropertyValueFactory<Batch, String>("remarks"));

        cmbRejectionReason.setItems(FXCollections.observableArrayList(
                "Acidity / pH Out of Spec",
                "High Defect Rate (>5%)",
                "Packaging / Seal Defect",
                "Foreign Matter Detected",
                "Microbial Contamination"
        ));
        cmbRejectionReason.setValue("Acidity / pH Out of Spec");

        btnRouteToReprocessing.setVisible(false);
        lblFailedParams.setText("Select a batch from the table to view non-compliant metrics.");
        lblMessage.setText("");

        loadBatches();
    }

    private void loadBatches() {
        ArrayList<Batch> all = FileHelper.readList("batches.bin");
        ObservableList<Batch> list = FXCollections.observableArrayList();

        for (int i = 0; i < all.size(); i++) {
            Batch b = all.get(i);
            // Eligible for review/rejection if tested fail, pending tests, or not yet approved
            if ("Tested - Fail".equalsIgnoreCase(b.getStatus()) ||
                    "Inspected - Pending Tests".equalsIgnoreCase(b.getStatus()) ||
                    "QC Rejected".equalsIgnoreCase(b.getStatus())) {
                list.add(b);
            }
        }

        tblRejectableBatches.setItems(list);
    }

    @FXML
    public void handleSelectBatch(ActionEvent event) {
        Batch selected = tblRejectableBatches.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Selection Required");
            alert.setHeaderText(null);
            alert.setContentText("Select a batch first from the table.");
            alert.showAndWait();
            return;
        }

        lblFailedParams.setText("Batch: " + selected.getBatchId() + " (" + selected.getProduct() + ") | Quantity: " + selected.getActualQty() + " units\n" +
                "Current Status: " + selected.getStatus() + " | Recorded Defect Rate: " + String.format("%.2f%%", selected.getDefectRate()) + "\n" +
                "Failure Details: " + (selected.getRemarks().isEmpty() ? "Exceeded quality specifications threshold." : selected.getRemarks()));
    }

    @FXML
    public void handleConfirmRejection(ActionEvent event) {
        Batch selected = tblRejectableBatches.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblMessage.setText("Error: Please select a batch first.");
            return;
        }

        if ("QC Rejected".equalsIgnoreCase(selected.getStatus())) {
            lblMessage.setText("Batch " + selected.getBatchId() + " is already marked QC Rejected.");
            btnRouteToReprocessing.setVisible(true);
            return;
        }

        String remarks = txtRemarks.getText() != null ? txtRemarks.getText().trim() : "";
        if (remarks.length() < 10) {
            lblMessage.setText("Error: Rejection remarks must contain at least 10 characters.");
            return;
        }

        String reason = cmbRejectionReason.getValue();

        // Event-10: Confirmation dialog
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Batch Rejection");
        confirm.setHeaderText(null);
        confirm.setContentText("Reject " + selected.getActualQty() + " units of Batch " + selected.getBatchId() + "? This cannot be undone.");

        Optional<ButtonType> res = confirm.showAndWait();
        if (!res.isPresent() || res.get() != ButtonType.OK) {
            lblMessage.setText("Rejection cancelled.");
            return;
        }

        String officerId = SessionData.getCurrentSession() != null ? SessionData.getCurrentSession().getUserId() : "100002";
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        String decisionId = "QCD-REJ-" + System.currentTimeMillis() % 10000;

        // Save rejection record to qc_records.bin
        BatchQCDecision decision = new BatchQCDecision(decisionId, selected.getBatchId(), "Rejected", reason, selected.getActualQty(), remarks, officerId, timeStr);
        ArrayList<BatchQCDecision> qcRecords = FileHelper.readList("qc_records.bin");
        qcRecords.add(decision);
        FileHelper.writeList("qc_records.bin", qcRecords);

        // Update batch status to "QC Rejected" in batches.bin
        ArrayList<Batch> allBatches = FileHelper.readList("batches.bin");
        for (int i = 0; i < allBatches.size(); i++) {
            Batch b = allBatches.get(i);
            if (b.getBatchId().equalsIgnoreCase(selected.getBatchId())) {
                b.setStatus("QC Rejected");
                b.setRemarks("Rejected: " + reason + " - " + remarks);
                break;
            }
        }
        FileHelper.writeList("batches.bin", allBatches);

        // Notify Supervisor and Plant Manager
        ArrayList<Notification> notifs = FileHelper.readList("notifications.bin");
        String nId = "NOTIF-" + System.currentTimeMillis() % 10000;
        String nMsg = "Batch " + selected.getBatchId() + " was REJECTED by QC: " + reason;
        notifs.add(new Notification(nId, "Production Supervisor", "All", nMsg, timeStr, false));
        notifs.add(new Notification(nId + "-B", "Plant Manager", "100001", nMsg, timeStr, false));
        FileHelper.writeList("notifications.bin", notifs);

        lblMessage.setText("Batch " + selected.getBatchId() + " recorded as QC Rejected!");
        btnRouteToReprocessing.setVisible(true);
        txtRemarks.clear();
        loadBatches();
    }

    @FXML
    public void handleOpenReprocessing(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/group47/foodplant/qualitycontrol/RequestReprocessing.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Request Reprocessing of Failed Batches");
            stage.setScene(new Scene(root, 950, 650));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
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
