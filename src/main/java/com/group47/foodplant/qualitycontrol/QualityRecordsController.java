package com.group47.foodplant.qualitycontrol;

import com.group47.foodplant.auth.SessionData;
import com.group47.foodplant.model.*;
import com.group47.foodplant.util.FileHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * QualityRecordsController implements User-2 Goal-8:
 * Maintaining quality audit trails, searching historical records, and appending non-destructive amendments.
 */
public class QualityRecordsController {

    @FXML
    private ComboBox<String> cmbRecordType;
    @FXML
    private RadioButton rbAll;
    @FXML
    private RadioButton rbPass;
    @FXML
    private RadioButton rbFail;

    @FXML
    private TableView<QualityRecordRow> tblRecords;
    @FXML
    private TableColumn<QualityRecordRow, String> colRecordId;
    @FXML
    private TableColumn<QualityRecordRow, String> colItem;
    @FXML
    private TableColumn<QualityRecordRow, String> colDate;
    @FXML
    private TableColumn<QualityRecordRow, String> colResult;
    @FXML
    private TableColumn<QualityRecordRow, String> colOfficer;

    @FXML
    private PieChart chartResults;
    @FXML
    private Label lblSummary;
    @FXML
    private Label lblRecordDetails;

    @FXML
    private TextField txtAmendmentNote;
    @FXML
    private TextField txtCorrectionReason;
    @FXML
    private Label lblAmendmentMessage;

    private ToggleGroup resultFilterGroup;
    private ObservableList<QualityRecordRow> loadedRecords;

    @FXML
    public void initialize() {
        colRecordId.setCellValueFactory(new PropertyValueFactory<QualityRecordRow, String>("recordId"));
        colItem.setCellValueFactory(new PropertyValueFactory<QualityRecordRow, String>("item"));
        colDate.setCellValueFactory(new PropertyValueFactory<QualityRecordRow, String>("date"));
        colResult.setCellValueFactory(new PropertyValueFactory<QualityRecordRow, String>("result"));
        colOfficer.setCellValueFactory(new PropertyValueFactory<QualityRecordRow, String>("officer"));

        cmbRecordType.setItems(FXCollections.observableArrayList(
                "Material inspections",
                "Material tests",
                "Batch inspections",
                "Quality tests",
                "Approvals",
                "Rejections"
        ));
        cmbRecordType.setValue("Material inspections");

        resultFilterGroup = new ToggleGroup();
        rbAll.setToggleGroup(resultFilterGroup);
        rbPass.setToggleGroup(resultFilterGroup);
        rbFail.setToggleGroup(resultFilterGroup);
        rbAll.setSelected(true);

        lblRecordDetails.setText("Select a record and click 'View Details'.");
        lblAmendmentMessage.setText("");

        searchRecords();
    }

    @FXML
    public void handleSearch(ActionEvent event) {
        searchRecords();
    }

    private void searchRecords() {
        String type = cmbRecordType.getValue();
        if (type == null) return;

        loadedRecords = FXCollections.observableArrayList();
        int passCount = 0;
        int failCount = 0;

        if ("Material inspections".equalsIgnoreCase(type)) {
            ArrayList<MaterialInspection> list = FileHelper.readList("rm_inspections.bin");
            for (int i = 0; i < list.size(); i++) {
                MaterialInspection mi = list.get(i);
                String res = "Pass to testing".equalsIgnoreCase(mi.getDisposition()) ? "Pass" : "Fail";
                if ("Pass".equalsIgnoreCase(res)) passCount++; else failCount++;
                loadedRecords.add(new QualityRecordRow(mi.getInspectionId(), mi.getMaterial() + " (GRN " + mi.getGrnNo() + ")", mi.getTimestamp(), mi.getDisposition(), mi.getOfficerId(), "Checklist: " + mi.getChecklistSummary() + " | Remarks: " + mi.getRemarks()));
            }

        } else if ("Material tests".equalsIgnoreCase(type)) {
            ArrayList<MaterialTest> list = FileHelper.readList("rm_tests.bin");
            for (int i = 0; i < list.size(); i++) {
                MaterialTest mt = list.get(i);
                if ("Pass".equalsIgnoreCase(mt.getVerdict())) passCount++; else failCount++;
                loadedRecords.add(new QualityRecordRow(mt.getTestId(), "GRN: " + mt.getGrnNo() + " (Line " + mt.getLineId() + ")", mt.getTestDate(), mt.getVerdict(), mt.getOfficerId(), "Moisture: " + mt.getMoisturePercent() + "% | Foreign Matter: " + mt.getForeignMatterPercent() + "% | pH: " + mt.getPhValue()));
            }

        } else if ("Batch inspections".equalsIgnoreCase(type)) {
            ArrayList<BatchInspection> list = FileHelper.readList("batch_inspections.bin");
            for (int i = 0; i < list.size(); i++) {
                BatchInspection bi = list.get(i);
                String res = "Within limit".equalsIgnoreCase(bi.getVerdict()) ? "Pass" : "Fail";
                if ("Pass".equalsIgnoreCase(res)) passCount++; else failCount++;
                loadedRecords.add(new QualityRecordRow(bi.getInspectionId(), "Batch: " + bi.getBatchId() + " (" + bi.getType() + ")", bi.getTimestamp(), bi.getVerdict(), bi.getOfficerId(), "Checklist: " + bi.getChecklistSummary() + " | Defects: " + bi.getDefectCount() + " (" + String.format("%.2f%%", bi.getDefectRate()) + ")"));
            }

        } else if ("Quality tests".equalsIgnoreCase(type)) {
            ArrayList<BatchTest> list = FileHelper.readList("quality_tests.bin");
            for (int i = 0; i < list.size(); i++) {
                BatchTest bt = list.get(i);
                if ("Pass".equalsIgnoreCase(bt.getVerdict())) passCount++; else failCount++;
                loadedRecords.add(new QualityRecordRow(bt.getTestId(), "Batch: " + bt.getBatchId(), bt.getTimestamp(), bt.getVerdict(), bt.getOfficerId(), "Weight: " + bt.getMeanWeight() + "g | pH: " + bt.getPh() + " | Moisture: " + bt.getMoisture() + "% | App: " + bt.getAppearanceScore() + " | Notes: " + bt.getRemarks()));
            }

        } else if ("Approvals".equalsIgnoreCase(type)) {
            ArrayList<BatchQCDecision> list = FileHelper.readList("qc_records.bin");
            for (int i = 0; i < list.size(); i++) {
                BatchQCDecision d = list.get(i);
                if ("Approved".equalsIgnoreCase(d.getDecision())) {
                    passCount++;
                    loadedRecords.add(new QualityRecordRow(d.getDecisionId(), "Batch: " + d.getBatchId(), d.getDecidedAt(), d.getDecision(), d.getOfficerId(), "Released Qty: " + d.getQuantity() + " | Remarks: " + d.getRemarks()));
                }
            }

        } else if ("Rejections".equalsIgnoreCase(type)) {
            ArrayList<BatchQCDecision> list = FileHelper.readList("qc_records.bin");
            for (int i = 0; i < list.size(); i++) {
                BatchQCDecision d = list.get(i);
                if ("Rejected".equalsIgnoreCase(d.getDecision())) {
                    failCount++;
                    loadedRecords.add(new QualityRecordRow(d.getDecisionId(), "Batch: " + d.getBatchId(), d.getDecidedAt(), d.getDecision(), d.getOfficerId(), "Reason: " + d.getReason() + " | Qty: " + d.getQuantity() + " | Remarks: " + d.getRemarks()));
                }
            }
        }

        applyFilter();

        lblSummary.setText("Total Records: " + loadedRecords.size() + " | Pass / Approved: " + passCount + " | Fail / Rejected: " + failCount);

        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
        chartData.add(new PieChart.Data("Pass / Approved (" + passCount + ")", passCount));
        chartData.add(new PieChart.Data("Fail / Rejected (" + failCount + ")", failCount));
        chartResults.setData(chartData);
        chartResults.setTitle("Quality Compliance Breakdown");
    }

    private void applyFilter() {
        if (loadedRecords == null) return;

        ObservableList<QualityRecordRow> filtered = FXCollections.observableArrayList();
        for (int i = 0; i < loadedRecords.size(); i++) {
            QualityRecordRow r = loadedRecords.get(i);
            String res = r.getResult().toLowerCase();
            boolean isPass = res.contains("pass") || res.contains("within") || res.contains("approve");

            if (rbAll.isSelected()) {
                filtered.add(r);
            } else if (rbPass.isSelected() && isPass) {
                filtered.add(r);
            } else if (rbFail.isSelected() && !isPass) {
                filtered.add(r);
            }
        }

        tblRecords.setItems(filtered);
    }

    @FXML
    public void handleFilterChange(ActionEvent event) {
        applyFilter();
    }

    @FXML
    public void handleViewDetails(ActionEvent event) {
        QualityRecordRow selected = tblRecords.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Selection Required");
            alert.setHeaderText(null);
            alert.setContentText("Select a record first from the table.");
            alert.showAndWait();
            return;
        }

        // Check if any amendments exist for this record in quality_amendments.bin
        ArrayList<QualityAmendment> amendments = FileHelper.readList("quality_amendments.bin");
        StringBuilder amendText = new StringBuilder();
        for (int i = 0; i < amendments.size(); i++) {
            QualityAmendment a = amendments.get(i);
            if (a.getRecordId().equalsIgnoreCase(selected.getRecordId())) {
                amendText.append("\n[Amendment on ").append(a.getAmendedAt()).append(" by ").append(a.getOfficerId())
                        .append("]: ").append(a.getAmendmentNote()).append(" (Reason: ").append(a.getReason()).append(")");
            }
        }

        lblRecordDetails.setText("Record ID: " + selected.getRecordId() + " | Subject: " + selected.getItem() + "\n" +
                "Date: " + selected.getDate() + " | Result: " + selected.getResult() + " | Officer: " + selected.getOfficer() + "\n" +
                "Details: " + selected.getDetails() +
                (amendText.length() > 0 ? "\n--- Amendment History ---" + amendText.toString() : "\n[No amendments appended yet]"));
    }

    @FXML
    public void handleAddAmendment(ActionEvent event) {
        QualityRecordRow selected = tblRecords.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblAmendmentMessage.setText("Error: Please select a record from the table first.");
            return;
        }

        String note = txtAmendmentNote.getText() != null ? txtAmendmentNote.getText().trim() : "";
        String reason = txtCorrectionReason.getText() != null ? txtCorrectionReason.getText().trim() : "";

        if (note.length() < 10) {
            lblAmendmentMessage.setText("Error: Amendment note must contain at least 10 characters.");
            return;
        }

        String officerId = SessionData.getCurrentSession() != null ? SessionData.getCurrentSession().getUserId() : "100002";
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

        // Event-10: Original records are NEVER overwritten; append an amendment entry
        QualityAmendment amendment = new QualityAmendment(selected.getRecordId(), cmbRecordType.getValue(), reason, timeStr, officerId, note);
        ArrayList<QualityAmendment> list = FileHelper.readList("quality_amendments.bin");
        list.add(amendment);
        FileHelper.writeList("quality_amendments.bin", list);

        lblAmendmentMessage.setText("Amendment note appended successfully without altering original record!");
        txtAmendmentNote.clear();
        txtCorrectionReason.clear();
        handleViewDetails(event);
    }

    @FXML
    public void handleBackToDashboard(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/group47/foodplant/qualitycontrol/QualityControlDashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Quality Control Officer Dashboard");
            stage.setScene(new Scene(root, 950, 650));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
