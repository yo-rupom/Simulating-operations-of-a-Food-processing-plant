package com.group47.foodplant.qualitycontrol;

import com.group47.foodplant.auth.SessionData;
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
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * RequestReprocessingController implements User-2 Goal-7:
 * Evaluating rejected batch eligibility and issuing corrective reprocessing requests to Production.
 */
public class RequestReprocessingController {

    @FXML
    private TableView<Batch> tblRejectedBatches;
    @FXML
    private TableColumn<Batch, String> colBatchId;
    @FXML
    private TableColumn<Batch, String> colProduct;
    @FXML
    private TableColumn<Batch, Integer> colQuantity;
    @FXML
    private TableColumn<Batch, Integer> colReprocessCount;
    @FXML
    private TableColumn<Batch, String> colRemarks;

    @FXML
    private Label lblEligibilityStatus;

    @FXML
    private ComboBox<String> cmbAction;
    @FXML
    private RadioButton rbNormal;
    @FXML
    private RadioButton rbUrgent;

    @FXML
    private TextField txtInstructions;
    @FXML
    private Button btnSubmitRequest;

    @FXML
    private Label lblMessage;

    private ToggleGroup priorityGroup;
    private boolean isEligible = false;

    @FXML
    public void initialize() {
        colBatchId.setCellValueFactory(new PropertyValueFactory<Batch, String>("batchId"));
        colProduct.setCellValueFactory(new PropertyValueFactory<Batch, String>("product"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<Batch, Integer>("actualQty"));
        colReprocessCount.setCellValueFactory(new PropertyValueFactory<Batch, Integer>("reprocessCount"));
        colRemarks.setCellValueFactory(new PropertyValueFactory<Batch, String>("remarks"));

        cmbAction.setItems(FXCollections.observableArrayList("Re-mix", "Re-cook", "Re-pack", "Re-label", "Re-sort"));
        cmbAction.setValue("Re-mix");

        priorityGroup = new ToggleGroup();
        rbNormal.setToggleGroup(priorityGroup);
        rbUrgent.setToggleGroup(priorityGroup);
        rbNormal.setSelected(true);

        btnSubmitRequest.setDisable(true);
        lblEligibilityStatus.setText("Select a rejected batch and click 'Check Eligibility'.");
        lblMessage.setText("");

        loadRejectedBatches();
    }

    private void loadRejectedBatches() {
        ArrayList<Batch> all = FileHelper.readList("batches.bin");
        ObservableList<Batch> rejected = FXCollections.observableArrayList();

        for (int i = 0; i < all.size(); i++) {
            Batch b = all.get(i);
            if ("QC Rejected".equalsIgnoreCase(b.getStatus())) {
                rejected.add(b);
            }
        }

        tblRejectedBatches.setItems(rejected);
        if (rejected.isEmpty()) {
            lblMessage.setText("No QC Rejected batches currently in system.");
        }
    }

    @FXML
    public void handleCheckEligibility(ActionEvent event) {
        Batch selected = tblRejectedBatches.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Selection Required");
            alert.setHeaderText(null);
            alert.setContentText("Select a batch first from the table.");
            alert.showAndWait();
            return;
        }

        // Check 1: Reprocess count < 1
        if (selected.getReprocessCount() >= 1) {
            isEligible = false;
            lblEligibilityStatus.setText("Ineligible: Batch has already been reprocessed once (maximum limit reached). Dispose according to policy.");
            btnSubmitRequest.setDisable(true);
            return;
        }

        // Check 2: Reason is not microbial or hazardous
        String remarks = selected.getRemarks().toLowerCase();
        if (remarks.contains("microbial") || remarks.contains("contamination") || remarks.contains("expired")) {
            isEligible = false;
            lblEligibilityStatus.setText("Ineligible: Contaminated / microbial products cannot be reprocessed. Dispose according to policy.");
            btnSubmitRequest.setDisable(true);
            return;
        }

        // Check 3: Product flagged reprocessable in products.bin
        ArrayList<Product> products = FileHelper.readList("products.bin");
        boolean productReprocessable = true;
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            if (p.getName().equalsIgnoreCase(selected.getProduct())) {
                productReprocessable = p.isReprocessable();
                break;
            }
        }

        if (!productReprocessable) {
            isEligible = false;
            lblEligibilityStatus.setText("Ineligible: Product '" + selected.getProduct() + "' is configured as non-reprocessable.");
            btnSubmitRequest.setDisable(true);
            return;
        }

        isEligible = true;
        lblEligibilityStatus.setText("ELIGIBLE FOR REPROCESSING: Product can be safely reworked. Complete form below.");
        btnSubmitRequest.setDisable(false);
    }

    @FXML
    public void handleSubmitRequest(ActionEvent event) {
        Batch selected = tblRejectedBatches.getSelectionModel().getSelectedItem();
        if (selected == null || !isEligible) {
            lblMessage.setText("Error: Selected batch is not eligible for reprocessing.");
            return;
        }

        String instructions = txtInstructions.getText() != null ? txtInstructions.getText().trim() : "";
        if (instructions.length() < 10) {
            lblMessage.setText("Error: Reprocessing instructions must contain at least 10 characters.");
            return;
        }

        String action = cmbAction.getValue();
        String priority = rbUrgent.isSelected() ? "Urgent" : "Normal";
        String officerId = SessionData.getCurrentSession() != null ? SessionData.getCurrentSession().getUserId() : "100002";
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        String reqId = "REP-REQ-" + System.currentTimeMillis() % 10000;

        // Save ReprocessingRequest to reprocess_requests.bin
        ReprocessingRequest req = new ReprocessingRequest(reqId, selected.getBatchId(), selected.getRemarks(), action, priority, instructions, officerId, "Requested", timeStr);
        ArrayList<ReprocessingRequest> requests = FileHelper.readList("reprocess_requests.bin");
        requests.add(req);
        FileHelper.writeList("reprocess_requests.bin", requests);

        // Update batch status to "Reprocessing Requested" and increment reprocessCount in batches.bin
        ArrayList<Batch> allBatches = FileHelper.readList("batches.bin");
        for (int i = 0; i < allBatches.size(); i++) {
            Batch b = allBatches.get(i);
            if (b.getBatchId().equalsIgnoreCase(selected.getBatchId())) {
                b.setStatus("Reprocessing Requested");
                b.setReprocessCount(b.getReprocessCount() + 1);
                b.setRemarks("Reprocessing (" + action + "): " + instructions);
                break;
            }
        }
        FileHelper.writeList("batches.bin", allBatches);

        // Add notification for Production Supervisor
        ArrayList<Notification> notifs = FileHelper.readList("notifications.bin");
        String nId = "NOTIF-" + System.currentTimeMillis() % 10000;
        String nMsg = "Reprocessing requested for Batch " + selected.getBatchId() + " (" + action + ", " + priority + "): " + instructions;
        notifs.add(new Notification(nId, "Production Supervisor", "All", nMsg, timeStr, false));
        FileHelper.writeList("notifications.bin", notifs);

        lblMessage.setText("Reprocessing request sent successfully! Batch status updated to Reprocessing Requested.");
        txtInstructions.clear();
        btnSubmitRequest.setDisable(true);
        loadRejectedBatches();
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
