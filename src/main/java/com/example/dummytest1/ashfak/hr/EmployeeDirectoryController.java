package com.example.dummytest1.ashfak.hr;

import com.example.dummytest1.ashfak.common.FileHelper;
import com.example.dummytest1.ashfak.common.SceneSwitcher;
import com.example.dummytest1.ashfak.common.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.ArrayList;
import java.util.Optional;

/**
 * Controller for Goal 1: View and manage the Employee Directory.
 * Loads employees.bin, shows them in a TableView, and allows
 * filtering by department and status.
 */
public class EmployeeDirectoryController {

    @FXML private ComboBox<String> cmbDept;
    @FXML private ComboBox<String> cmbStatus;
    @FXML private TableView<Employee> tblEmployees;
    @FXML private TableColumn<Employee, String> colId;
    @FXML private TableColumn<Employee, String> colName;
    @FXML private TableColumn<Employee, String> colDept;
    @FXML private TableColumn<Employee, String> colDesig;
    @FXML private TableColumn<Employee, String> colType;
    @FXML private TableColumn<Employee, String> colShift;
    @FXML private TableColumn<Employee, String> colStatus;
    @FXML private TableColumn<Employee, Integer> colAnnual;
    @FXML private TableColumn<Employee, Integer> colSick;
    @FXML private Label lblCount;

    private ArrayList<Employee> allEmployees;
    private boolean updatingFilters = false;

    @FXML
    public void initialize() {
        // Wire up each column to the matching getter in Employee
        colId.setCellValueFactory(new PropertyValueFactory<Employee, String>("employeeId"));
        colName.setCellValueFactory(new PropertyValueFactory<Employee, String>("name"));
        colDept.setCellValueFactory(new PropertyValueFactory<Employee, String>("department"));
        colDesig.setCellValueFactory(new PropertyValueFactory<Employee, String>("designation"));
        colType.setCellValueFactory(new PropertyValueFactory<Employee, String>("employmentType"));
        colShift.setCellValueFactory(new PropertyValueFactory<Employee, String>("shift"));
        colStatus.setCellValueFactory(new PropertyValueFactory<Employee, String>("status"));
        colAnnual.setCellValueFactory(new PropertyValueFactory<Employee, Integer>("annualLeaveBalance"));
        colSick.setCellValueFactory(new PropertyValueFactory<Employee, Integer>("sickLeaveBalance"));

        updatingFilters = true;
        allEmployees = FileHelper.readList("employees.bin");
        populateDeptComboBox();

        // Populate status ComboBox
        cmbStatus.getItems().add("All");
        cmbStatus.getItems().add("Active");
        cmbStatus.getItems().add("Inactive");
        cmbStatus.setValue("All");
        updatingFilters = false;

        loadTable(allEmployees);
    }

    private void populateDeptComboBox() {
        cmbDept.getItems().clear();
        cmbDept.getItems().add("All");
        ArrayList<String> deptsSeen = new ArrayList<String>();
        for (int i = 0; i < allEmployees.size(); i++) {
            String d = allEmployees.get(i).getDepartment();
            if (d != null && !d.isEmpty() && !deptsSeen.contains(d)) {
                deptsSeen.add(d);
                cmbDept.getItems().add(d);
            }
        }
        cmbDept.setValue("All");
    }

    private void loadTable(ArrayList<Employee> list) {
        tblEmployees.getItems().clear();
        for (int i = 0; i < list.size(); i++) {
            tblEmployees.getItems().add(list.get(i));
        }
        tblEmployees.refresh();
        lblCount.setText("Total: " + list.size());
    }

    @FXML
    public void handleRefresh(ActionEvent event) {
        updatingFilters = true;
        allEmployees = FileHelper.readList("employees.bin");
        populateDeptComboBox();
        cmbStatus.setValue("All");
        updatingFilters = false;
        loadTable(allEmployees);
    }

    @FXML
    public void handleClearTable(ActionEvent event) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Clear Table");
        confirm.setHeaderText(null);
        confirm.setContentText("This will permanently delete all employee records. Are you sure?");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            allEmployees.clear();
            FileHelper.writeList("employees.bin", allEmployees);
            updatingFilters = true;
            populateDeptComboBox();
            cmbStatus.setValue("All");
            updatingFilters = false;
            loadTable(allEmployees);
            SceneSwitcher.showAlert(Alert.AlertType.INFORMATION, "Cleared",
                    "All employee records have been permanently deleted.");
        }
    }

    @FXML
    public void handleFilter(ActionEvent event) {
        if (updatingFilters) {
            return;
        }
        String deptFilter = cmbDept.getValue();
        String statusFilter = cmbStatus.getValue();
        ArrayList<Employee> filtered = new ArrayList<Employee>();
        for (int i = 0; i < allEmployees.size(); i++) {
            Employee emp = allEmployees.get(i);
            boolean deptOk = (deptFilter == null || "All".equals(deptFilter)
                    || deptFilter.equals(emp.getDepartment()));
            boolean statusOk = (statusFilter == null || "All".equals(statusFilter)
                    || statusFilter.equalsIgnoreCase(emp.getStatus()));
            if (deptOk && statusOk) {
                filtered.add(emp);
            }
        }
        loadTable(filtered);
    }

    @FXML
    public void handleAddEmployee(ActionEvent event) {
        // Build a simple text-input dialog using standard Alert + TextFields is not straightforward,
        // so we show a guided Alert explaining what fields are needed and collect via TextInputDialog.
        // --- Collect fields one by one ---
        javafx.scene.control.TextInputDialog dlg = new javafx.scene.control.TextInputDialog();
        dlg.setTitle("Add New Employee");
        dlg.setHeaderText("Enter Employee ID (6 digits):");
        dlg.setContentText("Employee ID:");
        Optional<String> idResult = dlg.showAndWait();
        if (!idResult.isPresent() || idResult.get().trim().isEmpty()) {
            return;
        }
        String newId = idResult.get().trim();

        // Check duplicate
        for (int i = 0; i < allEmployees.size(); i++) {
            if (allEmployees.get(i).getEmployeeId().equals(newId)) {
                SceneSwitcher.showAlert(Alert.AlertType.ERROR, "Duplicate", "Employee ID already exists.");
                return;
            }
        }

        dlg.getEditor().clear();
        dlg.setHeaderText("Enter Full Name:");
        dlg.setContentText("Full Name:");
        Optional<String> nameResult = dlg.showAndWait();
        if (!nameResult.isPresent() || nameResult.get().trim().isEmpty()) {
            return;
        }
        String newName = nameResult.get().trim();

        dlg.getEditor().clear();
        dlg.setHeaderText("Enter Department:");
        dlg.setContentText("Department:");
        Optional<String> deptResult = dlg.showAndWait();
        if (!deptResult.isPresent() || deptResult.get().trim().isEmpty()) {
            return;
        }
        String newDept = deptResult.get().trim();

        dlg.getEditor().clear();
        dlg.setHeaderText("Enter Designation:");
        dlg.setContentText("Designation:");
        Optional<String> desigResult = dlg.showAndWait();
        if (!desigResult.isPresent() || desigResult.get().trim().isEmpty()) {
            return;
        }
        String newDesig = desigResult.get().trim();

        dlg.getEditor().clear();
        dlg.setHeaderText("Enter Employment Type (Permanent / Contract):");
        dlg.setContentText("Employment Type:");
        Optional<String> typeResult = dlg.showAndWait();
        String newType = (typeResult.isPresent() && !typeResult.get().trim().isEmpty())
                ? typeResult.get().trim() : "Permanent";

        dlg.getEditor().clear();
        dlg.setHeaderText("Enter Shift (Morning / Evening / Night):");
        dlg.setContentText("Shift:");
        Optional<String> shiftResult = dlg.showAndWait();
        String newShift = (shiftResult.isPresent() && !shiftResult.get().trim().isEmpty())
                ? shiftResult.get().trim() : "Morning";

        // Create employee with safe defaults for optional fields
        Employee emp = new Employee(
                newId, newName, "", "", "", "", "Male",
                newDept, newDesig, newType, newShift,
                java.time.LocalDate.now(), null, "Active",
                14, 10, 7
        );
        allEmployees.add(emp);
        FileHelper.writeList("employees.bin", allEmployees);
        loadTable(allEmployees);
        SceneSwitcher.showAlert(Alert.AlertType.INFORMATION, "Added",
                "Employee " + newName + " added successfully.");
    }

    @FXML
    public void handleEditEmployee(ActionEvent event) {
        Employee selected = tblEmployees.getSelectionModel().getSelectedItem();
        if (selected == null) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "No Selection", "Please select an employee first.");
            return;
        }
        javafx.scene.control.TextInputDialog dlg = new javafx.scene.control.TextInputDialog(selected.getShift());
        dlg.setTitle("Edit Employee Shift");
        dlg.setHeaderText("Change shift for: " + selected.getName());
        dlg.setContentText("New Shift (Morning / Evening / Night):");
        Optional<String> result = dlg.showAndWait();
        if (result.isPresent() && !result.get().trim().isEmpty()) {
            selected.setShift(result.get().trim());
            FileHelper.writeList("employees.bin", allEmployees);
            tblEmployees.refresh();
            SceneSwitcher.showAlert(Alert.AlertType.INFORMATION, "Updated",
                    "Shift updated to: " + result.get().trim());
        }
    }

    @FXML
    public void handleDeactivate(ActionEvent event) {
        Employee selected = tblEmployees.getSelectionModel().getSelectedItem();
        if (selected == null) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "No Selection", "Please select an employee first.");
            return;
        }
        if ("Inactive".equalsIgnoreCase(selected.getStatus())) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "Already Inactive",
                    selected.getName() + " is already inactive.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Deactivate Employee");
        confirm.setHeaderText(null);
        confirm.setContentText("Deactivate " + selected.getName() + "?");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            selected.setStatus("Inactive");
            FileHelper.writeList("employees.bin", allEmployees);
            tblEmployees.refresh();
            SceneSwitcher.showAlert(Alert.AlertType.INFORMATION, "Done",
                    selected.getName() + " has been deactivated.");
        }
    }

    @FXML
    public void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/hr/HrDashboard.fxml",
                "HR Officer Dashboard");
    }
}
