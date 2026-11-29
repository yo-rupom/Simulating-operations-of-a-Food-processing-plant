package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.LowStockItem;
import com.pranfoods.plant.model.Machine;
import com.pranfoods.plant.model.SparePart;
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
 * User 7, Goal 7: Add new spare parts and update spare part stock quantities.
 */
public class SparePartsController {

    @FXML private TableView<SparePart> tblParts;
    @FXML private TableColumn<SparePart, String> colPartId;
    @FXML private TableColumn<SparePart, String> colPartName;
    @FXML private TableColumn<SparePart, String> colMachineId;
    @FXML private TableColumn<SparePart, Integer> colQty;
    @FXML private TableColumn<SparePart, Integer> colReorder;
    @FXML private TableColumn<SparePart, Double> colUnitCost;
    @FXML private TableColumn<SparePart, LocalDate> colLastUpdated;

    @FXML private CheckBox chkLowStockOnly;
    @FXML private TextField txtName;
    @FXML private ComboBox<String> cmbMachine;
    @FXML private TextField txtQty;
    @FXML private TextField txtReorder;
    @FXML private TextField txtUnitCost;

    @FXML private RadioButton rbAddStock;
    @FXML private RadioButton rbUseStock;
    @FXML private ToggleGroup tgAdjust;
    @FXML private TextField txtAdjust;
    @FXML private TextField txtReason;

    @FXML private Label lblMode;
    @FXML private Label lblError;
    @FXML private Label lblSuccess;

    private ArrayList<SparePart> allParts = new ArrayList<SparePart>();
    private boolean isAddNewMode = true;
    private SparePart selectedPartForUpdate = null;

    @FXML
    public void initialize() {
        colPartId.setCellValueFactory(new PropertyValueFactory<SparePart, String>("partId"));
        colPartName.setCellValueFactory(new PropertyValueFactory<SparePart, String>("partName"));
        colMachineId.setCellValueFactory(new PropertyValueFactory<SparePart, String>("compatibleMachineId"));
        colQty.setCellValueFactory(new PropertyValueFactory<SparePart, Integer>("quantity"));
        colReorder.setCellValueFactory(new PropertyValueFactory<SparePart, Integer>("reorderLevel"));
        colUnitCost.setCellValueFactory(new PropertyValueFactory<SparePart, Double>("unitCost"));
        colLastUpdated.setCellValueFactory(new PropertyValueFactory<SparePart, LocalDate>("lastUpdated"));

        setupLowStockHighlight();

        ArrayList<Machine> machines = BinaryFileHelper.readList("machines.bin");
        for (Machine m : machines) {
            cmbMachine.getItems().add(m.getMachineId());
        }

        setAddNewMode();
        loadParts();
    }

    private void setupLowStockHighlight() {
        tblParts.setRowFactory(new Callback<TableView<SparePart>, TableRow<SparePart>>() {
            @Override
            public TableRow<SparePart> call(TableView<SparePart> tv) {
                return new TableRow<SparePart>() {
                    @Override
                    protected void updateItem(SparePart item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setStyle("");
                        } else if (item.getQuantity() <= item.getReorderLevel()) {
                            setStyle("-fx-background-color: #ffcccc;");
                        } else {
                            setStyle("");
                        }
                    }
                };
            }
        });
    }

    private void loadParts() {
        allParts = BinaryFileHelper.readList("spare_parts.bin");
        boolean lowOnly = chkLowStockOnly.isSelected();
        ArrayList<SparePart> display = new ArrayList<SparePart>();
        for (SparePart sp : allParts) {
            if (lowOnly && sp.getQuantity() > sp.getReorderLevel()) {
                continue;
            }
            display.add(sp);
        }
        tblParts.setItems(FXCollections.observableArrayList(display));
    }

    @FXML
    private void handleFilterLowStock(ActionEvent event) {
        loadParts();
    }

    @FXML
    private void handleAddNewMode(ActionEvent event) {
        setAddNewMode();
    }

    private void setAddNewMode() {
        isAddNewMode = true;
        selectedPartForUpdate = null;
        lblMode.setText("Mode: Add New Spare Part");
        lblError.setText("");
        lblSuccess.setText("");

        txtName.setDisable(false);
        cmbMachine.setDisable(false);
        txtQty.setDisable(false);
        txtReorder.setDisable(false);
        txtUnitCost.setDisable(false);

        rbAddStock.setDisable(true);
        rbUseStock.setDisable(true);
        txtAdjust.setDisable(true);
        txtReason.setDisable(true);

        txtName.clear();
        cmbMachine.setValue(null);
        txtQty.clear();
        txtReorder.clear();
        txtUnitCost.clear();
        txtAdjust.clear();
        txtReason.clear();
    }

    @FXML
    private void handleUpdateQtyMode(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");
        SparePart selected = tblParts.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblError.setText("Select a spare part row first to update quantity.");
            return;
        }
        isAddNewMode = false;
        selectedPartForUpdate = selected;
        lblMode.setText("Mode: Update Stock for " + selected.getPartId() + " (" + selected.getPartName() + ")");

        txtName.setText(selected.getPartName());
        cmbMachine.setValue(selected.getCompatibleMachineId());
        txtQty.setText(String.valueOf(selected.getQuantity()));
        txtReorder.setText(String.valueOf(selected.getReorderLevel()));
        txtUnitCost.setText(String.valueOf(selected.getUnitCost()));

        txtName.setDisable(true);
        cmbMachine.setDisable(true);
        txtQty.setDisable(true);
        txtReorder.setDisable(true);
        txtUnitCost.setDisable(true);

        rbAddStock.setDisable(false);
        rbUseStock.setDisable(false);
        rbAddStock.setSelected(true);
        txtAdjust.setDisable(false);
        txtReason.setDisable(false);
        txtAdjust.clear();
        txtReason.clear();
    }

    @FXML
    private void handleSave(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");

        if (isAddNewMode) {
            saveNewPart();
        } else {
            saveQuantityUpdate();
        }
    }

    private void saveNewPart() {
        String name = txtName.getText() == null ? "" : txtName.getText().trim();
        if (name.length() < 3 || name.length() > 40) {
            lblError.setText("Part name must be 3 to 40 characters.");
            return;
        }

        String machineId = cmbMachine.getValue();
        if (machineId == null) {
            lblError.setText("Please select a compatible machine.");
            return;
        }

        int qty = ValidationHelper.parseNonNegativeInt(txtQty.getText());
        int reorder = ValidationHelper.parseNonNegativeInt(txtReorder.getText());
        if (qty < 0 || reorder < 0) {
            lblError.setText("Quantity and reorder level must be integers >= 0.");
            return;
        }

        double unitCost = ValidationHelper.parseNonNegativeDecimalMax2(txtUnitCost.getText());
        if (unitCost <= 0) {
            lblError.setText("Unit cost must be a number greater than 0.");
            return;
        }

        for (SparePart sp : allParts) {
            if (sp.getPartName().equalsIgnoreCase(name) && sp.getCompatibleMachineId().equals(machineId)) {
                lblError.setText("Part already exists, use Update Quantity.");
                return;
            }
        }

        String newId = BinaryFileHelper.generateId("SP", allParts.size() + 1);
        SparePart newPart = new SparePart(newId, name, machineId, qty, reorder, unitCost, LocalDate.now());
        allParts.add(newPart);
        BinaryFileHelper.writeList("spare_parts.bin", allParts);

        checkLowStockAndNotify(newPart);
        lblSuccess.setText("Spare part saved successfully (" + newId + ").");
        setAddNewMode();
        loadParts();
    }

    private void saveQuantityUpdate() {
        if (selectedPartForUpdate == null) {
            lblError.setText("No part selected.");
            return;
        }
        if (tgAdjust.getSelectedToggle() == null) {
            lblError.setText("Please choose Add Stock or Use Stock.");
            return;
        }
        int adjust = ValidationHelper.parsePositiveInt(txtAdjust.getText());
        if (adjust <= 0) {
            lblError.setText("Adjustment quantity must be a positive integer.");
            return;
        }
        String reason = txtReason.getText() == null ? "" : txtReason.getText().trim();
        if (reason.length() > 100) {
            lblError.setText("Reason cannot exceed 100 characters.");
            return;
        }

        boolean isAdd = rbAddStock.isSelected();
        int current = selectedPartForUpdate.getQuantity();
        int newQty = isAdd ? (current + adjust) : (current - adjust);

        if (newQty < 0) {
            lblError.setText("Quantity cannot be negative. Available: " + current);
            return;
        }

        SparePart updatedRef = null;
        for (SparePart sp : allParts) {
            if (sp.getPartId().equals(selectedPartForUpdate.getPartId())) {
                sp.setQuantity(newQty);
                sp.setLastUpdated(LocalDate.now());
                updatedRef = sp;
                break;
            }
        }
        BinaryFileHelper.writeList("spare_parts.bin", allParts);

        if (updatedRef != null) {
            checkLowStockAndNotify(updatedRef);
        }

        lblSuccess.setText("Spare part saved successfully.");
        setAddNewMode();
        loadParts();
    }

    private void checkLowStockAndNotify(SparePart sp) {
        if (sp.getQuantity() <= sp.getReorderLevel()) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "Low Stock Alert",
                    sp.getPartName() + " is at or below reorder level (" + sp.getQuantity() + " / " + sp.getReorderLevel() + ").");
            ArrayList<LowStockItem> lowList = BinaryFileHelper.readList("low_stock.bin");
            lowList.add(new LowStockItem(sp.getPartId(), sp.getPartName(), "Spare Part",
                    sp.getQuantity(), sp.getReorderLevel(), LocalDate.now()));
            BinaryFileHelper.writeList("low_stock.bin", lowList);
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event, "MaintenanceDashboard.fxml", "Pran Foods - Maintenance Technician Dashboard");
    }
}
