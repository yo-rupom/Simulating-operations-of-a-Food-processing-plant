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
 * Controller for User 5, Goal 1: View current inventory levels.
 */
public class ViewInventoryController {

    @FXML
    private TextField txtSearch;
    @FXML
    private ComboBox<String> cmbCategory;
    @FXML
    private Label lblStatus;
    @FXML
    private Label lblDetail;
    @FXML
    private TableView<InventoryItem> tblInventory;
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

    private ArrayList<InventoryItem> allItems = new ArrayList<InventoryItem>();

    @FXML
    public void initialize() {
        colItemId.setCellValueFactory(new PropertyValueFactory<InventoryItem, String>("itemId"));
        colItemName.setCellValueFactory(new PropertyValueFactory<InventoryItem, String>("itemName"));
        colCategory.setCellValueFactory(new PropertyValueFactory<InventoryItem, String>("category"));
        colUnit.setCellValueFactory(new PropertyValueFactory<InventoryItem, String>("unit"));
        colCurrentQty.setCellValueFactory(new PropertyValueFactory<InventoryItem, Double>("currentQuantity"));
        colMinLevel.setCellValueFactory(new PropertyValueFactory<InventoryItem, Double>("minimumStockLevel"));
        colLocation.setCellValueFactory(new PropertyValueFactory<InventoryItem, String>("storageLocation"));

        loadFromFile();
    }

    private void loadFromFile() {
        if (!FileHelper.fileExists("materials.bin")) {
            allItems = new ArrayList<InventoryItem>();
            tblInventory.setItems(FXCollections.observableArrayList());
            lblStatus.setText("Inventory data is unavailable (materials.bin missing).");
            return;
        }
        allItems = FileHelper.readList("materials.bin");
        populateCategories();
        applyFilter();
    }

    private void populateCategories() {
        ObservableList<String> cats = FXCollections.observableArrayList();
        cats.add("All");
        for (int i = 0; i < allItems.size(); i++) {
            String cat = allItems.get(i).getCategory();
            if (cat != null && !cats.contains(cat)) {
                cats.add(cat);
            }
        }
        cmbCategory.setItems(cats);
        cmbCategory.setValue("All");
    }

    private void applyFilter() {
        String search = txtSearch.getText().trim().toLowerCase();
        String selectedCat = cmbCategory.getValue();
        ObservableList<InventoryItem> filtered = FXCollections.observableArrayList();

        for (int i = 0; i < allItems.size(); i++) {
            InventoryItem item = allItems.get(i);
            boolean matchCat = selectedCat == null || "All".equals(selectedCat)
                    || item.getCategory().equalsIgnoreCase(selectedCat);
            boolean matchText = search.isEmpty()
                    || item.getItemId().toLowerCase().contains(search)
                    || item.getItemName().toLowerCase().contains(search);
            if (matchCat && matchText) {
                filtered.add(item);
            }
        }

        tblInventory.setItems(filtered);
        if (filtered.isEmpty()) {
            tblInventory.setPlaceholder(new Label("No matching inventory item found"));
            lblStatus.setText("No matching inventory item found.");
        } else {
            lblStatus.setText("Showing " + filtered.size() + " inventory item(s).");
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
        InventoryItem selected = tblInventory.getSelectionModel().getSelectedItem();
        if (selected != null) {
            lblDetail.setText("Selected: " + selected.getItemId() + " | " + selected.getItemName()
                    + " | Available: " + selected.getCurrentQuantity() + " " + selected.getUnit()
                    + " | Quarantine: " + selected.getQuarantineQuantity() + " " + selected.getUnit()
                    + " | Min Level: " + selected.getMinimumStockLevel()
                    + " | Location: " + selected.getStorageLocation()
                    + " | Lots: " + selected.getLots().size());
        }
    }

    @FXML
    public void handleRefresh(ActionEvent event) {
        txtSearch.clear();
        loadFromFile();
        lblDetail.setText("Inventory refreshed.");
    }

    @FXML
    public void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/supplychain/SupplyChainDashboard.fxml",
                "Supply Chain & Inventory Dashboard");
    }
}
