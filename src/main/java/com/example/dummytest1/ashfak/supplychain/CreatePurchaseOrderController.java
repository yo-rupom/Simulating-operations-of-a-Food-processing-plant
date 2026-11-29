package com.example.dummytest1.ashfak.supplychain;

import com.example.dummytest1.ashfak.common.FileHelper;
import com.example.dummytest1.ashfak.common.ResourceRequest;
import com.example.dummytest1.ashfak.common.SceneSwitcher;
import com.example.dummytest1.ashfak.common.UserSession;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

/**
 * Controller for User 5, Goal 4: Create a Purchase Order.
 * Orders >= BDT 50,000 require Plant Manager approval via requests.bin.
 */
public class CreatePurchaseOrderController {

    private static final double APPROVAL_THRESHOLD = 50000.0;
    private static final double VAT_RATE = 0.05;

    @FXML
    private TextField txtPoNumber;
    @FXML
    private DatePicker dpOrderDate;
    @FXML
    private ComboBox<Supplier> cmbSupplier;
    @FXML
    private DatePicker dpExpectedDelivery;
    @FXML
    private TextField txtPaymentTerms;
    @FXML
    private TextField txtNotes;
    @FXML
    private ComboBox<InventoryItem> cmbMaterial;
    @FXML
    private TextField txtQuantity;
    @FXML
    private TextField txtUnitPrice;
    @FXML
    private TableView<PurchaseOrderLine> tblLines;
    @FXML
    private TableColumn<PurchaseOrderLine, String> colMaterial;
    @FXML
    private TableColumn<PurchaseOrderLine, String> colUnit;
    @FXML
    private TableColumn<PurchaseOrderLine, Double> colQuantity;
    @FXML
    private TableColumn<PurchaseOrderLine, Double> colUnitPrice;
    @FXML
    private TableColumn<PurchaseOrderLine, Double> colLineTotal;
    @FXML
    private Label lblSubtotal;
    @FXML
    private Label lblVat;
    @FXML
    private Label lblGrandTotal;
    @FXML
    private Label lblMessage;

    private ArrayList<InventoryItem> allMaterials = new ArrayList<InventoryItem>();
    private ArrayList<PurchaseOrder> existingOrders = new ArrayList<PurchaseOrder>();
    private ObservableList<PurchaseOrderLine> currentLines = FXCollections.observableArrayList();
    private PurchaseOrder lastSavedOrder = null;

    @FXML
    public void initialize() {
        colMaterial.setCellValueFactory(new PropertyValueFactory<PurchaseOrderLine, String>("materialName"));
        colUnit.setCellValueFactory(new PropertyValueFactory<PurchaseOrderLine, String>("unit"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<PurchaseOrderLine, Double>("orderedQuantity"));
        colUnitPrice.setCellValueFactory(new PropertyValueFactory<PurchaseOrderLine, Double>("unitPrice"));
        colLineTotal.setCellValueFactory(new PropertyValueFactory<PurchaseOrderLine, Double>("lineTotal"));
        tblLines.setItems(currentLines);

        setupNewOrder();
    }

    private void setupNewOrder() {
        allMaterials = FileHelper.readList("materials.bin");
        existingOrders = FileHelper.readList("purchaseOrders.bin");
        ArrayList<Supplier> suppliers = FileHelper.readList("suppliers.bin");

        ObservableList<Supplier> activeSuppliers = FXCollections.observableArrayList();
        for (int i = 0; i < suppliers.size(); i++) {
            if ("Active".equalsIgnoreCase(suppliers.get(i).getStatus())) {
                activeSuppliers.add(suppliers.get(i));
            }
        }
        cmbSupplier.setItems(activeSuppliers);
        if (activeSuppliers.isEmpty()) {
            lblMessage.setText("No active supplier found. Please add/activate a supplier first.");
        }

        dpOrderDate.setValue(LocalDate.now());
        dpExpectedDelivery.setValue(LocalDate.now().plusDays(4));
        txtPoNumber.setText(generateNextPoNumber());
        txtPaymentTerms.clear();
        txtNotes.clear();
        txtQuantity.clear();
        txtUnitPrice.clear();
        cmbMaterial.setItems(FXCollections.observableArrayList());
        currentLines.clear();
        recomputeTotals();
        lblMessage.setText("");
        lastSavedOrder = null;
    }

    private String generateNextPoNumber() {
        int nextSerial = existingOrders.size() + 1;
        String year = String.valueOf(LocalDate.now().getYear());
        String candidate = String.format("PO-%s-%04d", year, nextSerial);
        for (int i = 0; i < existingOrders.size(); i++) {
            if (existingOrders.get(i).getPoNumber().equals(candidate)) {
                nextSerial++;
                candidate = String.format("PO-%s-%04d", year, nextSerial);
            }
        }
        return candidate;
    }

    @FXML
    public void handleSupplierSelected(ActionEvent event) {
        Supplier sup = cmbSupplier.getValue();
        if (sup == null) {
            return;
        }
        txtPaymentTerms.setText(sup.getPaymentTerms());
        dpExpectedDelivery.setValue(LocalDate.now().plusDays(Math.max(1, sup.getStandardLeadTimeDays())));

        ObservableList<InventoryItem> suppliedMaterials = FXCollections.observableArrayList();
        for (int i = 0; i < allMaterials.size(); i++) {
            InventoryItem item = allMaterials.get(i);
            if (sup.suppliesCategory(item.getCategory())) {
                suppliedMaterials.add(item);
            }
        }
        cmbMaterial.setItems(suppliedMaterials);
        currentLines.clear();
        recomputeTotals();
    }

    @FXML
    public void handleMaterialSelected(ActionEvent event) {
        InventoryItem item = cmbMaterial.getValue();
        if (item == null) {
            return;
        }
        double lastPrice = findLastUnitPrice(item.getItemId());
        if (lastPrice > 0) {
            txtUnitPrice.setText(String.valueOf(lastPrice));
        } else {
            txtUnitPrice.clear();
        }
    }

    private double findLastUnitPrice(String materialId) {
        for (int i = existingOrders.size() - 1; i >= 0; i--) {
            ArrayList<PurchaseOrderLine> lines = existingOrders.get(i).getLines();
            if (lines != null) {
                for (int j = 0; j < lines.size(); j++) {
                    if (lines.get(j).getMaterialId().equals(materialId)) {
                        return lines.get(j).getUnitPrice();
                    }
                }
            }
        }
        return 0.0;
    }

    @FXML
    public void handleAddLine(ActionEvent event) {
        InventoryItem item = cmbMaterial.getValue();
        if (item == null) {
            lblMessage.setText("Select a material first.");
            return;
        }
        for (int i = 0; i < currentLines.size(); i++) {
            if (currentLines.get(i).getMaterialId().equals(item.getItemId())) {
                lblMessage.setText("Material already added to this order.");
                return;
            }
        }

        double qty;
        double price;
        try {
            qty = Double.parseDouble(txtQuantity.getText().trim());
            price = Double.parseDouble(txtUnitPrice.getText().trim());
        } catch (NumberFormatException e) {
            lblMessage.setText("Quantity and unit price must be valid numbers.");
            return;
        }
        if (qty <= 0 || price <= 0) {
            lblMessage.setText("Quantity and unit price must be greater than 0.");
            return;
        }

        String lineId = "L" + (currentLines.size() + 1);
        PurchaseOrderLine line = new PurchaseOrderLine(lineId, item.getItemId(), item.getItemName(),
                item.getUnit(), qty, price);
        currentLines.add(line);
        recomputeTotals();
        txtQuantity.clear();
        lblMessage.setText("");
    }

    @FXML
    public void handleRemoveLine(ActionEvent event) {
        PurchaseOrderLine selected = tblLines.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblMessage.setText("Select a line item to remove.");
            return;
        }
        currentLines.remove(selected);
        recomputeTotals();
    }

    private void recomputeTotals() {
        double sub = 0.0;
        for (int i = 0; i < currentLines.size(); i++) {
            sub += currentLines.get(i).getLineTotal();
        }
        double vat = sub * VAT_RATE;
        double grand = sub + vat;
        lblSubtotal.setText("Subtotal: BDT " + String.format("%.2f", sub));
        lblVat.setText("VAT (5%): BDT " + String.format("%.2f", vat));
        lblGrandTotal.setText("Grand Total: BDT " + String.format("%.2f", grand));
    }

    @FXML
    public void handleSubmitOrder(ActionEvent event) {
        Supplier sup = cmbSupplier.getValue();
        if (sup == null) {
            lblMessage.setText("Select an active supplier.");
            return;
        }
        if (currentLines.isEmpty()) {
            lblMessage.setText("Add at least one line item.");
            return;
        }
        LocalDate orderDate = dpOrderDate.getValue();
        LocalDate expected = dpExpectedDelivery.getValue();
        if (expected == null || expected.isBefore(orderDate.plusDays(sup.getStandardLeadTimeDays()))) {
            lblMessage.setText("Supplier needs minimum " + sup.getStandardLeadTimeDays() + " days lead time.");
            return;
        }
        String notes = txtNotes.getText().trim();
        if (notes.length() > 200) {
            lblMessage.setText("Notes cannot exceed 200 characters.");
            return;
        }

        double sub = 0.0;
        ArrayList<PurchaseOrderLine> linesCopy = new ArrayList<PurchaseOrderLine>();
        for (int i = 0; i < currentLines.size(); i++) {
            PurchaseOrderLine l = currentLines.get(i);
            sub += l.getLineTotal();
            linesCopy.add(l);
        }
        double vat = sub * VAT_RATE;
        double grand = sub + vat;
        String status = (grand >= APPROVAL_THRESHOLD) ? "Awaiting Approval" : "Open";

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Purchase Order");
        confirm.setHeaderText(null);
        confirm.setContentText("Create " + txtPoNumber.getText() + " for " + sup.getName()
                + "\nGrand Total: BDT " + String.format("%.2f", grand)
                + "\nStatus: " + status);
        Optional<ButtonType> choice = confirm.showAndWait();
        if (!choice.isPresent() || choice.get() != ButtonType.OK) {
            return;
        }

        PurchaseOrder po = new PurchaseOrder(txtPoNumber.getText(), sup.getSupplierId(), sup.getName(),
                orderDate, expected, sup.getPaymentTerms(), notes, status, sub, vat, grand,
                UserSession.getCurrentUserId(), linesCopy);
        existingOrders.add(po);
        if (!FileHelper.writeList("purchaseOrders.bin", existingOrders)) {
            lblMessage.setText("Order could not be saved.");
            return;
        }

        if ("Awaiting Approval".equals(status)) {
            ArrayList<ResourceRequest> requests = FileHelper.readList("requests.bin");
            String reqId = String.format("REQ-%04d", requests.size() + 1);
            requests.add(new ResourceRequest(reqId, "Purchase Order", po.getPoNumber(), sup.getName(),
                    grand, UserSession.getCurrentUserId(), "Pending", LocalDate.now(), notes, ""));
            FileHelper.writeList("requests.bin", requests);
        }

        lastSavedOrder = po;
        lblMessage.setText("Purchase Order " + po.getPoNumber() + " created (" + status + ").");
    }

    @FXML
    public void handleExportPo(ActionEvent event) {
        if (lastSavedOrder == null) {
            lblMessage.setText("Submit the purchase order first before exporting.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Purchase Order");
        chooser.setInitialFileName(lastSavedOrder.getPoNumber() + ".txt");
        File file = chooser.showSaveDialog(tblLines.getScene().getWindow());
        if (file == null) {
            return;
        }
        PrintWriter writer = null;
        try {
            writer = new PrintWriter(new FileWriter(file));
            writer.println("PRAN FOODS - PURCHASE ORDER");
            writer.println("PO Number: " + lastSavedOrder.getPoNumber());
            writer.println("Supplier: " + lastSavedOrder.getSupplierName());
            writer.println("Order Date: " + lastSavedOrder.getOrderDate());
            writer.println("Expected Delivery: " + lastSavedOrder.getExpectedDeliveryDate());
            writer.println("Status: " + lastSavedOrder.getStatus());
            writer.println("--------------------------------------------");
            ArrayList<PurchaseOrderLine> lines = lastSavedOrder.getLines();
            for (int i = 0; i < lines.size(); i++) {
                PurchaseOrderLine l = lines.get(i);
                writer.println(l.getMaterialName() + " | Qty: " + l.getOrderedQuantity() + " " + l.getUnit()
                        + " | Unit Price: " + l.getUnitPrice() + " | Total: " + l.getLineTotal());
            }
            writer.println("--------------------------------------------");
            writer.println("Grand Total: BDT " + String.format("%.2f", lastSavedOrder.getGrandTotal()));
            lblMessage.setText("PO exported to " + file.getName());
        } catch (IOException e) {
            lblMessage.setText("Export failed: " + e.getMessage());
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    @FXML
    public void handleResetForm(ActionEvent event) {
        setupNewOrder();
    }

    @FXML
    public void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/supplychain/SupplyChainDashboard.fxml",
                "Supply Chain & Inventory Dashboard");
    }
}
