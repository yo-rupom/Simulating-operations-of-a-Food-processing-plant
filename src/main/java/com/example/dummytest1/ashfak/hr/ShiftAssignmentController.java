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
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

/**
 * Controller for Goal 4: Manage Shift Assignments.
 * Loads shiftAssignments.bin, shows all entries, and allows
 * assigning a new shift or changing an existing one.
 */
public class ShiftAssignmentController {

    @FXML private ComboBox<String> cmbDept;
    @FXML private ComboBox<String> cmbShift;
    @FXML private TableView<ShiftAssignment> tblAssignments;
    @FXML private TableColumn<ShiftAssignment, String> colAssignId;
    @FXML private TableColumn<ShiftAssignment, String> colEmpId;
    @FXML private TableColumn<ShiftAssignment, String> colName;
    @FXML private TableColumn<ShiftAssignment, String> colDept;
    @FXML private TableColumn<ShiftAssignment, String> colDate;
    @FXML private TableColumn<ShiftAssignment, String> colShift;
    @FXML private TableColumn<ShiftAssignment, String> colStart;
    @FXML private TableColumn<ShiftAssignment, String> colEnd;
    @FXML private TableColumn<ShiftAssignment, String> colStatus;
    @FXML private Label lblCount;

    private ArrayList<ShiftAssignment> allAssignments;
    private boolean updatingFilters = false;

    @FXML
    public void initialize() {
        colAssignId.setCellValueFactory(new PropertyValueFactory<ShiftAssignment, String>("assignmentId"));
        colEmpId.setCellValueFactory(new PropertyValueFactory<ShiftAssignment, String>("employeeId"));
        colName.setCellValueFactory(new PropertyValueFactory<ShiftAssignment, String>("employeeName"));
        colDept.setCellValueFactory(new PropertyValueFactory<ShiftAssignment, String>("department"));
        colDate.setCellValueFactory(new PropertyValueFactory<ShiftAssignment, String>("date"));
        colShift.setCellValueFactory(new PropertyValueFactory<ShiftAssignment, String>("shiftName"));
        colStart.setCellValueFactory(new PropertyValueFactory<ShiftAssignment, String>("startTime"));
        colEnd.setCellValueFactory(new PropertyValueFactory<ShiftAssignment, String>("endTime"));
        colStatus.setCellValueFactory(new PropertyValueFactory<ShiftAssignment, String>("status"));

        updatingFilters = true;
        allAssignments = FileHelper.readList("shiftAssignments.bin");
        populateDeptComboBox();

        cmbShift.getItems().add("All");
        cmbShift.getItems().add("Morning");
        cmbShift.getItems().add("Evening");
        cmbShift.getItems().add("Night");
        cmbShift.setValue("All");
        updatingFilters = false;

        loadTable(allAssignments);
    }

    private void populateDeptComboBox() {
        cmbDept.getItems().clear();
        cmbDept.getItems().add("All");
        ArrayList<String> deptsSeen = new ArrayList<String>();
        for (int i = 0; i < allAssignments.size(); i++) {
            String d = allAssignments.get(i).getDepartment();
            if (d != null && !d.isEmpty() && !deptsSeen.contains(d)) {
                deptsSeen.add(d);
                cmbDept.getItems().add(d);
            }
        }
        cmbDept.setValue("All");
    }

    private void loadTable(ArrayList<ShiftAssignment> list) {
        tblAssignments.getItems().clear();
        for (int i = 0; i < list.size(); i++) {
            tblAssignments.getItems().add(list.get(i));
        }
        tblAssignments.refresh();
        lblCount.setText("Total: " + list.size() + " assignments");
    }

    @FXML
    public void handleRefresh(ActionEvent event) {
        updatingFilters = true;
        allAssignments = FileHelper.readList("shiftAssignments.bin");
        populateDeptComboBox();
        cmbShift.setValue("All");
        updatingFilters = false;
        loadTable(allAssignments);
    }

    @FXML
    public void handleFilter(ActionEvent event) {
        if (updatingFilters) {
            return;
        }
        String deptFilter = cmbDept.getValue();
        String shiftFilter = cmbShift.getValue();
        ArrayList<ShiftAssignment> filtered = new ArrayList<ShiftAssignment>();
        for (int i = 0; i < allAssignments.size(); i++) {
            ShiftAssignment sa = allAssignments.get(i);
            boolean deptOk = (deptFilter == null || "All".equals(deptFilter)
                    || deptFilter.equals(sa.getDepartment()));
            boolean shiftOk = (shiftFilter == null || "All".equals(shiftFilter)
                    || shiftFilter.equalsIgnoreCase(sa.getShiftName()));
            if (deptOk && shiftOk) {
                filtered.add(sa);
            }
        }
        loadTable(filtered);
    }

    @FXML
    public void handleAssignShift(ActionEvent event) {
        TextInputDialog dlg = new TextInputDialog();
        dlg.setTitle("Assign New Shift");

        dlg.setHeaderText("Enter Employee ID:");
        dlg.setContentText("Employee ID:");
        Optional<String> idResult = dlg.showAndWait();
        if (!idResult.isPresent() || idResult.get().trim().isEmpty()) {
            return;
        }
        String empId = idResult.get().trim();

        // Look up employee
        ArrayList<Employee> employees = FileHelper.readList("employees.bin");
        String empName = "";
        String empDept = "";
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getEmployeeId().equals(empId)) {
                empName = employees.get(i).getName();
                empDept = employees.get(i).getDepartment();
                break;
            }
        }
        if (empName.isEmpty()) {
            SceneSwitcher.showAlert(Alert.AlertType.ERROR, "Not Found", "No employee with ID: " + empId);
            return;
        }

        dlg.getEditor().setText("Morning");
        dlg.setHeaderText("Shift (Morning / Evening / Night):");
        dlg.setContentText("Shift:");
        Optional<String> shiftResult = dlg.showAndWait();
        String shiftName = (shiftResult.isPresent() && !shiftResult.get().trim().isEmpty())
                ? shiftResult.get().trim() : "Morning";

        String startTime = "06:00";
        String endTime   = "14:00";
        if ("Evening".equalsIgnoreCase(shiftName)) {
            startTime = "14:00";
            endTime   = "22:00";
        } else if ("Night".equalsIgnoreCase(shiftName)) {
            startTime = "22:00";
            endTime   = "06:00";
        }

        String newId = "SA-" + String.format("%03d", allAssignments.size() + 1);
        ShiftAssignment sa = new ShiftAssignment(
                newId, empId, empName, empDept,
                LocalDate.now(), shiftName, startTime, endTime,
                8, "Scheduled", false, UserSession.getCurrentUserId()
        );
        allAssignments.add(sa);
        FileHelper.writeList("shiftAssignments.bin", allAssignments);
        loadTable(allAssignments);
        SceneSwitcher.showAlert(Alert.AlertType.INFORMATION, "Assigned",
                empName + " assigned to " + shiftName + " shift.");
    }

    @FXML
    public void handleChangeShift(ActionEvent event) {
        ShiftAssignment selected = tblAssignments.getSelectionModel().getSelectedItem();
        if (selected == null) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a shift assignment first.");
            return;
        }

        TextInputDialog dlg = new TextInputDialog(selected.getShiftName());
        dlg.setTitle("Change Shift");
        dlg.setHeaderText("New Shift for " + selected.getEmployeeName()
                + " (Morning / Evening / Night):");
        Optional<String> result = dlg.showAndWait();
        if (!result.isPresent() || result.get().trim().isEmpty()) {
            return;
        }
        String newShift = result.get().trim();
        String newStart = "06:00";
        String newEnd   = "14:00";
        if ("Evening".equalsIgnoreCase(newShift)) {
            newStart = "14:00";
            newEnd   = "22:00";
        } else if ("Night".equalsIgnoreCase(newShift)) {
            newStart = "22:00";
            newEnd   = "06:00";
        }
        selected.setShiftName(newShift);
        selected.setStartTime(newStart);
        selected.setEndTime(newEnd);
        selected.setAssignedBy(UserSession.getCurrentUserId());
        FileHelper.writeList("shiftAssignments.bin", allAssignments);
        tblAssignments.refresh();
        SceneSwitcher.showAlert(Alert.AlertType.INFORMATION, "Updated",
                selected.getEmployeeName() + " moved to " + newShift + " shift.");
    }

    @FXML
    public void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/hr/HrDashboard.fxml",
                "HR Officer Dashboard");
    }
}
