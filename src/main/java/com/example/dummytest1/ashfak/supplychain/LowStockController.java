package com.example.dummytest1.ashfak.supplychain;

import com.example.dummytest1.ashfak.common.FileHelper;
import com.example.dummytest1.ashfak.common.SceneSwitcher;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;

import java.util.ArrayList;

/**
 * Controller for User 5, Goal 2: Identify inventory items below minimum stock level.
 */
public class LowStockController {

    @FXML
    private TextField txtSearch;
    @FXML
    private ComboBox<String> cmbCategory;
    @FXML
    private Label lblStatus;
    @FXML
    private Label lblDetail;
    @FXML
    private TableView<InventoryItem> tblLowStock;
    @FXML
    private TableColumn<InventoryItem, String> colItemId;
    @FXML
    private TableColumn<InventoryItem, String> colItemName;
    @FXML
    private TableColumn<InventoryItem, String> colCategory;
    @FXML
    private TableColumn<InventoryItem, String> colUnit;
    @FXML
    private TableColumn<InventoryItem, Double> colCurrentQty;
    @FXML
    private TableColumn<InventoryItem, Double> colMinLevel;
    @FXML
    private TableColumn<InventoryItem, String> colLocation;

    private ArrayList<InventoryItem> lowStockItems = new ArrayList<InventoryItem>();

    @FXML
    public void initialize() {
        colItemId.setCellValueFactory(new PropertyValueFactory<InventoryItem, String>("itemId"));
        colItemName.setCellValueFactory(new PropertyValueFactory<InventoryItem, String>("itemName"));
        colCategory.setCellValueFactory(new PropertyValueFactory<InventoryItem, String>("category"));
        colUnit.setCellValueFactory(new PropertyValueFactory<InventoryItem, String>("unit"));
        colCurrentQty.setCellValueFactory(new PropertyValueFactory<InventoryItem, Double>("currentQuantity"));
        colMinLevel.setCellValueFactory(new PropertyValueFactory<InventoryItem, Double>("minimumStockLevel"));
        colLocation.setCellValueFactory(new PropertyValueFactory<InventoryItem, String>("storageLocation"));

        loadLowStockItems();
    }

    private void loadLowStockItems() {
        if (!FileHelper.fileExists("materials.bin")) {
            lowStockItems = new ArrayList<InventoryItem>();
            tblLowStock.setItems(FXCollections.observableArrayList());
            lblStatus.setText("Inventory data is unavailable.");
            return;
        }

        ArrayList<InventoryItem> all = FileHelper.readList("materials.bin");
        lowStockItems = new ArrayList<InventoryItem>();
        for (int i = 0; i < all.size(); i++) {
            InventoryItem item = all.get(i);
            if (item.getCurrentQuantity() < item.getMinimumStockLevel()) {
                lowStockItems.add(item);
            }
        }

        ObservableList<String> cats = FXCollections.observableArrayList();
        cats.add("All");
        for (int i = 0; i < lowStockItems.size(); i++) {
            String cat = lowStockItems.get(i).getCategory();
            if (!cats.contains(cat)) {
                cats.add(cat);
            }
        }
        cmbCategory.setItems(cats);
        cmbCategory.setValue("All");

        applyFilter();
    }

    private void applyFilter() {
        if (lowStockItems.isEmpty()) {
            tblLowStock.setItems(FXCollections.observableArrayList());
            tblLowStock.setPlaceholder(new Label("No low-stock items found"));
            lblStatus.setText("No low-stock items found.");
            return;
        }

        String search = txtSearch.getText().trim().toLowerCase();
        String cat = cmbCategory.getValue();
        ObservableList<InventoryItem> filtered = FXCollections.observableArrayList();

        for (int i = 0; i < lowStockItems.size(); i++) {
            InventoryItem item = lowStockItems.get(i);
            boolean matchCat = cat == null || "All".equals(cat) || item.getCategory().equalsIgnoreCase(cat);
            boolean matchText = search.isEmpty()
                    || item.getItemId().toLowerCase().contains(search)
                    || item.getItemName().toLowerCase().contains(search);
            if (matchCat && matchText) {
                filtered.add(item);
            }
        }

        tblLowStock.setItems(filtered);
        if (filtered.isEmpty()) {
            tblLowStock.setPlaceholder(new Label("No matching low-stock item found"));
            lblStatus.setText("No matching low-stock item found.");
        } else {
            lblStatus.setText("Found " + filtered.size() + " low-stock item(s).");
        }
    }

    @FXML
    public void handleSearch(ActionEvent event) {
        applyFilter();
    }

    @FXML
    public void handleCategoryFilter(ActionEvent event) {
        applyFilter();
    }

    @FXML
    public void handleRowSelected(MouseEvent event) {
        InventoryItem selected = tblLowStock.getSelectionModel().getSelectedItem();
        if (selected != null) {
            double shortfall = selected.getMinimumStockLevel() - selected.getCurrentQuantity();
            lblDetail.setText("Selected: " + selected.getItemName()
                    + " | Current: " + selected.getCurrentQuantity() + " " + selected.getUnit()
                    + " | Minimum: " + selected.getMinimumStockLevel() + " " + selected.getUnit()
                    + " | Shortfall to Minimum: " + shortfall + " " + selected.getUnit());
        }
    }

    @FXML
    public void handleRefresh(ActionEvent event) {
        txtSearch.clear();
        loadLowStockItems();
    }

    @FXML
    public void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/supplychain/SupplyChainDashboard.fxml",
                "Supply Chain & Inventory Dashboard");
    }
}
