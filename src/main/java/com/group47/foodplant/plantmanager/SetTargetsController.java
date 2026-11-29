package com.group47.foodplant.plantmanager;

import com.group47.foodplant.auth.SessionData;
import com.group47.foodplant.model.Product;
import com.group47.foodplant.model.ProductionTarget;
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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Optional;

/**
 * SetTargetsController implements User-1 Goal-2:
 * Setting daily and weekly production targets within product capacities.
 */
public class SetTargetsController {

    @FXML
    private ComboBox<String> cmbProduct;

    @FXML
    private RadioButton rbDaily;
    @FXML
    private RadioButton rbWeekly;

    @FXML
    private Label lblUnit;
    @FXML
    private Label lblMaxCapacity;
    @FXML
    private Label lblActiveTarget;

    @FXML
    private TextField txtStartDate;
    @FXML
    private TextField txtTargetQty;

    @FXML
    private Label lblMessage;

    @FXML
    private TableView<ProductionTarget> tblTargets;
    @FXML
    private TableColumn<ProductionTarget, String> colProduct;
    @FXML
    private TableColumn<ProductionTarget, String> colPeriodType;
    @FXML
    private TableColumn<ProductionTarget, String> colStartDate;
    @FXML
    private TableColumn<ProductionTarget, Integer> colTargetQty;
    @FXML
    private TableColumn<ProductionTarget, String> colSetBy;
    @FXML
    private TableColumn<ProductionTarget, String> colStatus;

    private ToggleGroup periodToggleGroup;
    private ArrayList<Product> productList;

    @FXML
    public void initialize() {
        // Setup columns
        colProduct.setCellValueFactory(new PropertyValueFactory<ProductionTarget, String>("product"));
        colPeriodType.setCellValueFactory(new PropertyValueFactory<ProductionTarget, String>("periodType"));
        colStartDate.setCellValueFactory(new PropertyValueFactory<ProductionTarget, String>("startDate"));
        colTargetQty.setCellValueFactory(new PropertyValueFactory<ProductionTarget, Integer>("targetQuantity"));
        colSetBy.setCellValueFactory(new PropertyValueFactory<ProductionTarget, String>("setBy"));
        colStatus.setCellValueFactory(new PropertyValueFactory<ProductionTarget, String>("status"));

        periodToggleGroup = new ToggleGroup();
        rbDaily.setToggleGroup(periodToggleGroup);
        rbWeekly.setToggleGroup(periodToggleGroup);
        rbDaily.setSelected(true);

        txtStartDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        lblMessage.setText("");

        loadProductsAndTargets();
    }

    private void loadProductsAndTargets() {
        productList = FileHelper.readList("products.bin");
        ObservableList<String> productNames = FXCollections.observableArrayList();
        for (int i = 0; i < productList.size(); i++) {
            productNames.add(productList.get(i).getName());
        }
        cmbProduct.setItems(productNames);
        if (!productNames.isEmpty()) {
            cmbProduct.setValue(productNames.get(0));
            updateProductInfo(productNames.get(0));
        }

        refreshTargetsTable();
    }

    @FXML
    public void handleProductSelect(ActionEvent event) {
        String selected = cmbProduct.getValue();
        if (selected != null) {
            updateProductInfo(selected);
        }
    }

    private void updateProductInfo(String productName) {
        Product found = null;
        for (int i = 0; i < productList.size(); i++) {
            if (productList.get(i).getName().equalsIgnoreCase(productName)) {
                found = productList.get(i);
                break;
            }
        }
        if (found != null) {
            lblUnit.setText("Unit: " + found.getUnit());
            if (rbDaily.isSelected()) {
                lblMaxCapacity.setText("Max Daily Capacity: " + found.getMaxDailyCapacity() + " " + found.getUnit());
            } else {
                lblMaxCapacity.setText("Max Weekly Capacity: " + found.getMaxWeeklyCapacity() + " " + found.getUnit());
            }

            // Find current active target
            ArrayList<ProductionTarget> targets = FileHelper.readList("targets.bin");
            String activeText = "Currently Active Target: None";
            for (int i = 0; i < targets.size(); i++) {
                ProductionTarget t = targets.get(i);
                if (t.getProduct().equalsIgnoreCase(productName) && "Active".equalsIgnoreCase(t.getStatus())) {
                    activeText = "Currently Active Target: " + t.getTargetQuantity() + " (" + t.getPeriodType() + ")";
                    break;
                }
            }
            lblActiveTarget.setText(activeText);
        }
    }

    @FXML
    public void handlePeriodChange(ActionEvent event) {
        String selected = cmbProduct.getValue();
        if (selected != null) {
            updateProductInfo(selected);
        }
    }

    @FXML
    public void handleSaveTarget(ActionEvent event) {
        String product = cmbProduct.getValue();
        String periodType = rbDaily.isSelected() ? "Daily" : "Weekly";
        String startDate = txtStartDate.getText() != null ? txtStartDate.getText().trim() : "";
        String qtyStr = txtTargetQty.getText() != null ? txtTargetQty.getText().trim() : "";

        // Event-8 & 9: Validation
        if (product == null || product.isEmpty()) {
            lblMessage.setText("Error: Please select a product.");
            return;
        }

        int quantity = 0;
        try {
            quantity = Integer.parseInt(qtyStr);
            if (quantity <= 0) {
                lblMessage.setText("Error: Target quantity must be a positive whole number.");
                return;
            }
        } catch (NumberFormatException e) {
            lblMessage.setText("Error: Quantity must be a valid integer number.");
            return;
        }

        if (startDate.isEmpty()) {
            lblMessage.setText("Error: Please enter a start date (dd-MM-yyyy).");
            return;
        }

        // Event-10 & 11: Verify capacity
        Product currentProduct = null;
        for (int i = 0; i < productList.size(); i++) {
            if (productList.get(i).getName().equalsIgnoreCase(product)) {
                currentProduct = productList.get(i);
                break;
            }
        }

        if (currentProduct != null) {
            int maxCap = "Daily".equalsIgnoreCase(periodType) ? currentProduct.getMaxDailyCapacity() : currentProduct.getMaxWeeklyCapacity();
            if (quantity > maxCap) {
                lblMessage.setText("Error: Quantity exceeds max " + periodType.toLowerCase() + " capacity (" + maxCap + " units).");
                return;
            }
        }

        // Event-12 & 13: Check if active target already exists for same product and period
        ArrayList<ProductionTarget> targets = FileHelper.readList("targets.bin");
        for (int i = 0; i < targets.size(); i++) {
            ProductionTarget existing = targets.get(i);
            if (existing.getProduct().equalsIgnoreCase(product) &&
                    existing.getPeriodType().equalsIgnoreCase(periodType) &&
                    "Active".equalsIgnoreCase(existing.getStatus())) {

                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Target Already Exists");
                confirm.setHeaderText(null);
                confirm.setContentText("A target already exists (" + existing.getTargetQuantity() + " units). Replace it?");
                Optional<ButtonType> res = confirm.showAndWait();
                if (res.isPresent() && res.get() == ButtonType.OK) {
                    existing.setStatus("Superseded");
                } else {
                    lblMessage.setText("Target update cancelled.");
                    return;
                }
            }
        }

        // Event-14: Main Flow - Create target record and write to targets.bin
        String targetId = "TGT-" + System.currentTimeMillis() % 10000;
        String managerId = SessionData.getCurrentSession() != null ? SessionData.getCurrentSession().getUserId() : "100001";
        ProductionTarget newTarget = new ProductionTarget(targetId, product, periodType, startDate, quantity, managerId, "Active");
        targets.add(newTarget);

        FileHelper.writeList("targets.bin", targets);

        // Event-15: Refresh table & show success
        refreshTargetsTable();
        updateProductInfo(product);
        lblMessage.setText("Target saved successfully! ID: " + targetId);
    }

    @FXML
    public void handleSetAnotherTarget(ActionEvent event) {
        txtTargetQty.clear();
        lblMessage.setText("");
        txtStartDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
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

    private void refreshTargetsTable() {
        ArrayList<ProductionTarget> targets = FileHelper.readList("targets.bin");
        ObservableList<ProductionTarget> obsList = FXCollections.observableArrayList();
        for (int i = 0; i < targets.size(); i++) {
            obsList.add(targets.get(i));
        }
        tblTargets.setItems(obsList);
    }
}
