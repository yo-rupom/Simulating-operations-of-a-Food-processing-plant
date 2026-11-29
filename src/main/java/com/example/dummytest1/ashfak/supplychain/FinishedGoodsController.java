package com.example.dummytest1.ashfak.supplychain;

import com.example.dummytest1.ashfak.common.Batch;
import com.example.dummytest1.ashfak.common.FileHelper;
import com.example.dummytest1.ashfak.common.Product;
import com.example.dummytest1.ashfak.common.QcRecord;
import com.example.dummytest1.ashfak.common.SceneSwitcher;
import com.example.dummytest1.ashfak.common.UserSession;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Controller for User 5, Goal 8: Record QC-approved finished products into warehouse and manage stock.
 */
public class FinishedGoodsController {

    @FXML
    private TableView<Batch> tblAwaiting;
    @FXML
    private TableColumn<Batch, String> colAwBatchId;
    @FXML
    private TableColumn<Batch, String> colAwProduct;
    @FXML
    private TableColumn<Batch, Integer> colAwQty;
    @FXML
    private TableColumn<Batch, LocalDate> colAwMfgDate;
    @FXML
    private TableColumn<Batch, String> colAwStatus;

    @FXML
    private TextField txtQtyReceived;
    @FXML
    private ComboBox<WarehouseLocation> cmbWarehouse;
    @FXML
    private RadioButton rbAmbient;
    @FXML
    private RadioButton rbChilled;
    @FXML
    private RadioButton rbFrozen;
    @FXML
    private ToggleGroup tgStorage;
    @FXML
    private TextField txtRemarks;

    @FXML
    private ComboBox<String> cmbProductFilter;
    @FXML
    private CheckBox chkExpiringSoon;
    @FXML
    private Label lblStockSummary;

    @FXML
    private TableView<FinishedGoodsItem> tblStock;
    @FXML
    private TableColumn<FinishedGoodsItem, String> colFgId;
    @FXML
    private TableColumn<FinishedGoodsItem, String> colFgBatch;
    @FXML
    private TableColumn<FinishedGoodsItem, String> colFgProduct;
    @FXML
    private TableColumn<FinishedGoodsItem, Integer> colFgQty;
    @FXML
    private TableColumn<FinishedGoodsItem, LocalDate> colFgMfg;
    @FXML
    private TableColumn<FinishedGoodsItem, LocalDate> colFgExpiry;
    @FXML
    private TableColumn<FinishedGoodsItem, String> colFgLocation;
    @FXML
    private TableColumn<FinishedGoodsItem, String> colFgStorage;

    @FXML
    private TextField txtAdjustQty;
    @FXML
    private ComboBox<String> cmbAdjustReason;
    @FXML
    private Label lblMessage;

    private ArrayList<Batch> allBatches = new ArrayList<Batch>();
    private ArrayList<Product> allProducts = new ArrayList<Product>();
    private ArrayList<QcRecord> qcRecords = new ArrayList<QcRecord>();
    private ArrayList<FinishedGoodsItem> finishedGoods = new ArrayList<FinishedGoodsItem>();
    private ArrayList<WarehouseLocation> warehouses = new ArrayList<WarehouseLocation>();

    @FXML
    public void initialize() {
        colAwBatchId.setCellValueFactory(new PropertyValueFactory<Batch, String>("batchId"));
        colAwProduct.setCellValueFactory(new PropertyValueFactory<Batch, String>("productName"));
        colAwQty.setCellValueFactory(new PropertyValueFactory<Batch, Integer>("finalOutput"));
        colAwMfgDate.setCellValueFactory(new PropertyValueFactory<Batch, LocalDate>("manufacturedDate"));
        colAwStatus.setCellValueFactory(new PropertyValueFactory<Batch, String>("status"));

        colFgId.setCellValueFactory(new PropertyValueFactory<FinishedGoodsItem, String>("id"));
        colFgBatch.setCellValueFactory(new PropertyValueFactory<FinishedGoodsItem, String>("batchId"));
        colFgProduct.setCellValueFactory(new PropertyValueFactory<FinishedGoodsItem, String>("productName"));
        colFgQty.setCellValueFactory(new PropertyValueFactory<FinishedGoodsItem, Integer>("quantity"));
        colFgMfg.setCellValueFactory(new PropertyValueFactory<FinishedGoodsItem, LocalDate>("manufacturedDate"));
        colFgExpiry.setCellValueFactory(new PropertyValueFactory<FinishedGoodsItem, LocalDate>("expiryDate"));
        colFgLocation.setCellValueFactory(new PropertyValueFactory<FinishedGoodsItem, String>("warehouseLocation"));
        colFgStorage.setCellValueFactory(new PropertyValueFactory<FinishedGoodsItem, String>("storageType"));

        cmbAdjustReason.setItems(FXCollections.observableArrayList("Damaged", "Expired", "Sample"));
        cmbAdjustReason.setValue("Damaged");

        loadAll();
    }

    private void loadAll() {
        allBatches = FileHelper.readList("batches.bin");
        allProducts = FileHelper.readList("products.bin");
        qcRecords = FileHelper.readList("qc_records.bin");
        finishedGoods = FileHelper.readList("finishedGoods.bin");
        warehouses = FileHelper.readList("warehouses.bin");

        ObservableList<Batch> awaiting = FXCollections.observableArrayList();
        for (int i = 0; i < allBatches.size(); i++) {
            Batch b = allBatches.get(i);
            if ("QC Approved".equals(b.getStatus()) && hasQcApproval(b.getBatchId())) {
                awaiting.add(b);
            }
        }
        tblAwaiting.setItems(awaiting);
        if (awaiting.isEmpty()) {
            tblAwaiting.setPlaceholder(new Label("No QC-approved batches awaiting warehouse entry"));
        }

        cmbWarehouse.setItems(FXCollections.observableArrayList(warehouses));
        if (!warehouses.isEmpty()) {
            cmbWarehouse.setValue(warehouses.get(0));
        }

        ObservableList<String> prodNames = FXCollections.observableArrayList();
        prodNames.add("All Products");
        for (int i = 0; i < allProducts.size(); i++) {
            prodNames.add(allProducts.get(i).getName());
        }
        cmbProductFilter.setItems(prodNames);
        cmbProductFilter.setValue("All Products");

        applyStockFilter();
    }

    private boolean hasQcApproval(String batchId) {
        for (int i = 0; i < qcRecords.size(); i++) {
            QcRecord rec = qcRecords.get(i);
            if (rec.getBatchId().equals(batchId) && "QC Approved".equals(rec.getDecision())) {
                return true;
            }
        }
        return false;
    }

    @FXML
    public void handleSelectAwaiting(MouseEvent event) {
        Batch b = tblAwaiting.getSelectionModel().getSelectedItem();
        if (b == null) {
            return;
        }
        txtQtyReceived.setText(String.valueOf(b.getFinalOutput()));
        Product p = findProductById(b.getProductId());
        if (p != null) {
            if ("Ambient".equalsIgnoreCase(p.getRequiredStorageType())) {
                rbAmbient.setSelected(true);
            } else if ("Chilled".equalsIgnoreCase(p.getRequiredStorageType())) {
                rbChilled.setSelected(true);
            } else {
                rbFrozen.setSelected(true);
            }
        }
        lblMessage.setText("");
    }

    @FXML
    public void handleAddToStock(ActionEvent event) {
        Batch b = tblAwaiting.getSelectionModel().getSelectedItem();
        if (b == null) {
            lblMessage.setText("Select a batch from Awaiting Warehouse Entry.");
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(txtQtyReceived.getText().trim());
        } catch (NumberFormatException e) {
            lblMessage.setText("Quantity received must be a positive whole number.");
            return;
        }
        if (qty <= 0 || qty > b.getFinalOutput()) {
            lblMessage.setText("Quantity must be between 1 and approved output (" + b.getFinalOutput() + ").");
            return;
        }

        WarehouseLocation loc = cmbWarehouse.getValue();
        if (loc == null) {
            lblMessage.setText("Select a warehouse location.");
            return;
        }

        String chosenStorage = rbAmbient.isSelected() ? "Ambient" : (rbChilled.isSelected() ? "Chilled" : "Frozen");
        Product product = findProductById(b.getProductId());
        if (product != null && !product.getRequiredStorageType().equalsIgnoreCase(chosenStorage)) {
            lblMessage.setText(product.getRequiredStorageType() + " product cannot go to " + chosenStorage + " storage.");
            return;
        }
        if (!loc.getStorageType().equalsIgnoreCase(chosenStorage)) {
            lblMessage.setText("Selected warehouse zone (" + loc.getName() + ") is for " + loc.getStorageType() + " storage.");
            return;
        }
        if (qty > loc.getAvailableCapacity()) {
            lblMessage.setText("Capacity exceeded in " + loc.getName() + " (Free: " + loc.getAvailableCapacity() + ").");
            return;
        }

        String remarks = txtRemarks.getText().trim();
        if (qty < b.getFinalOutput() && remarks.isEmpty()) {
            lblMessage.setText("Remarks are mandatory when received quantity is less than approved output.");
            return;
        }
        if (remarks.length() > 150) {
            lblMessage.setText("Remarks cannot exceed 150 characters.");
            return;
        }

        int shelfDays = (product != null) ? product.getShelfLifeDays() : 90;
        LocalDate mfg = (b.getManufacturedDate() != null) ? b.getManufacturedDate() : LocalDate.now();
        LocalDate expiry = mfg.plusDays(shelfDays);

        String fgId = String.format("FG-%04d", finishedGoods.size() + 1);
        FinishedGoodsItem item = new FinishedGoodsItem(fgId, b.getBatchId(), b.getProductId(),
                b.getProductName(), qty, mfg, expiry, loc.getName(), chosenStorage, remarks, LocalDate.now());
        finishedGoods.add(item);

        loc.setOccupiedQuantity(loc.getOccupiedQuantity() + qty);
        b.setStatus("Stocked");

        ArrayList<StockTransaction> txList = FileHelper.readList("stockTransactions.bin");
        String txId = String.format("TX-%05d", txList.size() + 1);
        txList.add(new StockTransaction(txId, "FINISHED_GOODS_IN", b.getProductId(), b.getProductName(),
                b.getBatchId(), qty, fgId, LocalDate.now(), UserSession.getCurrentUserId()));

        FileHelper.writeList("finishedGoods.bin", finishedGoods);
        FileHelper.writeList("warehouses.bin", warehouses);
        FileHelper.writeList("batches.bin", allBatches);
        FileHelper.writeList("stockTransactions.bin", txList);

        txtQtyReceived.clear();
        txtRemarks.clear();
        loadAll();
        lblMessage.setText("Batch " + b.getBatchId() + " added to warehouse stock.");
    }

    @FXML
    public void handleFilterStock(ActionEvent event) {
        applyStockFilter();
    }

    private void applyStockFilter() {
        String prodFilter = cmbProductFilter.getValue();
        boolean expiringOnly = chkExpiringSoon.isSelected();
        LocalDate cutoff = LocalDate.now().plusDays(30);

        ObservableList<FinishedGoodsItem> shown = FXCollections.observableArrayList();
        int totalQty = 0;
        for (int i = 0; i < finishedGoods.size(); i++) {
            FinishedGoodsItem item = finishedGoods.get(i);
            boolean matchProd = prodFilter == null || "All Products".equals(prodFilter)
                    || item.getProductName().equals(prodFilter);
            boolean matchExp = !expiringOnly || (item.getExpiryDate() != null && !item.getExpiryDate().isAfter(cutoff));
            if (matchProd && matchExp) {
                shown.add(item);
                totalQty += item.getQuantity();
            }
        }
        tblStock.setItems(shown);
        lblStockSummary.setText("Total Displayed Units: " + totalQty);
    }

    @FXML
    public void handleAdjustStock(ActionEvent event) {
        FinishedGoodsItem selected = tblStock.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblMessage.setText("Select a finished-goods row in Current Stock first.");
            return;
        }
        int deduct;
        try {
            deduct = Integer.parseInt(txtAdjustQty.getText().trim());
        } catch (NumberFormatException e) {
            lblMessage.setText("Adjustment quantity must be a positive whole number.");
            return;
        }
        if (deduct <= 0 || deduct > selected.getQuantity()) {
            lblMessage.setText("Adjustment quantity must be between 1 and " + selected.getQuantity());
            return;
        }

        selected.setQuantity(selected.getQuantity() - deduct);
        String reason = cmbAdjustReason.getValue();
        selected.setRemarks("Adjusted -" + deduct + " (" + reason + ")");

        for (int i = 0; i < warehouses.size(); i++) {
            if (warehouses.get(i).getName().equals(selected.getWarehouseLocation())) {
                warehouses.get(i).setOccupiedQuantity(Math.max(0, warehouses.get(i).getOccupiedQuantity() - deduct));
                break;
            }
        }

        ArrayList<StockTransaction> txList = FileHelper.readList("stockTransactions.bin");
        String txId = String.format("TX-%05d", txList.size() + 1);
        txList.add(new StockTransaction(txId, "FG_ADJUST_" + reason.toUpperCase(), selected.getProductId(),
                selected.getProductName(), selected.getBatchId(), deduct, selected.getId(),
                LocalDate.now(), UserSession.getCurrentUserId()));

        FileHelper.writeList("finishedGoods.bin", finishedGoods);
        FileHelper.writeList("warehouses.bin", warehouses);
        FileHelper.writeList("stockTransactions.bin", txList);

        txtAdjustQty.clear();
        applyStockFilter();
        tblStock.refresh();
        lblMessage.setText("Stock adjusted (-" + deduct + " due to " + reason + ").");
    }

    private Product findProductById(String productId) {
        for (int i = 0; i < allProducts.size(); i++) {
            if (allProducts.get(i).getId().equals(productId)) {
                return allProducts.get(i);
            }
        }
        return null;
    }

    @FXML
    public void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/supplychain/SupplyChainDashboard.fxml",
                "Supply Chain & Inventory Dashboard");
    }
}
