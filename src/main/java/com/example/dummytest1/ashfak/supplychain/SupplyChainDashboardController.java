package com.example.dummytest1.ashfak.supplychain;

import com.example.dummytest1.ashfak.common.Batch;
import com.example.dummytest1.ashfak.common.FileHelper;
import com.example.dummytest1.ashfak.common.SceneSwitcher;
import com.example.dummytest1.ashfak.common.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

import java.util.ArrayList;
import java.util.Optional;

/**
 * Main dashboard controller for User 5 (Supply Chain & Inventory Officer).
 */
public class SupplyChainDashboardController {

    @FXML
    private Label lblUserInfo;

    @FXML
    private Label lblLowStockAlert;

    @FXML
    private Label lblPendingPoInfo;

    @FXML
    private Label lblAwaitingFgInfo;

    @FXML
    public void initialize() {
        lblUserInfo.setText("Logged in as: " + UserSession.getCurrentUserName()
                + " (ID: " + UserSession.getCurrentUserId() + ")");

        ArrayList<InventoryItem> materials = FileHelper.readList("materials.bin");
        int lowCount = 0;
        for (int i = 0; i < materials.size(); i++) {
            if (materials.get(i).isLowStock()) {
                lowCount++;
            }
        }
        lblLowStockAlert.setText("Low-Stock Items: " + lowCount);

        ArrayList<PurchaseOrder> orders = FileHelper.readList("purchaseOrders.bin");
        int pendingCount = 0;
        for (int i = 0; i < orders.size(); i++) {
            String st = orders.get(i).getStatus();
            if ("Open".equals(st) || "Awaiting Approval".equals(st) || "Partially Received".equals(st)) {
                pendingCount++;
            }
        }
        lblPendingPoInfo.setText("Pending POs: " + pendingCount);

        ArrayList<Batch> batches = FileHelper.readList("batches.bin");
        int awaitingFg = 0;
        for (int i = 0; i < batches.size(); i++) {
            if ("QC Approved".equals(batches.get(i).getStatus())) {
                awaitingFg++;
            }
        }
        lblAwaitingFgInfo.setText("Batches Awaiting Warehouse Entry: " + awaitingFg);
    }

    @FXML
    public void handleViewInventory(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/supplychain/ViewInventoryView.fxml",
                "View Current Inventory");
    }

    @FXML
    public void handleLowStock(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/supplychain/LowStockView.fxml",
                "Low-Stock Items");
    }

    @FXML
    public void handleSuppliers(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/supplychain/ManageSuppliersView.fxml",
                "Manage Suppliers");
    }

    @FXML
    public void handleCreatePo(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/supplychain/CreatePurchaseOrderView.fxml",
                "Create Purchase Order");
    }

    @FXML
    public void handlePendingOrders(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/supplychain/PendingOrdersView.fxml",
                "Track Pending Orders");
    }

    @FXML
    public void handleReceiveMaterials(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/supplychain/ReceiveMaterialsView.fxml",
                "Receive Delivered Materials");
    }

    @FXML
    public void handleIssueMaterials(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/supplychain/IssueMaterialsView.fxml",
                "Issue Materials to Batch");
    }

    @FXML
    public void handleFinishedGoods(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/supplychain/FinishedGoodsView.fxml",
                "Finished Goods Warehouse");
    }

    @FXML
    public void handleSignOut(ActionEvent event) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Sign Out");
        confirm.setHeaderText(null);
        confirm.setContentText("Do you want to sign out?");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            UserSession.logout();
            SceneSwitcher.switchScene(event,
                    "/com/example/dummytest1/ashfak/common/LoginView.fxml",
                    "Pran Foods Operations - Login");
        }
    }
}
