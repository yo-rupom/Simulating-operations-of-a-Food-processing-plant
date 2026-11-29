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
 * Controller for Goal 5: Performance Evaluation.
 * Loads performance.bin and shows evaluation records.
 * Allows adding a new performance record for any employee.
 */
public class PerformanceController {

    @FXML private ComboBox<String> cmbDept;
    @FXML private javafx.scene.control.TextField txtPeriod;
    @FXML private TableView<PerformanceRecord> tblPerformance;
    @FXML private TableColumn<PerformanceRecord, String> colRecId;
    @FXML private TableColumn<PerformanceRecord, String> colEmpId;
    @FXML private TableColumn<PerformanceRecord, String> colName;
    @FXML private TableColumn<PerformanceRecord, String> colDept;
    @FXML private TableColumn<PerformanceRecord, String> colPeriod;
    @FXML private TableColumn<PerformanceRecord, Integer> colQuality;
    @FXML private TableColumn<PerformanceRecord, Integer> colProd;
    @FXML private TableColumn<PerformanceRecord, Double> colAtt;
    @FXML private TableColumn<PerformanceRecord, Double> colOverall;
    @FXML private TableColumn<PerformanceRecord, String> colGrade;
    @FXML private TableColumn<PerformanceRecord, Boolean> colTraining;
    @FXML private Label lblCount;

    private ArrayList<PerformanceRecord> allRecords;

    @FXML
    public void initialize() {
        colRecId.setCellValueFactory(new PropertyValueFactory<PerformanceRecord, String>("recordId"));
        colEmpId.setCellValueFactory(new PropertyValueFactory<PerformanceRecord, String>("employeeId"));
        colName.setCellValueFactory(new PropertyValueFactory<PerformanceRecord, String>("employeeName"));
        colDept.setCellValueFactory(new PropertyValueFactory<PerformanceRecord, String>("department"));
        colPeriod.setCellValueFactory(new PropertyValueFactory<PerformanceRecord, String>("period"));
        colQuality.setCellValueFactory(new PropertyValueFactory<PerformanceRecord, Integer>("qualityScore"));
        colProd.setCellValueFactory(new PropertyValueFactory<PerformanceRecord, Integer>("productivityScore"));
        colAtt.setCellValueFactory(new PropertyValueFactory<PerformanceRecord, Double>("attendanceScore"));
        colOverall.setCellValueFactory(new PropertyValueFactory<PerformanceRecord, Double>("overallScore"));
        colGrade.setCellValueFactory(new PropertyValueFactory<PerformanceRecord, String>("grade"));
        colTraining.setCellValueFactory(new PropertyValueFactory<PerformanceRecord, Boolean>("recommendTraining"));

        allRecords = FileHelper.readList("performance.bin");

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

        loadTable(allRecords);
    }

    private void loadTable(ArrayList<PerformanceRecord> list) {
        tblPerformance.getItems().clear();
        for (int i = 0; i < list.size(); i++) {
            tblPerformance.getItems().add(list.get(i));
        }
        lblCount.setText("Total Records: " + list.size());
    }

    @FXML
    public void handleFilter(ActionEvent event) {
        String deptFilter = cmbDept.getValue();
        String periodFilter = txtPeriod.getText().trim();
        ArrayList<PerformanceRecord> filtered = new ArrayList<PerformanceRecord>();
        for (int i = 0; i < allRecords.size(); i++) {
            PerformanceRecord pr = allRecords.get(i);
            boolean deptOk = (deptFilter == null || "All".equals(deptFilter)
                    || deptFilter.equals(pr.getDepartment()));
            boolean periodOk = periodFilter.isEmpty()
                    || pr.getPeriod().toLowerCase().contains(periodFilter.toLowerCase());
            if (deptOk && periodOk) {
                filtered.add(pr);
            }
        }
        loadTable(filtered);
    }

    @FXML
    public void handleAddEvaluation(ActionEvent event) {
        TextInputDialog dlg = new TextInputDialog();
        dlg.setTitle("Add Performance Evaluation");

        dlg.setHeaderText("Enter Employee ID:");
        dlg.setContentText("Employee ID:");
        Optional<String> idResult = dlg.showAndWait();
        if (!idResult.isPresent() || idResult.get().trim().isEmpty()) {
            return;
        }
        String empId = idResult.get().trim();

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

        dlg.getEditor().setText("Q4 2026");
        dlg.setHeaderText("Evaluation Period (e.g. Q4 2026):");
        dlg.setContentText("Period:");
        Optional<String> periodResult = dlg.showAndWait();
        String period = (periodResult.isPresent() && !periodResult.get().trim().isEmpty())
                ? periodResult.get().trim() : "Q4 2026";

        // Collect scores (1-5 scale). Use simple text input.
        int quality = collectScore(dlg, "Quality Score (1-5):", "Quality:", 4);
        int productivity = collectScore(dlg, "Productivity Score (1-5):", "Productivity:", 4);
        double attendance = collectDoubleScore(dlg, "Attendance Score (1.0-5.0):", "Attendance:", 4.0);
        int teamwork = collectScore(dlg, "Teamwork Score (1-5):", "Teamwork:", 4);
        int safety = collectScore(dlg, "Safety Score (1-5):", "Safety:", 4);
        int discipline = collectScore(dlg, "Discipline Score (1-5):", "Discipline:", 4);

        double overall = PerformanceRecord.calculateOverall(
                quality, productivity, attendance, teamwork, safety, discipline);
        String grade = PerformanceRecord.calculateGrade(overall);

        dlg.getEditor().setText("No");
        dlg.setHeaderText("Recommend Training? (Yes / No):");
        dlg.setContentText("Training (Yes/No):");
        Optional<String> trainResult = dlg.showAndWait();
        boolean train = trainResult.isPresent()
                && trainResult.get().trim().equalsIgnoreCase("Yes");

        String newId = "PERF-" + String.format("%03d", allRecords.size() + 1);

        PerformanceRecord pr = new PerformanceRecord(
                newId, empId, empName, empDept, period,
                quality, productivity, attendance, teamwork, safety, discipline,
                overall, grade, "", "", train,
                UserSession.getCurrentUserId(), LocalDate.now()
        );
        allRecords.add(pr);
        FileHelper.writeList("performance.bin", allRecords);
        loadTable(allRecords);
        SceneSwitcher.showAlert(Alert.AlertType.INFORMATION, "Saved",
                "Performance record saved for " + empName
                        + ". Overall: " + overall + " (" + grade + ").");
    }

    /** Helper: collect an integer score from a TextInputDialog, returning defaultValue on error. */
    private int collectScore(TextInputDialog dlg, String header, String label, int defaultValue) {
        dlg.getEditor().setText(String.valueOf(defaultValue));
        dlg.setHeaderText(header);
        dlg.setContentText(label);
        Optional<String> result = dlg.showAndWait();
        if (!result.isPresent() || result.get().trim().isEmpty()) {
            return defaultValue;
        }
        try {
            int v = Integer.parseInt(result.get().trim());
            if (v < 1) {
                return 1;
            }
            if (v > 5) {
                return 5;
            }
            return v;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** Helper: collect a double score from a TextInputDialog, returning defaultValue on error. */
    private double collectDoubleScore(TextInputDialog dlg, String header, String label, double defaultValue) {
        dlg.getEditor().setText(String.valueOf(defaultValue));
        dlg.setHeaderText(header);
        dlg.setContentText(label);
        Optional<String> result = dlg.showAndWait();
        if (!result.isPresent() || result.get().trim().isEmpty()) {
            return defaultValue;
        }
        try {
            double v = Double.parseDouble(result.get().trim());
            if (v < 1.0) {
                return 1.0;
            }
            if (v > 5.0) {
                return 5.0;
            }
            return v;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    @FXML
    public void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/hr/HrDashboard.fxml",
                "HR Officer Dashboard");
    }
}
