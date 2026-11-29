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
 * Controller for Goal 3: View Attendance Records.
 * Loads attendance.bin, shows records in a table with filter
 * by employee ID, department, and attendance status.
 * Allows adding new attendance records manually.
 */
public class AttendanceController {

    @FXML private javafx.scene.control.TextField txtEmpId;
    @FXML private ComboBox<String> cmbDept;
    @FXML private ComboBox<String> cmbStatus;
    @FXML private TableView<AttendanceRecord> tblAttendance;
    @FXML private TableColumn<AttendanceRecord, String> colRecId;
    @FXML private TableColumn<AttendanceRecord, String> colEmpId;
    @FXML private TableColumn<AttendanceRecord, String> colName;
    @FXML private TableColumn<AttendanceRecord, String> colDept;
    @FXML private TableColumn<AttendanceRecord, String> colDate;
    @FXML private TableColumn<AttendanceRecord, String> colShift;
    @FXML private TableColumn<AttendanceRecord, String> colStatus;
    @FXML private TableColumn<AttendanceRecord, String> colIn;
    @FXML private TableColumn<AttendanceRecord, String> colOut;
    @FXML private TableColumn<AttendanceRecord, Double> colHours;
    @FXML private TableColumn<AttendanceRecord, Double> colOT;
    @FXML private TableColumn<AttendanceRecord, String> colRemarks;
    @FXML private Label lblCount;

    private ArrayList<AttendanceRecord> allRecords;

    @FXML
    public void initialize() {
        colRecId.setCellValueFactory(new PropertyValueFactory<AttendanceRecord, String>("recordId"));
        colEmpId.setCellValueFactory(new PropertyValueFactory<AttendanceRecord, String>("employeeId"));
        colName.setCellValueFactory(new PropertyValueFactory<AttendanceRecord, String>("employeeName"));
        colDept.setCellValueFactory(new PropertyValueFactory<AttendanceRecord, String>("department"));
        colDate.setCellValueFactory(new PropertyValueFactory<AttendanceRecord, String>("date"));
        colShift.setCellValueFactory(new PropertyValueFactory<AttendanceRecord, String>("shiftName"));
        colStatus.setCellValueFactory(new PropertyValueFactory<AttendanceRecord, String>("status"));
        colIn.setCellValueFactory(new PropertyValueFactory<AttendanceRecord, String>("checkInTime"));
        colOut.setCellValueFactory(new PropertyValueFactory<AttendanceRecord, String>("checkOutTime"));
        colHours.setCellValueFactory(new PropertyValueFactory<AttendanceRecord, Double>("workedHours"));
        colOT.setCellValueFactory(new PropertyValueFactory<AttendanceRecord, Double>("overtimeHours"));
        colRemarks.setCellValueFactory(new PropertyValueFactory<AttendanceRecord, String>("remarks"));

        allRecords = FileHelper.readList("attendance.bin");

        cmbDept.getItems().add("All");
        ArrayList<String> deptsSeen = new ArrayList<String>();
        for (int i = 0; i < allRecords.size(); i++) {
            String d = allRecords.get(i).getDepartment();
            if (!deptsSeen.contains(d)) {
                deptsSeen.add(d);
                cmbDept.getItems().add(d);
            }
        }
        cmbDept.setValue("All");

        cmbStatus.getItems().add("All");
        cmbStatus.getItems().add("Present");
        cmbStatus.getItems().add("Absent");
        cmbStatus.getItems().add("Late");
        cmbStatus.getItems().add("Leave");
        cmbStatus.setValue("All");

        loadTable(allRecords);
    }

    private void loadTable(ArrayList<AttendanceRecord> list) {
        tblAttendance.getItems().clear();
        for (int i = 0; i < list.size(); i++) {
            tblAttendance.getItems().add(list.get(i));
        }
        lblCount.setText("Total Records: " + list.size());
    }

    @FXML
    public void handleFilter(ActionEvent event) {
        String empIdFilter = txtEmpId.getText().trim();
        String deptFilter = cmbDept.getValue();
        String statusFilter = cmbStatus.getValue();

        ArrayList<AttendanceRecord> filtered = new ArrayList<AttendanceRecord>();
        for (int i = 0; i < allRecords.size(); i++) {
            AttendanceRecord rec = allRecords.get(i);
            boolean empOk = empIdFilter.isEmpty() || rec.getEmployeeId().equals(empIdFilter);
            boolean deptOk = (deptFilter == null || "All".equals(deptFilter)
                    || deptFilter.equals(rec.getDepartment()));
            boolean statusOk = (statusFilter == null || "All".equals(statusFilter)
                    || statusFilter.equalsIgnoreCase(rec.getStatus()));
            if (empOk && deptOk && statusOk) {
                filtered.add(rec);
            }
        }
        loadTable(filtered);
    }

    @FXML
    public void handleAddRecord(ActionEvent event) {
        TextInputDialog dlg = new TextInputDialog();
        dlg.setTitle("Add Attendance Record");
        dlg.setHeaderText("Enter Employee ID:");
        dlg.setContentText("Employee ID:");
        Optional<String> idResult = dlg.showAndWait();
        if (!idResult.isPresent() || idResult.get().trim().isEmpty()) {
            return;
        }
        String empId = idResult.get().trim();

        // Look up employee name
        ArrayList<Employee> employees = FileHelper.readList("employees.bin");
        String empName = "";
        String empDept = "";
        String empShift = "";
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getEmployeeId().equals(empId)) {
                empName = employees.get(i).getName();
                empDept = employees.get(i).getDepartment();
                empShift = employees.get(i).getShift();
                break;
            }
        }
        if (empName.isEmpty()) {
            SceneSwitcher.showAlert(Alert.AlertType.ERROR, "Not Found", "No employee with ID: " + empId);
            return;
        }

        dlg.getEditor().setText("Present");
        dlg.setHeaderText("Status (Present / Absent / Late / Leave):");
        dlg.setContentText("Status:");
        Optional<String> statusResult = dlg.showAndWait();
        String status = (statusResult.isPresent() && !statusResult.get().trim().isEmpty())
                ? statusResult.get().trim() : "Present";

        dlg.getEditor().setText("06:00");
        dlg.setHeaderText("Check-In Time (e.g. 06:00):");
        dlg.setContentText("Check-In Time:");
        Optional<String> inResult = dlg.showAndWait();
        String checkIn = (inResult.isPresent() && !inResult.get().trim().isEmpty())
                ? inResult.get().trim() : "06:00";

        dlg.getEditor().setText("14:00");
        dlg.setHeaderText("Check-Out Time (e.g. 14:00):");
        dlg.setContentText("Check-Out Time:");
        Optional<String> outResult = dlg.showAndWait();
        String checkOut = (outResult.isPresent() && !outResult.get().trim().isEmpty())
                ? outResult.get().trim() : "14:00";

        // Generate a simple ID
        String newId = "ATT-" + String.format("%03d", allRecords.size() + 1);

        AttendanceRecord rec = new AttendanceRecord(
                newId, empId, empName, empDept,
                LocalDate.now(), empShift, status,
                checkIn, checkOut, 8.0, 0.0, false, "Manual entry", ""
        );
        allRecords.add(rec);
        FileHelper.writeList("attendance.bin", allRecords);
        loadTable(allRecords);
        SceneSwitcher.showAlert(Alert.AlertType.INFORMATION, "Added",
                "Attendance record added for " + empName + ".");
    }

    @FXML
    public void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/hr/HrDashboard.fxml",
                "HR Officer Dashboard");
    }
}
