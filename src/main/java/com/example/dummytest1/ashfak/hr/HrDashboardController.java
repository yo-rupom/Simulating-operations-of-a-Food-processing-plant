package com.example.dummytest1.ashfak.hr;

import com.example.dummytest1.ashfak.common.FileHelper;
import com.example.dummytest1.ashfak.common.SceneSwitcher;
import com.example.dummytest1.ashfak.common.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

/**
 * Dashboard controller for User 6 (HR Officer).
 * Shows summary counts and navigation buttons for each HR goal.
 */
public class HrDashboardController {

    @FXML
    private Label lblUserInfo;

    @FXML
    private Label lblTotalEmployees;

    @FXML
    private Label lblPendingLeaves;

    @FXML
    private Label lblTodayShifts;

    @FXML
    public void initialize() {
        lblUserInfo.setText("Logged in as: " + UserSession.getCurrentUserName()
                + " (ID: " + UserSession.getCurrentUserId() + ")");

        // Count total active employees
        ArrayList<Employee> employees = FileHelper.readList("employees.bin");
        int activeCount = 0;
        for (int i = 0; i < employees.size(); i++) {
            if ("Active".equalsIgnoreCase(employees.get(i).getStatus())) {
                activeCount++;
            }
        }
        lblTotalEmployees.setText("Total Employees: " + activeCount);

        // Count pending leave requests
        ArrayList<LeaveRequest> leaves = FileHelper.readList("leaveRequests.bin");
        int pendingCount = 0;
        for (int i = 0; i < leaves.size(); i++) {
            if ("Pending".equalsIgnoreCase(leaves.get(i).getStatus())) {
                pendingCount++;
            }
        }
        lblPendingLeaves.setText("Pending Leave Requests: " + pendingCount);

        // Count shift assignments scheduled for today
        ArrayList<ShiftAssignment> assignments = FileHelper.readList("shiftAssignments.bin");
        LocalDate today = LocalDate.now();
        int todayCount = 0;
        for (int i = 0; i < assignments.size(); i++) {
            if (today.equals(assignments.get(i).getDate())) {
                todayCount++;
            }
        }
        lblTodayShifts.setText("Shifts Scheduled Today: " + todayCount);
    }

    @FXML
    public void handleViewEmployees(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/hr/EmployeeDirectoryView.fxml",
                "Employee Directory");
    }

    @FXML
    public void handleLeaveRequests(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/hr/LeaveRequestsView.fxml",
                "Manage Leave Requests");
    }

    @FXML
    public void handleAttendance(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/hr/AttendanceView.fxml",
                "Attendance Records");
    }

    @FXML
    public void handleShiftAssignment(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/hr/ShiftAssignmentView.fxml",
                "Shift Assignment");
    }

    @FXML
    public void handlePerformance(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/hr/PerformanceView.fxml",
                "Performance Evaluation");
    }

    @FXML
    public void handleDepartments(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/hr/DepartmentView.fxml",
                "Department Overview");
    }

    @FXML
    public void handleDepartmentTransfers(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/hr/DepartmentTransferView.fxml",
                "Department Assignment & Transfers");
    }

    @FXML
    public void handleWorkforceReports(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/hr/WorkforceReportView.fxml",
                "Workforce Reports");
    }

    @FXML
    public void handleSignOut(ActionEvent event) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Sign Out");
        confirm.setHeaderText(null);
        confirm.setContentText("Do you want to sign out?");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            UserSession.logout();
            SceneSwitcher.switchScene(event,
                    "/com/example/dummytest1/ashfak/common/LoginView.fxml",
                    "Pran Foods Operations - Login");
        }
    }
}
