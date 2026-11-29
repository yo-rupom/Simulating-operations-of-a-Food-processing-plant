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
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.ArrayList;
import java.util.Optional;

/**
 * Controller for Goal 2: Manage Leave Requests.
 * Loads leaveRequests.bin. The HR officer can Approve or Reject
 * each pending request. When approved, leave balance is deducted
 * from employees.bin.
 */
public class LeaveRequestsController {

    @FXML private ComboBox<String> cmbStatus;
    @FXML private ComboBox<String> cmbDept;
    @FXML private TableView<LeaveRequest> tblLeaves;
    @FXML private TableColumn<LeaveRequest, String> colReqId;
    @FXML private TableColumn<LeaveRequest, String> colEmpId;
    @FXML private TableColumn<LeaveRequest, String> colEmpName;
    @FXML private TableColumn<LeaveRequest, String> colDept;
    @FXML private TableColumn<LeaveRequest, String> colType;
    @FXML private TableColumn<LeaveRequest, String> colFrom;
    @FXML private TableColumn<LeaveRequest, String> colTo;
    @FXML private TableColumn<LeaveRequest, Integer> colDays;
    @FXML private TableColumn<LeaveRequest, String> colStatus;
    @FXML private TableColumn<LeaveRequest, String> colReason;
    @FXML private Label lblCount;

    private ArrayList<LeaveRequest> allLeaves;
    private boolean updatingFilters = false;

    @FXML
    public void initialize() {
        colReqId.setCellValueFactory(new PropertyValueFactory<LeaveRequest, String>("requestId"));
        colEmpId.setCellValueFactory(new PropertyValueFactory<LeaveRequest, String>("employeeId"));
        colEmpName.setCellValueFactory(new PropertyValueFactory<LeaveRequest, String>("employeeName"));
        colDept.setCellValueFactory(new PropertyValueFactory<LeaveRequest, String>("department"));
        colType.setCellValueFactory(new PropertyValueFactory<LeaveRequest, String>("leaveType"));
        colFrom.setCellValueFactory(new PropertyValueFactory<LeaveRequest, String>("fromDate"));
        colTo.setCellValueFactory(new PropertyValueFactory<LeaveRequest, String>("toDate"));
        colDays.setCellValueFactory(new PropertyValueFactory<LeaveRequest, Integer>("days"));
        colStatus.setCellValueFactory(new PropertyValueFactory<LeaveRequest, String>("status"));
        colReason.setCellValueFactory(new PropertyValueFactory<LeaveRequest, String>("reason"));

        updatingFilters = true;
        allLeaves = FileHelper.readList("leaveRequests.bin");

        cmbStatus.getItems().add("All");
        cmbStatus.getItems().add("Pending");
        cmbStatus.getItems().add("Approved");
        cmbStatus.getItems().add("Rejected");
        cmbStatus.setValue("Pending");

        populateDeptComboBox();
        updatingFilters = false;

        loadTable(filterList("Pending", "All"));
    }

    private void populateDeptComboBox() {
        cmbDept.getItems().clear();
        cmbDept.getItems().add("All");
        ArrayList<String> deptsSeen = new ArrayList<String>();
        for (int i = 0; i < allLeaves.size(); i++) {
            String d = allLeaves.get(i).getDepartment();
            if (d != null && !d.isEmpty() && !deptsSeen.contains(d)) {
                deptsSeen.add(d);
                cmbDept.getItems().add(d);
            }
        }
        cmbDept.setValue("All");
    }

    private ArrayList<LeaveRequest> filterList(String statusFilter, String deptFilter) {
        ArrayList<LeaveRequest> result = new ArrayList<LeaveRequest>();
        for (int i = 0; i < allLeaves.size(); i++) {
            LeaveRequest lr = allLeaves.get(i);
            boolean statusOk = (statusFilter == null || "All".equals(statusFilter)
                    || statusFilter.equalsIgnoreCase(lr.getStatus()));
            boolean deptOk = (deptFilter == null || "All".equals(deptFilter)
                    || deptFilter.equals(lr.getDepartment()));
            if (statusOk && deptOk) {
                result.add(lr);
            }
        }
        return result;
    }

    private void loadTable(ArrayList<LeaveRequest> list) {
        tblLeaves.getItems().clear();
        for (int i = 0; i < list.size(); i++) {
            tblLeaves.getItems().add(list.get(i));
        }
        tblLeaves.refresh();
        lblCount.setText("Showing: " + list.size() + " records");
    }

    @FXML
    public void handleRefresh(ActionEvent event) {
        updatingFilters = true;
        allLeaves = FileHelper.readList("leaveRequests.bin");
        cmbStatus.setValue("All");
        populateDeptComboBox();
        updatingFilters = false;
        loadTable(allLeaves);
    }

    @FXML
    public void handleFilter(ActionEvent event) {
        if (updatingFilters) {
            return;
        }
        String statusFilter = cmbStatus.getValue();
        String deptFilter = cmbDept.getValue();
        loadTable(filterList(statusFilter, deptFilter));
    }

    @FXML
    public void handleApprove(ActionEvent event) {
        LeaveRequest selected = tblLeaves.getSelectionModel().getSelectedItem();
        if (selected == null) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a leave request first.");
            return;
        }
        if (!"Pending".equalsIgnoreCase(selected.getStatus())) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "Already Decided",
                    "This request is already " + selected.getStatus() + ".");
            return;
        }

        // Check leave balance
        ArrayList<Employee> employees = FileHelper.readList("employees.bin");
        Employee emp = null;
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getEmployeeId().equals(selected.getEmployeeId())) {
                emp = employees.get(i);
                break;
            }
        }
        if (emp == null) {
            SceneSwitcher.showAlert(Alert.AlertType.ERROR, "Employee Not Found",
                    "Could not find employee with ID: " + selected.getEmployeeId());
            return;
        }
        int balance = emp.getLeaveBalanceByType(selected.getLeaveType());
        if (balance < selected.getDays()) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "Insufficient Balance",
                    emp.getName() + " only has " + balance + " " + selected.getLeaveType()
                            + " leave days remaining, but " + selected.getDays() + " days were requested.");
            return;
        }

        TextInputDialog dlg = new TextInputDialog("Approved by HR.");
        dlg.setTitle("Approve Leave");
        dlg.setHeaderText("Add a comment (optional):");
        Optional<String> commentResult = dlg.showAndWait();
        String comment = commentResult.isPresent() ? commentResult.get().trim() : "";

        // Update leave request
        selected.setStatus("Approved");
        selected.setReviewedBy(UserSession.getCurrentUserId());
        selected.setDecisionComment(comment);

        // Deduct from employee balance
        emp.deductLeaveBalance(selected.getLeaveType(), selected.getDays());

        // Save both files
        FileHelper.writeList("leaveRequests.bin", allLeaves);
        FileHelper.writeList("employees.bin", employees);

        tblLeaves.refresh();
        SceneSwitcher.showAlert(Alert.AlertType.INFORMATION, "Approved",
                "Leave approved for " + selected.getEmployeeName()
                        + ". Remaining " + selected.getLeaveType() + " balance: "
                        + emp.getLeaveBalanceByType(selected.getLeaveType()) + " days.");
    }

    @FXML
    public void handleReject(ActionEvent event) {
        LeaveRequest selected = tblLeaves.getSelectionModel().getSelectedItem();
        if (selected == null) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a leave request first.");
            return;
        }
        if (!"Pending".equalsIgnoreCase(selected.getStatus())) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "Already Decided",
                    "This request is already " + selected.getStatus() + ".");
            return;
        }

        TextInputDialog dlg = new TextInputDialog("Insufficient staffing during requested period.");
        dlg.setTitle("Reject Leave");
        dlg.setHeaderText("Reason for rejection:");
        Optional<String> commentResult = dlg.showAndWait();
        if (!commentResult.isPresent() || commentResult.get().trim().isEmpty()) {
            return; // user cancelled
        }

        selected.setStatus("Rejected");
        selected.setReviewedBy(UserSession.getCurrentUserId());
        selected.setDecisionComment(commentResult.get().trim());
        FileHelper.writeList("leaveRequests.bin", allLeaves);
        tblLeaves.refresh();
        SceneSwitcher.showAlert(Alert.AlertType.INFORMATION, "Rejected",
                "Leave request rejected for " + selected.getEmployeeName() + ".");
    }

    @FXML
    public void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/hr/HrDashboard.fxml",
                "HR Officer Dashboard");
    }
}
