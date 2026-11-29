package com.example.dummytest1.ashfak.hr;

import com.example.dummytest1.ashfak.common.FileHelper;
import com.example.dummytest1.ashfak.common.SceneSwitcher;
import com.example.dummytest1.ashfak.common.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Controller for Workforce Reports.
 * Generates summary reports for Employees, Attendance, Shifts, and Leaves,
 * and saves report history records to reports.bin.
 */
public class WorkforceReportController {

    @FXML private ComboBox<String> cmbReportType;
    @FXML private ComboBox<String> cmbDept;
    @FXML private CheckBox chkIncludeInactive;
    @FXML private TextArea txtSummary;
    @FXML private TableView<WorkforceReportRecord> tblReports;
    @FXML private TableColumn<WorkforceReportRecord, String> colReportId;
    @FXML private TableColumn<WorkforceReportRecord, String> colType;
    @FXML private TableColumn<WorkforceReportRecord, String> colDept;
    @FXML private TableColumn<WorkforceReportRecord, LocalDate> colDate;
    @FXML private TableColumn<WorkforceReportRecord, String> colBy;
    @FXML private TableColumn<WorkforceReportRecord, String> colSummary;
    @FXML private Label lblCount;

    private ArrayList<WorkforceReportRecord> allReports;

    @FXML
    public void initialize() {
        colReportId.setCellValueFactory(new PropertyValueFactory<WorkforceReportRecord, String>("reportId"));
        colType.setCellValueFactory(new PropertyValueFactory<WorkforceReportRecord, String>("reportType"));
        colDept.setCellValueFactory(new PropertyValueFactory<WorkforceReportRecord, String>("department"));
        colDate.setCellValueFactory(new PropertyValueFactory<WorkforceReportRecord, LocalDate>("generatedDate"));
        colBy.setCellValueFactory(new PropertyValueFactory<WorkforceReportRecord, String>("generatedBy"));
        colSummary.setCellValueFactory(new PropertyValueFactory<WorkforceReportRecord, String>("summaryText"));

        cmbReportType.getItems().add("Employee Summary");
        cmbReportType.getItems().add("Attendance Summary");
        cmbReportType.getItems().add("Shift Summary");
        cmbReportType.getItems().add("Leave Summary");
        cmbReportType.setValue("Employee Summary");

        loadDepartments();
        loadHistory();
    }

    private void loadDepartments() {
        cmbDept.getItems().clear();
        cmbDept.getItems().add("All");
        ArrayList<Department> depts = FileHelper.readList("departments.bin");
        for (int i = 0; i < depts.size(); i++) {
            cmbDept.getItems().add(depts.get(i).getName());
        }
        cmbDept.setValue("All");
    }

    private void loadHistory() {
        allReports = FileHelper.readList("reports.bin");
        tblReports.getItems().clear();
        for (int i = 0; i < allReports.size(); i++) {
            tblReports.getItems().add(allReports.get(i));
        }
        tblReports.refresh();
        lblCount.setText("Total Reports: " + allReports.size());
    }

    @FXML
    public void handleGenerate(ActionEvent event) {
        String type = cmbReportType.getValue();
        String dept = cmbDept.getValue();
        boolean includeInactive = chkIncludeInactive.isSelected();
        if (type == null || dept == null) {
            return;
        }

        String summary = buildSummary(type, dept, includeInactive);
        txtSummary.setText(summary);

        String newId = "RPT-" + String.format("%03d", allReports.size() + 1);
        WorkforceReportRecord record = new WorkforceReportRecord(
                newId, type, dept,
                LocalDate.now().minusDays(30), LocalDate.now(),
                includeInactive, UserSession.getCurrentUserId(),
                LocalDate.now(), summary.replace("\n", " | ")
        );
        allReports.add(record);
        FileHelper.writeList("reports.bin", allReports);
        loadHistory();
        SceneSwitcher.showAlert(Alert.AlertType.INFORMATION, "Report Generated",
                type + " saved as " + newId + ".");
    }

    private String buildSummary(String type, String dept, boolean includeInactive) {
        if ("Employee Summary".equals(type)) {
            ArrayList<Employee> list = FileHelper.readList("employees.bin");
            int active = 0;
            int inactive = 0;
            for (int i = 0; i < list.size(); i++) {
                Employee e = list.get(i);
                if (!"All".equals(dept) && !dept.equalsIgnoreCase(e.getDepartment())) {
                    continue;
                }
                if ("Active".equalsIgnoreCase(e.getStatus())) {
                    active++;
                } else {
                    inactive++;
                }
            }
            int total = includeInactive ? (active + inactive) : active;
            return "Employee Summary (" + dept + ")\n"
                    + "Active: " + active + "\n"
                    + (includeInactive ? "Inactive: " + inactive + "\n" : "")
                    + "Total Counted: " + total;
        } else if ("Attendance Summary".equals(type)) {
            ArrayList<AttendanceRecord> list = FileHelper.readList("attendance.bin");
            int present = 0;
            int late = 0;
            int absent = 0;
            double totalOt = 0;
            for (int i = 0; i < list.size(); i++) {
                AttendanceRecord r = list.get(i);
                if (!"All".equals(dept) && !dept.equalsIgnoreCase(r.getDepartment())) {
                    continue;
                }
                if ("Present".equalsIgnoreCase(r.getStatus())) {
                    present++;
                } else if ("Late".equalsIgnoreCase(r.getStatus())) {
                    late++;
                } else if ("Absent".equalsIgnoreCase(r.getStatus())) {
                    absent++;
                }
                totalOt = totalOt + r.getOvertimeHours();
            }
            return "Attendance Summary (" + dept + ")\n"
                    + "Present: " + present + ", Late: " + late + ", Absent: " + absent + "\n"
                    + "Total Overtime Hours: " + totalOt;
        } else if ("Shift Summary".equals(type)) {
            ArrayList<ShiftAssignment> list = FileHelper.readList("shiftAssignments.bin");
            int morning = 0;
            int evening = 0;
            int night = 0;
            for (int i = 0; i < list.size(); i++) {
                ShiftAssignment sa = list.get(i);
                if (!"All".equals(dept) && !dept.equalsIgnoreCase(sa.getDepartment())) {
                    continue;
                }
                if ("Morning".equalsIgnoreCase(sa.getShiftName())) {
                    morning++;
                } else if ("Evening".equalsIgnoreCase(sa.getShiftName())) {
                    evening++;
                } else if ("Night".equalsIgnoreCase(sa.getShiftName())) {
                    night++;
                }
            }
            int total = morning + evening + night;
            return "Shift Summary (" + dept + ")\n"
                    + "Morning: " + morning + ", Evening: " + evening + ", Night: " + night + "\n"
                    + "Total Assignments: " + total;
        } else {
            ArrayList<LeaveRequest> list = FileHelper.readList("leaveRequests.bin");
            int pending = 0;
            int approved = 0;
            int rejected = 0;
            for (int i = 0; i < list.size(); i++) {
                LeaveRequest lr = list.get(i);
                if (!"All".equals(dept) && !dept.equalsIgnoreCase(lr.getDepartment())) {
                    continue;
                }
                if ("Pending".equalsIgnoreCase(lr.getStatus())) {
                    pending++;
                } else if ("Approved".equalsIgnoreCase(lr.getStatus())) {
                    approved++;
                } else if ("Rejected".equalsIgnoreCase(lr.getStatus())) {
                    rejected++;
                }
            }
            return "Leave Summary (" + dept + ")\n"
                    + "Pending: " + pending + ", Approved: " + approved + ", Rejected: " + rejected + "\n"
                    + "Total Requests: " + (pending + approved + rejected);
        }
    }

    @FXML
    public void handleRefresh(ActionEvent event) {
        loadDepartments();
        loadHistory();
    }

    @FXML
    public void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/hr/HrDashboard.fxml",
                "HR Officer Dashboard");
    }
}
