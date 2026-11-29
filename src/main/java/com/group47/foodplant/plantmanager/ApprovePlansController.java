package com.group47.foodplant.plantmanager;

import com.group47.foodplant.auth.SessionData;
import com.group47.foodplant.model.Machine;
import com.group47.foodplant.model.Material;
import com.group47.foodplant.model.Notification;
import com.group47.foodplant.model.ProductionPlan;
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
 * ApprovePlansController implements User-1 Goal-3:
 * Reviewing, approving, or rejecting production plans proposed by Production Supervisor.
 */
public class ApprovePlansController {

    @FXML
    private TableView<ProductionPlan> tblPlans;
    @FXML
    private TableColumn<ProductionPlan, String> colPlanId;
    @FXML
    private TableColumn<ProductionPlan, String> colProduct;
    @FXML
    private TableColumn<ProductionPlan, Integer> colQuantity;
    @FXML
    private TableColumn<ProductionPlan, String> colDate;
    @FXML
    private TableColumn<ProductionPlan, String> colSupervisor;
    @FXML
    private TableColumn<ProductionPlan, String> colStatus;

    @FXML
    private Label lblPlanDetails;
    @FXML
    private Label lblResourceCheck;

    @FXML
    private RadioButton rbApprove;
    @FXML
    private RadioButton rbReject;

    @FXML
    private TextField txtRemarks;

    @FXML
    private Label lblStatusMessage;

    private ToggleGroup decisionToggleGroup;

    @FXML
    public void initialize() {
        colPlanId.setCellValueFactory(new PropertyValueFactory<ProductionPlan, String>("planId"));
        colProduct.setCellValueFactory(new PropertyValueFactory<ProductionPlan, String>("product"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<ProductionPlan, Integer>("plannedQuantity"));
        colDate.setCellValueFactory(new PropertyValueFactory<ProductionPlan, String>("plannedDate"));
        colSupervisor.setCellValueFactory(new PropertyValueFactory<ProductionPlan, String>("supervisor"));
        colStatus.setCellValueFactory(new PropertyValueFactory<ProductionPlan, String>("status"));

        decisionToggleGroup = new ToggleGroup();
        rbApprove.setToggleGroup(decisionToggleGroup);
        rbReject.setToggleGroup(decisionToggleGroup);
        rbApprove.setSelected(true);

        lblPlanDetails.setText("Select a plan from the table above and click 'View Details'.");
        lblResourceCheck.setText("");
        lblStatusMessage.setText("");

        loadPendingPlans();
    }

    private void loadPendingPlans() {
        ArrayList<ProductionPlan> plans = FileHelper.readList("plans.bin");
        ObservableList<ProductionPlan> pendingList = FXCollections.observableArrayList();

        for (int i = 0; i < plans.size(); i++) {
            ProductionPlan p = plans.get(i);
            if ("Pending Approval".equalsIgnoreCase(p.getStatus())) {
                pendingList.add(p);
            }
        }

        tblPlans.setItems(pendingList);
        if (pendingList.isEmpty()) {
            lblStatusMessage.setText("No plans awaiting approval.");
        }
    }

    @FXML
    public void handleViewDetails(ActionEvent event) {
        ProductionPlan selected = tblPlans.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Selection Required");
            alert.setHeaderText(null);
            alert.setContentText("Select a plan first from the table.");
            alert.showAndWait();
            return;
        }

        lblPlanDetails.setText("Plan ID: " + selected.getPlanId() + " | Product: " + selected.getProduct() + "\n" +
                "Quantity: " + selected.getPlannedQuantity() + " | Date: " + selected.getPlannedDate() + "\n" +
                "Raw Materials: " + selected.getRawMaterialsRequired() + "\n" +
                "Machines: " + selected.getMachinesRequired() + " | Workers: " + selected.getWorkersRequired() + " | Duration: " + selected.getExpectedDuration());

        // Check availability against materials.bin and machines.bin
        ArrayList<Material> materials = FileHelper.readList("materials.bin");
        ArrayList<Machine> machines = FileHelper.readList("machines.bin");

        String matStatus = "Materials Check: Stock verified in inventory.";
        for (int i = 0; i < materials.size(); i++) {
            Material m = materials.get(i);
            if (m.isLowStock() && selected.getRawMaterialsRequired().toLowerCase().contains(m.getName().toLowerCase())) {
                matStatus = "Warning: " + m.getName() + " is running low (" + m.getQuantity() + " " + m.getUnit() + " in stock).";
                break;
            }
        }

        String machStatus = "Machines Check: Key production stations available.";
        for (int i = 0; i < machines.size(); i++) {
            Machine mach = machines.get(i);
            if (("Faulty".equalsIgnoreCase(mach.getStatus()) || "Under Maintenance".equalsIgnoreCase(mach.getStatus())) &&
                    selected.getMachinesRequired().contains(mach.getMachineId())) {
                machStatus = "Warning: Machine " + mach.getName() + " (" + mach.getMachineId() + ") is " + mach.getStatus() + ".";
                break;
            }
        }

        lblResourceCheck.setText(matStatus + "\n" + machStatus);
    }

    @FXML
    public void handleSubmitDecision(ActionEvent event) {
        ProductionPlan selected = tblPlans.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblStatusMessage.setText("Error: Please select a plan first.");
            return;
        }

        String remarks = txtRemarks.getText() != null ? txtRemarks.getText().trim() : "";
        boolean isReject = rbReject.isSelected();

        // Event-10: Remarks validation (at least 10 chars when rejecting)
        if (isReject && remarks.length() < 10) {
            lblStatusMessage.setText("Error: Rejection reason must contain at least 10 characters.");
            return;
        }

        // Event-12: Read plans.bin and update
        ArrayList<ProductionPlan> allPlans = FileHelper.readList("plans.bin");
        boolean updated = false;

        String managerId = SessionData.getCurrentSession() != null ? SessionData.getCurrentSession().getUserId() : "100001";
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

        for (int i = 0; i < allPlans.size(); i++) {
            ProductionPlan p = allPlans.get(i);
            if (p.getPlanId().equalsIgnoreCase(selected.getPlanId())) {
                p.setStatus(isReject ? "Rejected" : "Approved");
                p.setApproverId(managerId);
                p.setApproverRemarks(remarks);
                p.setDecisionTimestamp(timeStr);
                updated = true;
                break;
            }
        }

        if (updated) {
            FileHelper.writeList("plans.bin", allPlans);

            // Add notification for Production Supervisor
            ArrayList<Notification> notifs = FileHelper.readList("notifications.bin");
            String notifId = "NOTIF-" + System.currentTimeMillis() % 10000;
            String notifMsg = "Plan " + selected.getPlanId() + " was " + (isReject ? "Rejected" : "Approved") + " by Plant Manager: " + remarks;
            notifs.add(new Notification(notifId, "Production Supervisor", selected.getSupervisor(), notifMsg, timeStr, false));
            FileHelper.writeList("notifications.bin", notifs);

            lblStatusMessage.setText("Plan " + (isReject ? "Rejected" : "Approved") + " successfully!");
            txtRemarks.clear();
            loadPendingPlans();
            lblPlanDetails.setText("Plan processed. Select another plan if available.");
            lblResourceCheck.setText("");
        } else {
            lblStatusMessage.setText("Error: Plan was already processed or not found.");
        }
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
