package com.group47.foodplant.plantmanager;

import com.group47.foodplant.auth.SessionData;
import com.group47.foodplant.model.Budget;
import com.group47.foodplant.model.CombinedResourceItem;
import com.group47.foodplant.model.Notification;
import com.group47.foodplant.model.PurchaseOrder;
import com.group47.foodplant.model.ResourceRequest;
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
 * ResourceRequestsController implements User-1 Goal-7:
 * Reviewing and approving major resource requests and POs with monthly budget verification.
 */
public class ResourceRequestsController {

    @FXML
    private TableView<CombinedResourceItem> tblResources;
    @FXML
    private TableColumn<CombinedResourceItem, String> colItemId;
    @FXML
    private TableColumn<CombinedResourceItem, String> colType;
    @FXML
    private TableColumn<CombinedResourceItem, Double> colAmount;
    @FXML
    private TableColumn<CombinedResourceItem, String> colParty;
    @FXML
    private TableColumn<CombinedResourceItem, String> colMonth;
    @FXML
    private TableColumn<CombinedResourceItem, String> colStatus;

    @FXML
    private ComboBox<String> cmbTypeFilter;

    @FXML
    private Label lblBudgetStatus;
    @FXML
    private Label lblItemDetails;

    @FXML
    private RadioButton rbApprove;
    @FXML
    private RadioButton rbReject;

    @FXML
    private TextField txtRemarks;

    @FXML
    private Label lblMessage;

    private ToggleGroup decisionToggleGroup;
    private ObservableList<CombinedResourceItem> allPendingItems;

    @FXML
    public void initialize() {
        colItemId.setCellValueFactory(new PropertyValueFactory<CombinedResourceItem, String>("itemId"));
        colType.setCellValueFactory(new PropertyValueFactory<CombinedResourceItem, String>("recordType"));
        colAmount.setCellValueFactory(new PropertyValueFactory<CombinedResourceItem, Double>("amount"));
        colParty.setCellValueFactory(new PropertyValueFactory<CombinedResourceItem, String>("party"));
        colMonth.setCellValueFactory(new PropertyValueFactory<CombinedResourceItem, String>("budgetMonth"));
        colStatus.setCellValueFactory(new PropertyValueFactory<CombinedResourceItem, String>("status"));

        cmbTypeFilter.setItems(FXCollections.observableArrayList("All", "Material", "Maintenance", "Operational", "Purchase Order"));
        cmbTypeFilter.setValue("All");

        decisionToggleGroup = new ToggleGroup();
        rbApprove.setToggleGroup(decisionToggleGroup);
        rbReject.setToggleGroup(decisionToggleGroup);
        rbApprove.setSelected(true);

        lblItemDetails.setText("Select an item to view details and justification.");
        lblMessage.setText("");

        loadBudgetData();
        loadPendingItems();
    }

    private void loadBudgetData() {
        ArrayList<Budget> budgets = FileHelper.readList("budget.bin");
        String bText = "Budget Allocation: Not configured";
        for (int i = 0; i < budgets.size(); i++) {
            Budget b = budgets.get(i);
            if ("November 2026".equalsIgnoreCase(b.getMonth())) {
                bText = "Budget (" + b.getMonth() + ") | Allocated: BDT " + b.getAllocated() +
                        " | Reserved: BDT " + b.getReserved() +
                        " | Available: BDT " + b.getAvailable();
                break;
            }
        }
        lblBudgetStatus.setText(bText);
    }

    private void loadPendingItems() {
        ArrayList<ResourceRequest> requests = FileHelper.readList("requests.bin");
        ArrayList<PurchaseOrder> pos = FileHelper.readList("purchaseOrders.bin");

        allPendingItems = FXCollections.observableArrayList();

        // 1. Pending resource requests
        for (int i = 0; i < requests.size(); i++) {
            ResourceRequest req = requests.get(i);
            if ("Pending".equalsIgnoreCase(req.getStatus())) {
                allPendingItems.add(new CombinedResourceItem(
                        req.getRequestId(),
                        req.getType(),
                        req.getAmount(),
                        "Requester: " + req.getRequesterId(),
                        req.getBudgetMonth(),
                        req.getStatus(),
                        req.getJustification()
                ));
            }
        }

        // 2. Pending purchase orders awaiting approval
        for (int i = 0; i < pos.size(); i++) {
            PurchaseOrder po = pos.get(i);
            if ("Awaiting Approval".equalsIgnoreCase(po.getStatus())) {
                allPendingItems.add(new CombinedResourceItem(
                        po.getOrderId(),
                        "Purchase Order",
                        po.getTotal(),
                        "Supplier: " + po.getSupplierId(),
                        po.getBudgetMonth(),
                        po.getStatus(),
                        po.getNotes()
                ));
            }
        }

        applyTypeFilter();
    }

    @FXML
    public void handleFilter(ActionEvent event) {
        applyTypeFilter();
    }

    private void applyTypeFilter() {
        if (allPendingItems == null) return;
        String filter = cmbTypeFilter.getValue();

        ObservableList<CombinedResourceItem> filtered = FXCollections.observableArrayList();
        for (int i = 0; i < allPendingItems.size(); i++) {
            CombinedResourceItem item = allPendingItems.get(i);
            if (filter == null || "All".equalsIgnoreCase(filter) || item.getRecordType().equalsIgnoreCase(filter)) {
                filtered.add(item);
            }
        }
        tblResources.setItems(filtered);
    }

    @FXML
    public void handleViewDetails(ActionEvent event) {
        CombinedResourceItem selected = tblResources.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Selection Required");
            alert.setHeaderText(null);
            alert.setContentText("Select a request or purchase order from the table.");
            alert.showAndWait();
            return;
        }

        lblItemDetails.setText("Item ID: " + selected.getItemId() + " | Type: " + selected.getRecordType() + "\n" +
                "Amount: BDT " + selected.getAmount() + " | Party: " + selected.getParty() + "\n" +
                "Budget Period: " + selected.getBudgetMonth() + " | Status: " + selected.getStatus() + "\n" +
                "Justification/Notes: " + selected.getJustification());
    }

    @FXML
    public void handleSubmitDecision(ActionEvent event) {
        CombinedResourceItem selected = tblResources.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblMessage.setText("Error: Please select a request or purchase order first.");
            return;
        }

        String remarks = txtRemarks.getText() != null ? txtRemarks.getText().trim() : "";
        boolean isReject = rbReject.isSelected();

        // Event-9: Validation for rejection
        if (isReject && remarks.length() < 10) {
            lblMessage.setText("Error: Rejection reason must contain at least 10 characters.");
            return;
        }

        // Event-11 & 12: Check budget availability if approving
        ArrayList<Budget> budgets = FileHelper.readList("budget.bin");
        Budget targetBudget = null;
        for (int i = 0; i < budgets.size(); i++) {
            if (budgets.get(i).getMonth().equalsIgnoreCase(selected.getBudgetMonth())) {
                targetBudget = budgets.get(i);
                break;
            }
        }

        if (!isReject && targetBudget != null) {
            if (selected.getAmount() > targetBudget.getAvailable()) {
                double shortfall = selected.getAmount() - targetBudget.getAvailable();
                lblMessage.setText("Budget Shortfall: Exceeds available allocation by BDT " + shortfall + ". Cannot approve.");
                return;
            }
        }

        String managerId = SessionData.getCurrentSession() != null ? SessionData.getCurrentSession().getUserId() : "100001";
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

        if ("Purchase Order".equalsIgnoreCase(selected.getRecordType())) {
            ArrayList<PurchaseOrder> pos = FileHelper.readList("purchaseOrders.bin");
            for (int i = 0; i < pos.size(); i++) {
                PurchaseOrder po = pos.get(i);
                if (po.getOrderId().equalsIgnoreCase(selected.getItemId())) {
                    po.setStatus(isReject ? "Rejected" : "Open");
                    po.setApproverId(managerId);
                    po.setRemarks(remarks);
                    break;
                }
            }
            FileHelper.writeList("purchaseOrders.bin", pos);
        } else {
            ArrayList<ResourceRequest> reqs = FileHelper.readList("requests.bin");
            for (int i = 0; i < reqs.size(); i++) {
                ResourceRequest req = reqs.get(i);
                if (req.getRequestId().equalsIgnoreCase(selected.getItemId())) {
                    req.setStatus(isReject ? "Rejected" : "Approved");
                    req.setApproverId(managerId);
                    req.setRemarks(remarks);
                    req.setTimestamp(timeStr);
                    break;
                }
            }
            FileHelper.writeList("requests.bin", reqs);
        }

        // Update budget if approved
        if (!isReject && targetBudget != null) {
            targetBudget.setReserved(targetBudget.getReserved() + selected.getAmount());
            FileHelper.writeList("budget.bin", budgets);
        }

        // Add notification for requester/Supply Chain
        ArrayList<Notification> notifs = FileHelper.readList("notifications.bin");
        String notifId = "NOTIF-" + System.currentTimeMillis() % 10000;
        String notifMsg = selected.getRecordType() + " " + selected.getItemId() + " was " +
                (isReject ? "Rejected" : "Approved") + " by Plant Manager: " + remarks;
        notifs.add(new Notification(notifId, "Supply Chain & Inventory Officer", "All", notifMsg, timeStr, false));
        FileHelper.writeList("notifications.bin", notifs);

        lblMessage.setText("Decision submitted successfully: " + (isReject ? "Rejected" : "Approved"));
        txtRemarks.clear();
        loadBudgetData();
        loadPendingItems();
        lblItemDetails.setText("Item processed. Select another item if available.");
    }

    @FXML
    public void handleBackToDashboard(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/group47/foodplant/plantmanager/PlantManagerDashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Plant Manager Dashboard");
            stage.setScene(new Scene(root, 950, 650));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
