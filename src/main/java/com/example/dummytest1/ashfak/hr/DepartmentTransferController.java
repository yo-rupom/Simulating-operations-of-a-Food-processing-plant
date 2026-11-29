package com.example.dummytest1.ashfak.hr;

import com.example.dummytest1.ashfak.common.FileHelper;
import com.example.dummytest1.ashfak.common.SceneSwitcher;
import com.example.dummytest1.ashfak.common.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Controller for Department Assignment & Transfers.
 * Updates employee department in employees.bin, logs transfer in employeeHistory.bin,
 * and allows setting the Department Head in departments.bin.
 */
public class DepartmentTransferController {

    @FXML private ComboBox<Employee> cmbEmployee;
    @FXML private ComboBox<String> cmbTargetDept;
    @FXML private TextField txtReason;
    @FXML private TableView<DepartmentTransfer> tblTransfers;
    @FXML private TableColumn<DepartmentTransfer, String> colTransferId;
    @FXML private TableColumn<DepartmentTransfer, String> colEmpId;
    @FXML private TableColumn<DepartmentTransfer, String> colEmpName;
    @FXML private TableColumn<DepartmentTransfer, String> colFromDept;
    @FXML private TableColumn<DepartmentTransfer, String> colToDept;
    @FXML private TableColumn<DepartmentTransfer, LocalDate> colDate;
    @FXML private TableColumn<DepartmentTransfer, String> colReason;
    @FXML private TableColumn<DepartmentTransfer, String> colApprovedBy;
    @FXML private Label lblCount;

    private ArrayList<Employee> employees;
    private ArrayList<Department> departments;
    private ArrayList<DepartmentTransfer> transfers;

    @FXML
    public void initialize() {
        colTransferId.setCellValueFactory(new PropertyValueFactory<DepartmentTransfer, String>("transferId"));
        colEmpId.setCellValueFactory(new PropertyValueFactory<DepartmentTransfer, String>("employeeId"));
        colEmpName.setCellValueFactory(new PropertyValueFactory<DepartmentTransfer, String>("employeeName"));
        colFromDept.setCellValueFactory(new PropertyValueFactory<DepartmentTransfer, String>("fromDepartment"));
        colToDept.setCellValueFactory(new PropertyValueFactory<DepartmentTransfer, String>("toDepartment"));
        colDate.setCellValueFactory(new PropertyValueFactory<DepartmentTransfer, LocalDate>("effectiveDate"));
        colReason.setCellValueFactory(new PropertyValueFactory<DepartmentTransfer, String>("reason"));
        colApprovedBy.setCellValueFactory(new PropertyValueFactory<DepartmentTransfer, String>("approvedBy"));

        loadData();
    }

    private void loadData() {
        employees = FileHelper.readList("employees.bin");
        departments = FileHelper.readList("departments.bin");
        transfers = FileHelper.readList("employeeHistory.bin");

        cmbEmployee.getItems().clear();
        for (int i = 0; i < employees.size(); i++) {
            if ("Active".equalsIgnoreCase(employees.get(i).getStatus())) {
                cmbEmployee.getItems().add(employees.get(i));
            }
        }
        if (!cmbEmployee.getItems().isEmpty()) {
            cmbEmployee.setValue(cmbEmployee.getItems().get(0));
        }

        cmbTargetDept.getItems().clear();
        for (int i = 0; i < departments.size(); i++) {
            cmbTargetDept.getItems().add(departments.get(i).getName());
        }
        if (!cmbTargetDept.getItems().isEmpty()) {
            cmbTargetDept.setValue(cmbTargetDept.getItems().get(0));
        }

        tblTransfers.getItems().clear();
        for (int i = 0; i < transfers.size(); i++) {
            tblTransfers.getItems().add(transfers.get(i));
        }
        tblTransfers.refresh();
        lblCount.setText("Total Transfers: " + transfers.size());
    }

    @FXML
    public void handleTransfer(ActionEvent event) {
        Employee selectedEmp = cmbEmployee.getValue();
        String targetDept = cmbTargetDept.getValue();
        String reason = txtReason.getText().trim();

        if (selectedEmp == null || targetDept == null) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "Missing Selection",
                    "Please select an employee and a target department.");
            return;
        }
        if (targetDept.equalsIgnoreCase(selectedEmp.getDepartment())) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "Same Department",
                    selectedEmp.getName() + " is already in " + targetDept + ".");
            return;
        }
        if (reason.isEmpty()) {
            reason = "Operational requirement";
        }

        String oldDept = selectedEmp.getDepartment();
        selectedEmp.setDepartment(targetDept);
        FileHelper.writeList("employees.bin", employees);

        // Flag future shift assignments in old department for review
        ArrayList<ShiftAssignment> shifts = FileHelper.readList("shiftAssignments.bin");
        LocalDate today = LocalDate.now();
        boolean shiftsUpdated = false;
        for (int i = 0; i < shifts.size(); i++) {
            ShiftAssignment sa = shifts.get(i);
            if (sa.getEmployeeId().equals(selectedEmp.getEmployeeId())
                    && !sa.getDate().isBefore(today)) {
                sa.setNeedsReview(true);
                shiftsUpdated = true;
            }
        }
        if (shiftsUpdated) {
            FileHelper.writeList("shiftAssignments.bin", shifts);
        }

        String newId = "TR-" + String.format("%03d", transfers.size() + 1);
        DepartmentTransfer dt = new DepartmentTransfer(
                newId, selectedEmp.getEmployeeId(), selectedEmp.getName(),
                oldDept, targetDept, today, reason, UserSession.getCurrentUserId()
        );
        transfers.add(dt);
        FileHelper.writeList("employeeHistory.bin", transfers);

        txtReason.clear();
        loadData();
        SceneSwitcher.showAlert(Alert.AlertType.INFORMATION, "Transferred",
                selectedEmp.getName() + " transferred from " + oldDept + " to " + targetDept + ".");
    }

    @FXML
    public void handleSetHead(ActionEvent event) {
        Employee selectedEmp = cmbEmployee.getValue();
        String targetDept = cmbTargetDept.getValue();
        if (selectedEmp == null || targetDept == null) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "Missing Selection",
                    "Please select an employee and a department.");
            return;
        }

        Department dept = null;
        for (int i = 0; i < departments.size(); i++) {
            if (departments.get(i).getName().equalsIgnoreCase(targetDept)) {
                dept = departments.get(i);
                break;
            }
        }
        if (dept == null) {
            SceneSwitcher.showAlert(Alert.AlertType.ERROR, "Not Found", "Department not found.");
            return;
        }

        dept.setDepartmentHeadId(selectedEmp.getEmployeeId());
        FileHelper.writeList("departments.bin", departments);
        SceneSwitcher.showAlert(Alert.AlertType.INFORMATION, "Department Head Updated",
                selectedEmp.getName() + " (" + selectedEmp.getEmployeeId() + ") is now Head of " + targetDept + ".");
    }

    @FXML
    public void handleRefresh(ActionEvent event) {
        loadData();
    }

    @FXML
    public void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/hr/HrDashboard.fxml",
                "HR Officer Dashboard");
    }
}
