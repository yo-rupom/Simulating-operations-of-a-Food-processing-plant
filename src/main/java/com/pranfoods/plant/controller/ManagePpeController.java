package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.LowStockItem;
import com.pranfoods.plant.model.PpeItem;
import com.pranfoods.plant.util.BinaryFileHelper;
import com.pranfoods.plant.util.SceneSwitcher;
import com.pranfoods.plant.util.ValidationHelper;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * User 8, Goal 6: Add new PPE items and update PPE quantities in stock.
 */
public class ManagePpeController {

    @FXML private TableView<PpeItem> tblPpe;
    @FXML private TableColumn<PpeItem, String> colItemId;
    @FXML private TableColumn<PpeItem, String> colName;
    @FXML private TableColumn<PpeItem, String> colSize;
    @FXML private TableColumn<PpeItem, Integer> colQty;
    @FXML private TableColumn<PpeItem, Integer> colMinLevel;
    @FXML private TableColumn<PpeItem, LocalDate> colLastUpdated;

    @FXML private CheckBox chkLowStockOnly;
    @FXML private TextField txtName;
    @FXML private ComboBox<String> cmbSize;
    @FXML private TextField txtQty;
    @FXML private TextField txtMin;

    @FXML private RadioButton rbAdd;
    @FXML private RadioButton rbIssue;
    @FXML private ToggleGroup tgAdjust;
    @FXML private TextField txtAdjust;

    @FXML private Label lblMode;
    @FXML private Label lblError;
    @FXML private Label lblSuccess;

    private ArrayList<PpeItem> allPpe = new ArrayList<PpeItem>();
    private boolean isAddNewMode = true;
    private PpeItem selectedForUpdate = null;

    @FXML
    public void initialize() {
        colItemId.setCellValueFactory(new PropertyValueFactory<PpeItem, String>("itemId"));
        colName.setCellValueFactory(new PropertyValueFactory<PpeItem, String>("itemName"));
        colSize.setCellValueFactory(new PropertyValueFactory<PpeItem, String>("size"));
        colQty.setCellValueFactory(new PropertyValueFactory<PpeItem, Integer>("quantity"));
        colMinLevel.setCellValueFactory(new PropertyValueFactory<PpeItem, Integer>("minimumLevel"));
        colLastUpdated.setCellValueFactory(new PropertyValueFactory<PpeItem, LocalDate>("lastUpdated"));

        setupLowStockHighlight();
        cmbSize.getItems().addAll("S", "M", "L", "XL", "Free Size", "40", "41", "42", "43");

        setAddNewMode();
        loadPpe();
    }

    private void setupLowStockHighlight() {
        tblPpe.setRowFactory(new Callback<TableView<PpeItem>, TableRow<PpeItem>>() {
            @Override
            public TableRow<PpeItem> call(TableView<PpeItem> tv) {
                return new TableRow<PpeItem>() {
                    @Override
                    protected void updateItem(PpeItem item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setStyle("");
                        } else if (item.getQuantity() <= item.getMinimumLevel()) {
                            setStyle("-fx-background-color: #ffcccc;");
                        } else {
                            setStyle("");
                        }
                    }
                };
            }
        });
    }

    private void loadPpe() {
        allPpe = BinaryFileHelper.readList("ppe.bin");
        boolean lowOnly = chkLowStockOnly.isSelected();
        ArrayList<PpeItem> display = new ArrayList<PpeItem>();
        for (PpeItem p : allPpe) {
            if (lowOnly && p.getQuantity() > p.getMinimumLevel()) {
                continue;
            }
            display.add(p);
        }
        tblPpe.setItems(FXCollections.observableArrayList(display));
    }

    @FXML
    private void handleFilterLowStock(ActionEvent event) {
        loadPpe();
    }

    @FXML
    private void handleAddItemMode(ActionEvent event) {
        setAddNewMode();
    }

    private void setAddNewMode() {
        isAddNewMode = true;
        selectedForUpdate = null;
        lblMode.setText("Mode: Add New PPE Item");
        lblError.setText("");
        lblSuccess.setText("");

        txtName.setDisable(false);
        cmbSize.setDisable(false);
        txtQty.setDisable(false);
        txtMin.setDisable(false);

        rbAdd.setDisable(true);
        rbIssue.setDisable(true);
        txtAdjust.setDisable(true);

        txtName.clear();
        cmbSize.setValue(null);
        txtQty.clear();
        txtMin.clear();
        txtAdjust.clear();
    }

    @FXML
    private void handleUpdateQtyMode(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");
        PpeItem selected = tblPpe.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblError.setText("Select a PPE row first to update quantity.");
            return;
        }
        isAddNewMode = false;
        selectedForUpdate = selected;
        lblMode.setText("Mode: Update Stock for " + selected.getItemId() + " (" + selected.getItemName() + ")");

        txtName.setText(selected.getItemName());
        cmbSize.setValue(selected.getSize());
        txtQty.setText(String.valueOf(selected.getQuantity()));
        txtMin.setText(String.valueOf(selected.getMinimumLevel()));

        txtName.setDisable(true);
        cmbSize.setDisable(true);
        txtQty.setDisable(true);
        txtMin.setDisable(true);

        rbAdd.setDisable(false);
        rbIssue.setDisable(false);
        rbAdd.setSelected(true);
        txtAdjust.setDisable(false);
        txtAdjust.clear();
    }

    @FXML
    private void handleSave(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");

        if (isAddNewMode) {
            saveNewPpe();
        } else {
            saveQuantityUpdate();
        }
    }

    private void saveNewPpe() {
        String name = txtName.getText() == null ? "" : txtName.getText().trim();
        if (name.length() < 3 || name.length() > 40) {
            lblError.setText("PPE name must be 3 to 40 characters.");
            return;
        }
        String size = cmbSize.getValue();
        if (size == null) {
            lblError.setText("Please select a size.");
            return;
        }
        int qty = ValidationHelper.parseNonNegativeInt(txtQty.getText());
        int minLevel = ValidationHelper.parseNonNegativeInt(txtMin.getText());
        if (qty < 0 || minLevel < 0) {
            lblError.setText("Quantity and minimum level must be integers >= 0.");
            return;
        }

        for (PpeItem item : allPpe) {
            if (item.getItemName().equalsIgnoreCase(name) && item.getSize().equalsIgnoreCase(size)) {
                lblError.setText("Item already exists, use Update Quantity.");
                return;
            }
        }

        String newId = BinaryFileHelper.generateId("PPE", allPpe.size() + 1);
        PpeItem newItem = new PpeItem(newId, name, size, qty, minLevel, LocalDate.now());
        allPpe.add(newItem);
        BinaryFileHelper.writeList("ppe.bin", allPpe);

        checkLowStockAndNotify(newItem);
        lblSuccess.setText("PPE record saved successfully (" + newId + ").");
        setAddNewMode();
        loadPpe();
    }

    private void saveQuantityUpdate() {
        if (selectedForUpdate == null) {
            lblError.setText("No PPE item selected.");
            return;
        }
        if (tgAdjust.getSelectedToggle() == null) {
            lblError.setText("Please select Add or Issue.");
            return;
        }
        int adjust = ValidationHelper.parsePositiveInt(txtAdjust.getText());
        if (adjust <= 0) {
            lblError.setText("Adjustment must be a positive integer.");
            return;
        }

        boolean isAdd = rbAdd.isSelected();
        int current = selectedForUpdate.getQuantity();
        if (!isAdd && adjust > current) {
            lblError.setText("Not enough stock. Available: " + current);
            return;
        }

        int newQty = isAdd ? (current + adjust) : (current - adjust);
        PpeItem updatedRef = null;
        for (PpeItem p : allPpe) {
            if (p.getItemId().equals(selectedForUpdate.getItemId())) {
                p.setQuantity(newQty);
                p.setLastUpdated(LocalDate.now());
                updatedRef = p;
                break;
            }
        }
        BinaryFileHelper.writeList("ppe.bin", allPpe);

        if (updatedRef != null) {
            checkLowStockAndNotify(updatedRef);
        }

        lblSuccess.setText("PPE record saved successfully.");
        setAddNewMode();
        loadPpe();
    }

    private void checkLowStockAndNotify(PpeItem item) {
        if (item.getQuantity() <= item.getMinimumLevel()) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "Low PPE Stock Alert",
                    item.getItemName() + " (" + item.getSize() + ") is at or below minimum level ("
                    + item.getQuantity() + " / " + item.getMinimumLevel() + ").");
            ArrayList<LowStockItem> lowList = BinaryFileHelper.readList("low_stock.bin");
            lowList.add(new LowStockItem(item.getItemId(), item.getItemName() + " (" + item.getSize() + ")",
                    "PPE", item.getQuantity(), item.getMinimumLevel(), LocalDate.now()));
            BinaryFileHelper.writeList("low_stock.bin", lowList);
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event, "SafetyDashboard.fxml", "Pran Foods - Safety Officer Dashboard");
    }
}
