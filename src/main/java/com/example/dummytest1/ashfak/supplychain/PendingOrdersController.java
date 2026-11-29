package com.example.dummytest1.ashfak.supplychain;

import com.example.dummytest1.ashfak.common.FileHelper;
import com.example.dummytest1.ashfak.common.ResourceRequest;
import com.example.dummytest1.ashfak.common.SceneSwitcher;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Controller for User 5, Goal 5: Track pending supplier orders.
 */
public class PendingOrdersController {

    @FXML
    private TextField txtSearchPo;
    @FXML
    private ComboBox<String> cmbStatusFilter;
    @FXML
    private ComboBox<String> cmbSupplierFilter;
    @FXML
    private CheckBox chkOverdueOnly;
    @FXML
    private Label lblSummary;
    @FXML
    private TableView<PurchaseOrder> tblOrders;
    @FXML
    private TableColumn<PurchaseOrder, String> colPoNumber;
    @FXML
    private TableColumn<PurchaseOrder, String> colSupplier;
    @FXML
    private TableColumn<PurchaseOrder, LocalDate> colOrderDate;
    @FXML
    private TableColumn<PurchaseOrder, LocalDate> colExpectedDate;
    @FXML
    private TableColumn<PurchaseOrder, Long> colDaysLeft;
    @FXML
    private TableColumn<PurchaseOrder, String> colStatus;
    @FXML
    private TableColumn<PurchaseOrder, Double> colReceivedPct;
    @FXML
    private TableColumn<PurchaseOrder, Double> colGrandTotal;
    @FXML
    private DatePicker dpNewDelivery;
    @FXML
    private TextField txtReason;
    @FXML
    private TextArea taDetails;
    @FXML
    private Label lblMessage;

    private ArrayList<PurchaseOrder> allOrders = new ArrayList<PurchaseOrder>();

    @FXML
    public void initialize() {
        colPoNumber.setCellValueFactory(new PropertyValueFactory<PurchaseOrder, String>("poNumber"));
        colSupplier.setCellValueFactory(new PropertyValueFactory<PurchaseOrder, String>("supplierName"));
        colOrderDate.setCellValueFactory(new PropertyValueFactory<PurchaseOrder, LocalDate>("orderDate"));
        colExpectedDate.setCellValueFactory(new PropertyValueFactory<PurchaseOrder, LocalDate>("expectedDeliveryDate"));
        colDaysLeft.setCellValueFactory(new PropertyValueFactory<PurchaseOrder, Long>("daysLeft"));
        colStatus.setCellValueFactory(new PropertyValueFactory<PurchaseOrder, String>("status"));
        colReceivedPct.setCellValueFactory(new PropertyValueFactory<PurchaseOrder, Double>("receivedPercent"));
        colGrandTotal.setCellValueFactory(new PropertyValueFactory<PurchaseOrder, Double>("grandTotal"));

        cmbStatusFilter.setItems(FXCollections.observableArrayList(
                "All Pending", "Awaiting Approval", "Open", "Partially Received"));
        cmbStatusFilter.setValue("All Pending");

        loadOrders();
    }

    private void loadOrders() {
        allOrders = FileHelper.readList("purchaseOrders.bin");

        ObservableList<String> supplierNames = FXCollections.observableArrayList();
        supplierNames.add("All");
        for (int i = 0; i < allOrders.size(); i++) {
            PurchaseOrder po = allOrders.get(i);
            if (isPendingStatus(po.getStatus()) && !supplierNames.contains(po.getSupplierName())) {
                supplierNames.add(po.getSupplierName());
            }
        }
        cmbSupplierFilter.setItems(supplierNames);
        cmbSupplierFilter.setValue("All");

        applyFilter();
    }

    private boolean isPendingStatus(String status) {
        return "Awaiting Approval".equals(status)
                || "Open".equals(status)
                || "Partially Received".equals(status);
    }

    private void applyFilter() {
        String search = txtSearchPo.getText().trim().toLowerCase();
        String statusFilter = cmbStatusFilter.getValue();
        String supFilter = cmbSupplierFilter.getValue();
        boolean overdueOnly = chkOverdueOnly.isSelected();

        ObservableList<PurchaseOrder> shown = FXCollections.observableArrayList();
        int overdueCount = 0;

        for (int i = 0; i < allOrders.size(); i++) {
            PurchaseOrder po = allOrders.get(i);
            if (!isPendingStatus(po.getStatus())) {
                continue;
            }
            if (po.getDaysLeft() < 0) {
                overdueCount++;
            }

            boolean matchStatus = statusFilter == null || "All Pending".equals(statusFilter)
                    || po.getStatus().equals(statusFilter);
            boolean matchSupplier = supFilter == null || "All".equals(supFilter)
                    || po.getSupplierName().equals(supFilter);
            boolean matchSearch = search.isEmpty()
                    || po.getPoNumber().toLowerCase().contains(search);
            boolean matchOverdue = !overdueOnly || po.getDaysLeft() < 0;

            if (matchStatus && matchSupplier && matchSearch && matchOverdue) {
                shown.add(po);
            }
        }

        tblOrders.setItems(shown);
        if (shown.isEmpty()) {
            tblOrders.setPlaceholder(new Label("No pending purchase orders"));
        }
        lblSummary.setText("Showing " + shown.size() + " pending PO(s) | Total Overdue: " + overdueCount);
    }

    @FXML
    public void handleFilter(ActionEvent event) {
        applyFilter();
    }

    @FXML
    public void handleViewDetails(ActionEvent event) {
        PurchaseOrder selected = tblOrders.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblMessage.setText("Select an order first.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("PO: ").append(selected.getPoNumber())
                .append(" | Supplier: ").append(selected.getSupplierName())
                .append(" | Status: ").append(selected.getStatus())
                .append(" | Notes: ").append(selected.getNotes()).append("\n");
        if (selected.getRevisionNote() != null && !selected.getRevisionNote().isEmpty()) {
            sb.append("Revisions: ").append(selected.getRevisionNote()).append("\n");
        }
        ArrayList<PurchaseOrderLine> lines = selected.getLines();
        for (int i = 0; i < lines.size(); i++) {
            PurchaseOrderLine l = lines.get(i);
            sb.append(" - ").append(l.getMaterialName())
                    .append(": Ordered ").append(l.getOrderedQuantity()).append(" ").append(l.getUnit())
                    .append(", Received ").append(l.getReceivedQuantity())
                    .append(", Remaining ").append(l.getRemainingQuantity()).append("\n");
        }
        taDetails.setText(sb.toString());
        lblMessage.setText("");
    }

    @FXML
    public void handleUpdateDate(ActionEvent event) {
        PurchaseOrder selected = tblOrders.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblMessage.setText("Select an order first.");
            return;
        }
        LocalDate newDate = dpNewDelivery.getValue();
        if (newDate == null || newDate.isBefore(selected.getOrderDate())) {
            lblMessage.setText("New expected delivery date must be on or after the order date.");
            return;
        }
        LocalDate oldDate = selected.getExpectedDeliveryDate();
        selected.setExpectedDeliveryDate(newDate);
        selected.setRevisionNote("Delivery date changed from " + oldDate + " to " + newDate + " on " + LocalDate.now());
        FileHelper.writeList("purchaseOrders.bin", allOrders);
        applyFilter();
        lblMessage.setText("Delivery date updated for " + selected.getPoNumber());
    }

    @FXML
    public void handleCancelOrder(ActionEvent event) {
        PurchaseOrder selected = tblOrders.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblMessage.setText("Select an order first.");
            return;
        }
        if ("Partially Received".equals(selected.getStatus()) || selected.getReceivedPercent() > 0) {
            lblMessage.setText("Received orders cannot be cancelled - use Close Short.");
            return;
        }
        String reason = txtReason.getText().trim();
        if (reason.length() < 10) {
            lblMessage.setText("Cancellation reason must be at least 10 characters.");
            return;
        }
        selected.setStatus("Cancelled");
        selected.setRevisionNote("Cancelled: " + reason);
        FileHelper.writeList("purchaseOrders.bin", allOrders);

        ArrayList<ResourceRequest> requests = FileHelper.readList("requests.bin");
        for (int i = 0; i < requests.size(); i++) {
            if (selected.getPoNumber().equals(requests.get(i).getPoNumber())) {
                requests.get(i).setStatus("Cancelled");
            }
        }
        FileHelper.writeList("requests.bin", requests);

        txtReason.clear();
        applyFilter();
        lblMessage.setText("Order " + selected.getPoNumber() + " cancelled.");
    }

    @FXML
    public void handleCloseShort(ActionEvent event) {
        PurchaseOrder selected = tblOrders.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblMessage.setText("Select a Partially Received order first.");
            return;
        }
        if (!"Partially Received".equals(selected.getStatus())) {
            lblMessage.setText("Only Partially Received orders can be closed short.");
            return;
        }
        String reason = txtReason.getText().trim();
        if (reason.length() < 10) {
            lblMessage.setText("Close-short reason must be at least 10 characters.");
            return;
        }
        selected.setStatus("Closed (Short)");
        selected.setRevisionNote("Closed Short: " + reason);
        FileHelper.writeList("purchaseOrders.bin", allOrders);
        txtReason.clear();
        applyFilter();
        lblMessage.setText("Order " + selected.getPoNumber() + " marked Closed (Short).");
    }

    @FXML
    public void handleReceiveSelected(ActionEvent event) {
        PurchaseOrder selected = tblOrders.getSelectionModel().getSelectedItem();
        if (selected == null) {
            SceneSwitcher.switchScene(event,
                    "/com/example/dummytest1/ashfak/supplychain/ReceiveMaterialsView.fxml",
                    "Receive Delivered Materials");
            return;
        }
        if ("Awaiting Approval".equals(selected.getStatus())) {
            lblMessage.setText("Cannot receive an order that is still Awaiting Approval.");
            return;
        }
        try {
            FXMLLoader loader = SceneSwitcher.getLoader(
                    "/com/example/dummytest1/ashfak/supplychain/ReceiveMaterialsView.fxml");
            Parent root = loader.load();
            ReceiveMaterialsController controller = loader.getController();
            controller.preselectPo(selected.getPoNumber());
            SceneSwitcher.showLoadedScene(event, root, "Receive Delivered Materials");
        } catch (IOException e) {
            e.printStackTrace();
            lblMessage.setText("Could not open Receive Materials screen.");
        }
    }

    @FXML
    public void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/supplychain/SupplyChainDashboard.fxml",
                "Supply Chain & Inventory Dashboard");
    }
}
