package com.example.dummytest1.ashfak.supplychain;

import com.example.dummytest1.ashfak.common.FileHelper;
import com.example.dummytest1.ashfak.common.SceneSwitcher;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.ArrayList;
import java.util.Optional;

/**
 * Controller for User 5, Goal 3: Add, update, and view supplier information.
 */
public class ManageSuppliersController {

    @FXML
    private TextField txtSearch;
    @FXML
    private ComboBox<String> cmbStatusFilter;
    @FXML
    private TableView<Supplier> tblSuppliers;
    @FXML
    private TableColumn<Supplier, String> colId;
    @FXML
    private TableColumn<Supplier, String> colName;
    @FXML
    private TableColumn<Supplier, String> colContact;
    @FXML
    private TableColumn<Supplier, String> colPhone;
    @FXML
    private TableColumn<Supplier, String> colEmail;
    @FXML
    private TableColumn<Supplier, String> colTerms;
    @FXML
    private TableColumn<Supplier, String> colCategories;
    @FXML
    private TableColumn<Supplier, String> colStatus;

    @FXML
    private TextField txtSupplierId;
    @FXML
    private TextField txtName;
    @FXML
    private TextField txtContactPerson;
    @FXML
    private TextField txtPhone;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtAddress;
    @FXML
    private ComboBox<String> cmbPaymentTerms;
    @FXML
    private TextField txtLeadTime;
    @FXML
    private CheckBox chkSweeteners;
    @FXML
    private CheckBox chkFruits;
    @FXML
    private CheckBox chkGrains;
    @FXML
    private CheckBox chkPackaging;
    @FXML
    private CheckBox chkAdditives;
    @FXML
    private RadioButton rbActive;
    @FXML
    private RadioButton rbInactive;
    @FXML
    private ToggleGroup tgStatus;
    @FXML
    private Label lblMessage;
    @FXML
    private Label lblStats;

    private ArrayList<Supplier> suppliers = new ArrayList<Supplier>();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<Supplier, String>("supplierId"));
        colName.setCellValueFactory(new PropertyValueFactory<Supplier, String>("name"));
        colContact.setCellValueFactory(new PropertyValueFactory<Supplier, String>("contactPerson"));
        colPhone.setCellValueFactory(new PropertyValueFactory<Supplier, String>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<Supplier, String>("email"));
        colTerms.setCellValueFactory(new PropertyValueFactory<Supplier, String>("paymentTerms"));
        colCategories.setCellValueFactory(new PropertyValueFactory<Supplier, String>("categoriesSupplied"));
        colStatus.setCellValueFactory(new PropertyValueFactory<Supplier, String>("status"));

        cmbStatusFilter.setItems(FXCollections.observableArrayList("All", "Active", "Inactive"));
        cmbStatusFilter.setValue("All");

        cmbPaymentTerms.setItems(FXCollections.observableArrayList("Cash", "Net-15", "Net-30"));
        cmbPaymentTerms.setValue("Net-30");

        loadSuppliers();
        prepareNewSupplier();
    }

    private void loadSuppliers() {
        suppliers = FileHelper.readList("suppliers.bin");
        applyFilter();
    }

    private void applyFilter() {
        String query = txtSearch.getText().trim().toLowerCase();
        String status = cmbStatusFilter.getValue();
        ObservableList<Supplier> list = FXCollections.observableArrayList();

        for (int i = 0; i < suppliers.size(); i++) {
            Supplier s = suppliers.get(i);
            boolean matchStatus = status == null || "All".equals(status) || s.getStatus().equalsIgnoreCase(status);
            boolean matchText = query.isEmpty()
                    || s.getSupplierId().toLowerCase().contains(query)
                    || s.getName().toLowerCase().contains(query);
            if (matchStatus && matchText) {
                list.add(s);
            }
        }
        tblSuppliers.setItems(list);
    }

    private void prepareNewSupplier() {
        int nextNum = suppliers.size() + 1;
        String nextId = String.format("SUP-%03d", nextNum);
        for (int i = 0; i < suppliers.size(); i++) {
            if (suppliers.get(i).getSupplierId().equals(nextId)) {
                nextNum++;
                nextId = String.format("SUP-%03d", nextNum);
            }
        }
        txtSupplierId.setText(nextId);
        txtName.clear();
        txtContactPerson.clear();
        txtPhone.clear();
        txtEmail.clear();
        txtAddress.clear();
        txtLeadTime.setText("3");
        cmbPaymentTerms.setValue("Net-30");
        chkSweeteners.setSelected(false);
        chkFruits.setSelected(false);
        chkGrains.setSelected(false);
        chkPackaging.setSelected(false);
        chkAdditives.setSelected(false);
        rbActive.setSelected(true);
        lblMessage.setText("");
    }

    @FXML
    public void handleFilter(ActionEvent event) {
        applyFilter();
    }

    @FXML
    public void handleNewSupplier(ActionEvent event) {
        prepareNewSupplier();
    }

    @FXML
    public void handleLoadSelected(ActionEvent event) {
        Supplier selected = tblSuppliers.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblMessage.setText("Select a supplier row first.");
            return;
        }
        txtSupplierId.setText(selected.getSupplierId());
        txtName.setText(selected.getName());
        txtContactPerson.setText(selected.getContactPerson());
        txtPhone.setText(selected.getPhone());
        txtEmail.setText(selected.getEmail());
        txtAddress.setText(selected.getAddress());
        cmbPaymentTerms.setValue(selected.getPaymentTerms());
        txtLeadTime.setText(String.valueOf(selected.getStandardLeadTimeDays()));

        String cats = selected.getCategoriesSupplied();
        chkSweeteners.setSelected(cats.contains("Sweeteners"));
        chkFruits.setSelected(cats.contains("Fruits"));
        chkGrains.setSelected(cats.contains("Grains"));
        chkPackaging.setSelected(cats.contains("Packaging"));
        chkAdditives.setSelected(cats.contains("Additives"));

        if ("Active".equalsIgnoreCase(selected.getStatus())) {
            rbActive.setSelected(true);
        } else {
            rbInactive.setSelected(true);
        }
        lblMessage.setText("Loaded " + selected.getSupplierId() + " for editing.");
    }

    @FXML
    public void handleSaveSupplier(ActionEvent event) {
        String err = validateForm();
        if (!err.isEmpty()) {
            lblMessage.setText(err);
            return;
        }

        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        for (int i = 0; i < suppliers.size(); i++) {
            Supplier existing = suppliers.get(i);
            if (existing.getSupplierId().equals(txtSupplierId.getText().trim())) {
                lblMessage.setText("Click 'Add New Mode' before adding a new supplier.");
                return;
            }
            if (existing.getName().equalsIgnoreCase(name) && existing.getPhone().equals(phone)) {
                lblMessage.setText("Supplier already exists (ID " + existing.getSupplierId() + ").");
                return;
            }
        }

        Supplier newSup = buildSupplierFromForm();
        suppliers.add(newSup);
        FileHelper.writeList("suppliers.bin", suppliers);
        applyFilter();
        prepareNewSupplier();
        lblMessage.setText("Supplier added successfully.");
    }

    @FXML
    public void handleUpdateSupplier(ActionEvent event) {
        String err = validateForm();
        if (!err.isEmpty()) {
            lblMessage.setText(err);
            return;
        }

        String id = txtSupplierId.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        int targetIndex = -1;

        for (int i = 0; i < suppliers.size(); i++) {
            Supplier s = suppliers.get(i);
            if (s.getSupplierId().equals(id)) {
                targetIndex = i;
            } else {
                if (s.getPhone().equals(phone)) {
                    lblMessage.setText("Phone number already used by supplier " + s.getSupplierId());
                    return;
                }
                if (s.getEmail().equalsIgnoreCase(email)) {
                    lblMessage.setText("Email already used by supplier " + s.getSupplierId());
                    return;
                }
            }
        }

        if (targetIndex == -1) {
            lblMessage.setText("Select an existing supplier and click 'Load Selected for Update' first.");
            return;
        }

        Supplier updated = buildSupplierFromForm();
        if ("Inactive".equalsIgnoreCase(updated.getStatus())) {
            int openOrders = countOpenOrdersForSupplier(id);
            if (openOrders > 0) {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Open Orders Exist");
                confirm.setHeaderText(null);
                confirm.setContentText(openOrders + " open order(s) exist for this supplier. Deactivate anyway?");
                Optional<ButtonType> choice = confirm.showAndWait();
                if (!choice.isPresent() || choice.get() != ButtonType.OK) {
                    return;
                }
            }
        }

        suppliers.set(targetIndex, updated);
        FileHelper.writeList("suppliers.bin", suppliers);
        applyFilter();
        lblMessage.setText("Supplier " + id + " updated successfully.");
    }

    @FXML
    public void handleViewStats(ActionEvent event) {
        Supplier selected = tblSuppliers.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblStats.setText("Select a supplier first to view order stats.");
            return;
        }
        ArrayList<PurchaseOrder> orders = FileHelper.readList("purchaseOrders.bin");
        int totalOrders = 0;
        double totalValue = 0.0;
        for (int i = 0; i < orders.size(); i++) {
            PurchaseOrder po = orders.get(i);
            if (po.getSupplierId().equals(selected.getSupplierId())) {
                totalOrders++;
                totalValue += po.getGrandTotal();
            }
        }
        lblStats.setText("Supplier " + selected.getName() + " | Total POs: " + totalOrders
                + " | Total Order Value: BDT " + String.format("%.2f", totalValue)
                + " | Lead Time: " + selected.getStandardLeadTimeDays() + " days");
    }

    private int countOpenOrdersForSupplier(String supplierId) {
        ArrayList<PurchaseOrder> orders = FileHelper.readList("purchaseOrders.bin");
        int count = 0;
        for (int i = 0; i < orders.size(); i++) {
            PurchaseOrder po = orders.get(i);
            if (po.getSupplierId().equals(supplierId)) {
                String st = po.getStatus();
                if ("Open".equals(st) || "Awaiting Approval".equals(st) || "Partially Received".equals(st)) {
                    count++;
                }
            }
        }
        return count;
    }

    private String validateForm() {
        String name = txtName.getText().trim();
        String contact = txtContactPerson.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String address = txtAddress.getText().trim();
        String leadStr = txtLeadTime.getText().trim();

        if (name.length() < 3 || name.length() > 60) {
            return "Supplier name must be 3 to 60 characters.";
        }
        if (contact.isEmpty() || address.isEmpty()) {
            return "Contact person and address are required.";
        }
        if (!isValidBdPhone(phone)) {
            return "Phone must be an 11-digit BD mobile number (01[3-9]XXXXXXXX).";
        }
        if (!email.contains("@") || !email.contains(".") || email.startsWith("@") || email.endsWith(".")) {
            return "Enter a valid email address (name@domain.tld).";
        }
        if (cmbPaymentTerms.getValue() == null) {
            return "Select payment terms.";
        }
        try {
            int lead = Integer.parseInt(leadStr);
            if (lead < 0) {
                return "Lead time cannot be negative.";
            }
        } catch (NumberFormatException e) {
            return "Lead time must be a whole number.";
        }
        if (getSelectedCategories().isEmpty()) {
            return "Tick at least one supplied category.";
        }
        return "";
    }

    private boolean isValidBdPhone(String phone) {
        if (phone.length() != 11 || !phone.startsWith("01")) {
            return false;
        }
        char third = phone.charAt(2);
        if (third < '3' || third > '9') {
            return false;
        }
        for (int i = 0; i < phone.length(); i++) {
            if (!Character.isDigit(phone.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private String getSelectedCategories() {
        ArrayList<String> list = new ArrayList<String>();
        if (chkSweeteners.isSelected()) {
            list.add("Sweeteners");
        }
        if (chkFruits.isSelected()) {
            list.add("Fruits");
        }
        if (chkGrains.isSelected()) {
            list.add("Grains");
        }
        if (chkPackaging.isSelected()) {
            list.add("Packaging");
        }
        if (chkAdditives.isSelected()) {
            list.add("Additives");
        }
        return String.join(", ", list);
    }

    private Supplier buildSupplierFromForm() {
        String status = rbActive.isSelected() ? "Active" : "Inactive";
        int lead = Integer.parseInt(txtLeadTime.getText().trim());
        return new Supplier(
                txtSupplierId.getText().trim(),
                txtName.getText().trim(),
                txtContactPerson.getText().trim(),
                txtPhone.getText().trim(),
                txtEmail.getText().trim(),
                txtAddress.getText().trim(),
                cmbPaymentTerms.getValue(),
                getSelectedCategories(),
                status,
                lead
        );
    }

    @FXML
    public void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/supplychain/SupplyChainDashboard.fxml",
                "Supply Chain & Inventory Dashboard");
    }
}
