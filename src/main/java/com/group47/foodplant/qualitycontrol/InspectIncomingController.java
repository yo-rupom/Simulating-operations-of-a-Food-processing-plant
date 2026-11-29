package com.group47.foodplant.qualitycontrol;

import com.group47.foodplant.auth.SessionData;
import com.group47.foodplant.model.GoodsReceiptLine;
import com.group47.foodplant.model.MaterialInspection;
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
 * InspectIncomingController implements User-2 Goal-1:
 * Visual inspection and disposition of incoming raw material shipments (GRN lines).
 */
public class InspectIncomingController {

    @FXML
    private TableView<GoodsReceiptLine> tblPendingLines;
    @FXML
    private TableColumn<GoodsReceiptLine, String> colGrnNo;
    @FXML
    private TableColumn<GoodsReceiptLine, String> colLineId;
    @FXML
    private TableColumn<GoodsReceiptLine, String> colMaterial;
    @FXML
    private TableColumn<GoodsReceiptLine, String> colSupplier;
    @FXML
    private TableColumn<GoodsReceiptLine, String> colLotNo;
    @FXML
    private TableColumn<GoodsReceiptLine, Double> colQuantity;
    @FXML
    private TableColumn<GoodsReceiptLine, String> colReceivedDate;

    @FXML
    private ComboBox<String> cmbCategory;

    @FXML
    private CheckBox chkPackagingIntact;
    @FXML
    private CheckBox chkLabelsCorrect;
    @FXML
    private CheckBox chkLotMatches;
    @FXML
    private CheckBox chkWithinExpiry;
    @FXML
    private CheckBox chkNoContamination;
    @FXML
    private CheckBox chkTempMaintained;

    @FXML
    private TextField txtSampleSize;
    @FXML
    private TextField txtRemarks;

    @FXML
    private RadioButton rbPassToTesting;
    @FXML
    private RadioButton rbHold;
    @FXML
    private RadioButton rbReject;

    @FXML
    private ComboBox<String> cmbReason;

    @FXML
    private Label lblSelectedDetails;
    @FXML
    private Label lblMessage;

    private ToggleGroup dispositionToggleGroup;

    @FXML
    public void initialize() {
        colGrnNo.setCellValueFactory(new PropertyValueFactory<GoodsReceiptLine, String>("grnNo"));
        colLineId.setCellValueFactory(new PropertyValueFactory<GoodsReceiptLine, String>("lineId"));
        colMaterial.setCellValueFactory(new PropertyValueFactory<GoodsReceiptLine, String>("material"));
        colSupplier.setCellValueFactory(new PropertyValueFactory<GoodsReceiptLine, String>("supplier"));
        colLotNo.setCellValueFactory(new PropertyValueFactory<GoodsReceiptLine, String>("lotNo"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<GoodsReceiptLine, Double>("quantity"));
        colReceivedDate.setCellValueFactory(new PropertyValueFactory<GoodsReceiptLine, String>("receivedDate"));

        cmbCategory.setItems(FXCollections.observableArrayList("All", "Raw Ingredient", "Packaging"));
        cmbCategory.setValue("All");

        cmbReason.setItems(FXCollections.observableArrayList("None", "Damaged Packaging", "Expired or Near Expiry", "Missing / Incorrect Labels", "Temperature Deviation", "Contamination Suspected"));
        cmbReason.setValue("None");

        dispositionToggleGroup = new ToggleGroup();
        rbPassToTesting.setToggleGroup(dispositionToggleGroup);
        rbHold.setToggleGroup(dispositionToggleGroup);
        rbReject.setToggleGroup(dispositionToggleGroup);
        rbPassToTesting.setSelected(true);

        lblSelectedDetails.setText("Select a shipment line above and click 'Start Inspection'.");
        lblMessage.setText("");

        loadPendingLines();
    }

    private void loadPendingLines() {
        ArrayList<GoodsReceiptLine> allLines = FileHelper.readList("goodsReceipts.bin");
        ObservableList<GoodsReceiptLine> pending = FXCollections.observableArrayList();

        for (int i = 0; i < allLines.size(); i++) {
            GoodsReceiptLine line = allLines.get(i);
            if ("Pending Inspection".equalsIgnoreCase(line.getInspectionStatus())) {
                pending.add(line);
            }
        }

        tblPendingLines.setItems(pending);
        if (pending.isEmpty()) {
            lblMessage.setText("No materials awaiting inspection.");
        }
    }

    @FXML
    public void handleStartInspection(ActionEvent event) {
        GoodsReceiptLine selected = tblPendingLines.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Selection Required");
            alert.setHeaderText(null);
            alert.setContentText("Select a shipment line first from the table.");
            alert.showAndWait();
            return;
        }

        lblSelectedDetails.setText("Inspecting: " + selected.getMaterial() + " (GRN: " + selected.getGrnNo() + ", Line: " + selected.getLineId() + ")\n" +
                "Supplier: " + selected.getSupplier() + " | Lot: " + selected.getLotNo() + " | Qty: " + selected.getQuantity() + " | Expiry: " + selected.getExpiryDate());

        // Default sample size
        txtSampleSize.setText(String.valueOf(Math.min(50.0, selected.getQuantity() * 0.05)));
    }

    @FXML
    public void handleSubmitInspection(ActionEvent event) {
        GoodsReceiptLine selected = tblPendingLines.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblMessage.setText("Error: Please select a shipment line first.");
            return;
        }

        String sampleSizeStr = txtSampleSize.getText() != null ? txtSampleSize.getText().trim() : "";
        double sampleSize = 0;
        try {
            sampleSize = Double.parseDouble(sampleSizeStr);
            if (sampleSize <= 0 || sampleSize > selected.getQuantity()) {
                lblMessage.setText("Error: Sample size must be positive and cannot exceed received quantity.");
                return;
            }
        } catch (NumberFormatException e) {
            lblMessage.setText("Error: Sample size must be a valid numeric value.");
            return;
        }

        // Event-13: If "Pass to testing", verify mandatory expiry date check is ticked
        if (rbPassToTesting.isSelected() && !chkWithinExpiry.isSelected()) {
            lblMessage.setText("Warning: Mandatory check not satisfied: Expiry date. Cannot pass to testing.");
            return;
        }

        String disposition = "Pass to testing";
        String newStatus = "Awaiting Test";

        if (rbHold.isSelected()) {
            disposition = "Hold";
            newStatus = "On Hold";
        } else if (rbReject.isSelected()) {
            disposition = "Reject";
            newStatus = "Rejected";
        }

        String reason = cmbReason.getValue();
        if ((rbHold.isSelected() || rbReject.isSelected()) && ("None".equalsIgnoreCase(reason) || reason == null)) {
            lblMessage.setText("Error: Reason must be specified for Hold or Reject disposition.");
            return;
        }

        String remarks = txtRemarks.getText() != null ? txtRemarks.getText().trim() : "";
        if (rbReject.isSelected() && remarks.length() < 10) {
            lblMessage.setText("Error: Remarks must contain at least 10 characters when rejecting.");
            return;
        }

        // Build checklist summary
        StringBuilder cl = new StringBuilder();
        if (chkPackagingIntact.isSelected()) cl.append("Packaging intact; ");
        if (chkLabelsCorrect.isSelected()) cl.append("Labels correct; ");
        if (chkLotMatches.isSelected()) cl.append("Lot matches; ");
        if (chkWithinExpiry.isSelected()) cl.append("Within expiry; ");
        if (chkNoContamination.isSelected()) cl.append("No contamination; ");
        if (chkTempMaintained.isSelected()) cl.append("Temp maintained; ");

        String officerId = SessionData.getCurrentSession() != null ? SessionData.getCurrentSession().getUserId() : "100002";
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        String inspId = "INSP-" + System.currentTimeMillis() % 10000;

        MaterialInspection insp = new MaterialInspection(inspId, selected.getGrnNo(), selected.getLineId(), selected.getMaterial(), sampleSize, cl.toString(), disposition, reason, remarks, officerId, timeStr);

        // Save to rm_inspections.bin
        ArrayList<MaterialInspection> inspections = FileHelper.readList("rm_inspections.bin");
        inspections.add(insp);
        FileHelper.writeList("rm_inspections.bin", inspections);

        // Update goodsReceipts.bin line status
        ArrayList<GoodsReceiptLine> allLines = FileHelper.readList("goodsReceipts.bin");
        for (int i = 0; i < allLines.size(); i++) {
            GoodsReceiptLine line = allLines.get(i);
            if (line.getGrnNo().equalsIgnoreCase(selected.getGrnNo()) && line.getLineId().equalsIgnoreCase(selected.getLineId())) {
                line.setInspectionStatus(newStatus);
                break;
            }
        }
        FileHelper.writeList("goodsReceipts.bin", allLines);

        // If rejected, notify Supply Chain Officer
        if (rbReject.isSelected()) {
            ArrayList<Notification> notifs = FileHelper.readList("notifications.bin");
            String notifId = "NOTIF-" + System.currentTimeMillis() % 10000;
            String notifMsg = "Shipment " + selected.getGrnNo() + " Line " + selected.getLineId() + " (" + selected.getMaterial() + ") was REJECTED by QC: " + reason;
            notifs.add(new Notification(notifId, "Supply Chain & Inventory Officer", "All", notifMsg, timeStr, false));
            FileHelper.writeList("notifications.bin", notifs);
        }

        lblMessage.setText("Inspection recorded successfully! Disposition: " + disposition);
        txtRemarks.clear();
        loadPendingLines();
        lblSelectedDetails.setText("Inspection complete. Select another shipment if available.");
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
