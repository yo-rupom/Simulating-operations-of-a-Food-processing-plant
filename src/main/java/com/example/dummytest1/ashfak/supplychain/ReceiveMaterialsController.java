package com.example.dummytest1.ashfak.supplychain;

import com.example.dummytest1.ashfak.common.FileHelper;
import com.example.dummytest1.ashfak.common.SceneSwitcher;
import com.example.dummytest1.ashfak.common.UserSession;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

/**
 * Controller for User 5, Goal 6: Record raw materials delivered by suppliers against a PO.
 */
public class ReceiveMaterialsController {

    @FXML
    private ComboBox<PurchaseOrder> cmbPo;
    @FXML
    private TextField txtChallanNo;
    @FXML
    private DatePicker dpDeliveryDate;
    @FXML
    private TextField txtReceiverName;
    @FXML
    private CheckBox chkSendToQc;
    @FXML
    private TableView<PurchaseOrderLine> tblPoLines;
    @FXML
    private TableColumn<PurchaseOrderLine, String> colMaterial;
    @FXML
    private TableColumn<PurchaseOrderLine, String> colUnit;
    @FXML
    private TableColumn<PurchaseOrderLine, Double> colOrdered;
    @FXML
    private TableColumn<PurchaseOrderLine, Double> colAlreadyReceived;
    @FXML
    private TableColumn<PurchaseOrderLine, Double> colRemaining;
    @FXML
    private TextField txtReceiveNow;
    @FXML
    private TextField txtLotNo;
    @FXML
    private DatePicker dpExpiryDate;
    @FXML
    private ComboBox<String> cmbCondition;
    @FXML
    private TableView<GoodsReceiptLine> tblStagedLines;
    @FXML
    private TableColumn<GoodsReceiptLine, String> colStagedMat;
    @FXML
    private TableColumn<GoodsReceiptLine, Double> colStagedQty;
    @FXML
    private TableColumn<GoodsReceiptLine, String> colStagedLot;
    @FXML
    private TableColumn<GoodsReceiptLine, LocalDate> colStagedExpiry;
    @FXML
    private TableColumn<GoodsReceiptLine, String> colStagedCondition;
    @FXML
    private TableColumn<GoodsReceiptLine, String> colStagedQc;
    @FXML
    private Label lblMessage;

    private ArrayList<PurchaseOrder> allOrders = new ArrayList<PurchaseOrder>();
    private ObservableList<GoodsReceiptLine> stagedLines = FXCollections.observableArrayList();
    private GoodsReceipt lastSavedGrn = null;

    @FXML
    public void initialize() {
        colMaterial.setCellValueFactory(new PropertyValueFactory<PurchaseOrderLine, String>("materialName"));
        colUnit.setCellValueFactory(new PropertyValueFactory<PurchaseOrderLine, String>("unit"));
        colOrdered.setCellValueFactory(new PropertyValueFactory<PurchaseOrderLine, Double>("orderedQuantity"));
        colAlreadyReceived.setCellValueFactory(new PropertyValueFactory<PurchaseOrderLine, Double>("receivedQuantity"));
        colRemaining.setCellValueFactory(new PropertyValueFactory<PurchaseOrderLine, Double>("remainingQuantity"));

        colStagedMat.setCellValueFactory(new PropertyValueFactory<GoodsReceiptLine, String>("materialName"));
        colStagedQty.setCellValueFactory(new PropertyValueFactory<GoodsReceiptLine, Double>("quantity"));
        colStagedLot.setCellValueFactory(new PropertyValueFactory<GoodsReceiptLine, String>("lotNumber"));
        colStagedExpiry.setCellValueFactory(new PropertyValueFactory<GoodsReceiptLine, LocalDate>("expiryDate"));
        colStagedCondition.setCellValueFactory(new PropertyValueFactory<GoodsReceiptLine, String>("condition"));
        colStagedQc.setCellValueFactory(new PropertyValueFactory<GoodsReceiptLine, String>("qcStatus"));
        tblStagedLines.setItems(stagedLines);

        cmbCondition.setItems(FXCollections.observableArrayList("Good", "Damaged"));
        cmbCondition.setValue("Good");

        loadEligibleOrders();
    }

    public void preselectPo(String poNumber) {
        ObservableList<PurchaseOrder> items = cmbPo.getItems();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getPoNumber().equals(poNumber)) {
                cmbPo.setValue(items.get(i));
                handlePoSelected(null);
                break;
            }
        }
    }

    private void loadEligibleOrders() {
        allOrders = FileHelper.readList("purchaseOrders.bin");
        ObservableList<PurchaseOrder> eligible = FXCollections.observableArrayList();
        for (int i = 0; i < allOrders.size(); i++) {
            String st = allOrders.get(i).getStatus();
            if ("Open".equals(st) || "Partially Received".equals(st)) {
                eligible.add(allOrders.get(i));
            }
        }
        cmbPo.setItems(eligible);
        dpDeliveryDate.setValue(LocalDate.now());
        txtReceiverName.setText(UserSession.getCurrentUserName());
        stagedLines.clear();
        tblPoLines.setItems(FXCollections.observableArrayList());
        lastSavedGrn = null;

        if (eligible.isEmpty()) {
            lblMessage.setText("No orders awaiting delivery.");
        } else {
            lblMessage.setText("");
        }
    }

    @FXML
    public void handlePoSelected(ActionEvent event) {
        PurchaseOrder selected = cmbPo.getValue();
        stagedLines.clear();
        if (selected == null) {
            tblPoLines.setItems(FXCollections.observableArrayList());
            return;
        }
        tblPoLines.setItems(FXCollections.observableArrayList(selected.getLines()));
        lblMessage.setText("");
    }

    @FXML
    public void handleAddDeliveryLine(ActionEvent event) {
        PurchaseOrderLine poLine = tblPoLines.getSelectionModel().getSelectedItem();
        if (poLine == null) {
            lblMessage.setText("Select a PO line from the upper table first.");
            return;
        }

        double qty;
        try {
            qty = Double.parseDouble(txtReceiveNow.getText().trim());
        } catch (NumberFormatException e) {
            lblMessage.setText("Received quantity must be numeric.");
            return;
        }
        if (qty <= 0) {
            lblMessage.setText("Received quantity must be greater than 0.");
            return;
        }
        double maxAllowed = poLine.getRemainingQuantity() * 1.05;
        if (qty > maxAllowed) {
            lblMessage.setText("Exceeds remaining quantity (max 5% tolerance: " + String.format("%.2f", maxAllowed) + ").");
            return;
        }

        String lot = txtLotNo.getText().trim();
        if (lot.isEmpty()) {
            lblMessage.setText("Lot number is required.");
            return;
        }
        LocalDate expiry = dpExpiryDate.getValue();
        if (expiry == null || !expiry.isAfter(LocalDate.now())) {
            lblMessage.setText("Expiry date must be in the future.");
            return;
        }

        String condition = cmbCondition.getValue();
        String qcStatus;
        if ("Damaged".equals(condition)) {
            qcStatus = "Rejected";
        } else if (chkSendToQc.isSelected()) {
            qcStatus = "Pending Inspection";
        } else {
            qcStatus = "QC Not Required";
        }

        String lineId = "GL-" + (stagedLines.size() + 1);
        stagedLines.add(new GoodsReceiptLine(lineId, poLine.getMaterialId(), poLine.getMaterialName(),
                qty, lot, expiry, condition, qcStatus));

        txtReceiveNow.clear();
        txtLotNo.clear();
        lblMessage.setText("");
    }

    @FXML
    public void handleConfirmReceipt(ActionEvent event) {
        PurchaseOrder po = cmbPo.getValue();
        if (po == null) {
            lblMessage.setText("Select a Purchase Order.");
            return;
        }
        String challan = txtChallanNo.getText().trim();
        LocalDate deliveryDate = dpDeliveryDate.getValue();
        String receiver = txtReceiverName.getText().trim();
        if (challan.isEmpty() || receiver.isEmpty() || deliveryDate == null) {
            lblMessage.setText("Challan No., delivery date, and receiver name are required.");
            return;
        }
        if (deliveryDate.isAfter(LocalDate.now())) {
            lblMessage.setText("Delivery date cannot be in the future.");
            return;
        }
        if (stagedLines.isEmpty()) {
            lblMessage.setText("Stage at least one received line first.");
            return;
        }

        ArrayList<GoodsReceipt> receipts = FileHelper.readList("goodsReceipts.bin");
        for (int i = 0; i < receipts.size(); i++) {
            if (receipts.get(i).getChallanNumber().equalsIgnoreCase(challan)) {
                lblMessage.setText("Duplicate challan number already exists in goodsReceipts.bin.");
                return;
            }
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Receipt");
        confirm.setHeaderText(null);
        confirm.setContentText("Save GRN for PO " + po.getPoNumber() + " with " + stagedLines.size() + " line(s)?");
        Optional<ButtonType> choice = confirm.showAndWait();
        if (!choice.isPresent() || choice.get() != ButtonType.OK) {
            return;
        }

        ArrayList<InventoryItem> materials = FileHelper.readList("materials.bin");
        ArrayList<StockTransaction> txList = FileHelper.readList("stockTransactions.bin");
        ArrayList<IncomingInspection> queue = FileHelper.readList("incomingInspections.bin");

        String grnNo = String.format("GRN-%d-%04d", LocalDate.now().getYear(), receipts.size() + 1);
        ArrayList<GoodsReceiptLine> savedLines = new ArrayList<GoodsReceiptLine>();

        for (int i = 0; i < stagedLines.size(); i++) {
            GoodsReceiptLine gl = stagedLines.get(i);
            savedLines.add(gl);

            if (!"Damaged".equals(gl.getCondition())) {
                for (int m = 0; m < materials.size(); m++) {
                    InventoryItem item = materials.get(m);
                    if (item.getItemId().equals(gl.getMaterialId())) {
                        if ("Pending Inspection".equals(gl.getQcStatus())) {
                            item.getLots().add(new MaterialLot(gl.getLotNumber(), gl.getExpiryDate(), 0.0, gl.getQuantity()));
                        } else {
                            item.getLots().add(new MaterialLot(gl.getLotNumber(), gl.getExpiryDate(), gl.getQuantity(), 0.0));
                        }
                        item.recalculateTotalsFromLots();
                        break;
                    }
                }

                for (int p = 0; p < po.getLines().size(); p++) {
                    PurchaseOrderLine pl = po.getLines().get(p);
                    if (pl.getMaterialId().equals(gl.getMaterialId())) {
                        pl.setReceivedQuantity(pl.getReceivedQuantity() + gl.getQuantity());
                        break;
                    }
                }

                String txId = String.format("TX-%05d", txList.size() + 1);
                txList.add(new StockTransaction(txId, "RECEIPT", gl.getMaterialId(), gl.getMaterialName(),
                        gl.getLotNumber(), gl.getQuantity(), grnNo, LocalDate.now(), UserSession.getCurrentUserId()));
            }

            if ("Pending Inspection".equals(gl.getQcStatus())) {
                queue.add(new IncomingInspection(grnNo, gl.getLineId(), gl.getMaterialName(),
                        po.getSupplierName(), gl.getLotNumber(), gl.getQuantity(), deliveryDate, "Pending Inspection"));
            }
        }

        boolean allFulfilled = true;
        for (int p = 0; p < po.getLines().size(); p++) {
            if (po.getLines().get(p).getRemainingQuantity() > 0) {
                allFulfilled = false;
                break;
            }
        }
        po.setStatus(allFulfilled ? "Received" : "Partially Received");

        GoodsReceipt grn = new GoodsReceipt(grnNo, po.getPoNumber(), challan, deliveryDate,
                receiver, UserSession.getCurrentUserId(), savedLines);
        receipts.add(grn);

        FileHelper.writeList("materials.bin", materials);
        FileHelper.writeList("purchaseOrders.bin", allOrders);
        FileHelper.writeList("goodsReceipts.bin", receipts);
        FileHelper.writeList("stockTransactions.bin", txList);
        FileHelper.writeList("incomingInspections.bin", queue);

        lastSavedGrn = grn;
        lblMessage.setText("GRN " + grnNo + " saved! PO status is now: " + po.getStatus());
        tblPoLines.refresh();
    }

    @FXML
    public void handleExportGrn(ActionEvent event) {
        if (lastSavedGrn == null) {
            lblMessage.setText("Confirm and save a receipt first.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export GRN");
        chooser.setInitialFileName(lastSavedGrn.getGrnNumber() + ".txt");
        File file = chooser.showSaveDialog(tblStagedLines.getScene().getWindow());
        if (file == null) {
            return;
        }
        PrintWriter writer = null;
        try {
            writer = new PrintWriter(new FileWriter(file));
            writer.println("PRAN FOODS - GOODS RECEIPT NOTE");
            writer.println("GRN Number: " + lastSavedGrn.getGrnNumber());
            writer.println("PO Number: " + lastSavedGrn.getPoNumber());
            writer.println("Challan: " + lastSavedGrn.getChallanNumber());
            writer.println("Delivery Date: " + lastSavedGrn.getDeliveryDate());
            writer.println("Receiver: " + lastSavedGrn.getReceiverName());
            writer.println("------------------------------------------");
            for (int i = 0; i < lastSavedGrn.getLines().size(); i++) {
                GoodsReceiptLine gl = lastSavedGrn.getLines().get(i);
                writer.println(gl.getMaterialName() + " | Qty: " + gl.getQuantity()
                        + " | Lot: " + gl.getLotNumber() + " | Cond: " + gl.getCondition()
                        + " | QC: " + gl.getQcStatus());
            }
            lblMessage.setText("GRN exported to " + file.getName());
        } catch (IOException e) {
            lblMessage.setText("Export failed: " + e.getMessage());
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    @FXML
    public void handleReset(ActionEvent event) {
        txtChallanNo.clear();
        loadEligibleOrders();
    }

    @FXML
    public void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/supplychain/SupplyChainDashboard.fxml",
                "Supply Chain & Inventory Dashboard");
    }
}
