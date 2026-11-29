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
 * RecordMaterialTestController implements User-2 Goal-2:
 * Recording chemical and physical lab test results for raw materials.
 */
public class RecordMaterialTestController {

    @FXML
    private TableView<GoodsReceiptLine> tblAwaitingTests;
    @FXML
    private TableColumn<GoodsReceiptLine, String> colGrnNo;
    @FXML
    private TableColumn<GoodsReceiptLine, String> colLineId;
    @FXML
    private TableColumn<GoodsReceiptLine, String> colMaterial;
    @FXML
    private TableColumn<GoodsReceiptLine, String> colSupplier;
    @FXML
    private TableColumn<GoodsReceiptLine, String> colLotNo;

    @FXML
    private Label lblSelectedLine;

    @FXML
    private TextField txtMoisture;
    @FXML
    private TextField txtForeignMatter;
    @FXML
    private TextField txtPh;

    @FXML
    private Label lblEvaluationResult;
    @FXML
    private PieChart chartParameters;

    @FXML
    private Label lblMessage;

    private String currentVerdict = "";

    @FXML
    public void initialize() {
        colGrnNo.setCellValueFactory(new PropertyValueFactory<GoodsReceiptLine, String>("grnNo"));
        colLineId.setCellValueFactory(new PropertyValueFactory<GoodsReceiptLine, String>("lineId"));
        colMaterial.setCellValueFactory(new PropertyValueFactory<GoodsReceiptLine, String>("material"));
        colSupplier.setCellValueFactory(new PropertyValueFactory<GoodsReceiptLine, String>("supplier"));
        colLotNo.setCellValueFactory(new PropertyValueFactory<GoodsReceiptLine, String>("lotNo"));

        lblSelectedLine.setText("Select a shipment line and click 'Enter Results'.");
        lblEvaluationResult.setText("Evaluation: Pending");
        lblMessage.setText("");

        loadAwaitingTests();
    }

    private void loadAwaitingTests() {
        ArrayList<GoodsReceiptLine> allLines = FileHelper.readList("goodsReceipts.bin");
        ObservableList<GoodsReceiptLine> awaiting = FXCollections.observableArrayList();

        for (int i = 0; i < allLines.size(); i++) {
            GoodsReceiptLine line = allLines.get(i);
            if ("Awaiting Test".equalsIgnoreCase(line.getInspectionStatus())) {
                awaiting.add(line);
            }
        }

        tblAwaitingTests.setItems(awaiting);
        if (awaiting.isEmpty()) {
            lblMessage.setText("No shipments awaiting tests.");
        }
    }

    @FXML
    public void handleEnterResults(ActionEvent event) {
        GoodsReceiptLine selected = tblAwaitingTests.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Selection Required");
            alert.setHeaderText(null);
            alert.setContentText("Select a shipment line first from the table.");
            alert.showAndWait();
            return;
        }

        lblSelectedLine.setText("Testing: " + selected.getMaterial() + " (GRN: " + selected.getGrnNo() + ", Line: " + selected.getLineId() + ") | Supplier: " + selected.getSupplier() + " | Lot: " + selected.getLotNo());

        // Default standard values for convenience
        txtMoisture.setText("11.5");
        txtForeignMatter.setText("0.2");
        txtPh.setText("5.2");
        lblEvaluationResult.setText("Values loaded. Click 'Evaluate'.");
    }

    @FXML
    public void handleEvaluate(ActionEvent event) {
        String mStr = txtMoisture.getText() != null ? txtMoisture.getText().trim() : "";
        String fStr = txtForeignMatter.getText() != null ? txtForeignMatter.getText().trim() : "";
        String pStr = txtPh.getText() != null ? txtPh.getText().trim() : "";

        double moisture = 0;
        double foreign = 0;
        double ph = 0;

        try {
            moisture = Double.parseDouble(mStr);
            foreign = Double.parseDouble(fStr);
            ph = Double.parseDouble(pStr);
        } catch (NumberFormatException e) {
            lblEvaluationResult.setText("Error: All values must be valid numbers.");
            return;
        }

        int passed = 0;
        int failed = 0;

        // Moisture limit <= 14.0%
        if (moisture >= 0 && moisture <= 14.0) passed++;
        else failed++;

        // Foreign Matter limit <= 1.0%
        if (foreign >= 0 && foreign <= 1.0) passed++;
        else failed++;

        // pH limit 3.5 to 7.0
        if (ph >= 3.5 && ph <= 7.0) passed++;
        else failed++;

        currentVerdict = (failed == 0) ? "Pass" : "Fail";
        lblEvaluationResult.setText("Overall Verdict: " + currentVerdict + " (" + passed + " passed, " + failed + " failed)");

        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
        chartData.add(new PieChart.Data("Passed Specs (" + passed + ")", passed));
        chartData.add(new PieChart.Data("Failed Specs (" + failed + ")", failed));
        chartParameters.setData(chartData);
        chartParameters.setTitle("Lab Test Specs Result");
    }

    @FXML
    public void handleSaveResults(ActionEvent event) {
        GoodsReceiptLine selected = tblAwaitingTests.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblMessage.setText("Error: Please select a shipment first.");
            return;
        }

        if (currentVerdict.isEmpty()) {
            lblMessage.setText("Error: Please evaluate the test parameters first.");
            return;
        }

        double moisture = Double.parseDouble(txtMoisture.getText().trim());
        double foreign = Double.parseDouble(txtForeignMatter.getText().trim());
        double ph = Double.parseDouble(txtPh.getText().trim());

        String officerId = SessionData.getCurrentSession() != null ? SessionData.getCurrentSession().getUserId() : "100002";
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        String testId = "RM-TST-" + System.currentTimeMillis() % 10000;

        MaterialTest testRecord = new MaterialTest(testId, selected.getGrnNo(), selected.getLineId(), timeStr, moisture, foreign, ph, currentVerdict, officerId, timeStr, 0);

        ArrayList<MaterialTest> tests = FileHelper.readList("rm_tests.bin");
        tests.add(testRecord);
        FileHelper.writeList("rm_tests.bin", tests);

        // Update goodsReceipts.bin line
        String newStatus = "Pass".equalsIgnoreCase(currentVerdict) ? "Approved for Use" : "Failed Test";
        ArrayList<GoodsReceiptLine> allLines = FileHelper.readList("goodsReceipts.bin");
        for (int i = 0; i < allLines.size(); i++) {
            GoodsReceiptLine line = allLines.get(i);
            if (line.getGrnNo().equalsIgnoreCase(selected.getGrnNo()) && line.getLineId().equalsIgnoreCase(selected.getLineId())) {
                line.setInspectionStatus(newStatus);
                break;
            }
        }
        FileHelper.writeList("goodsReceipts.bin", allLines);

        // If passed, add to usable stock in materials.bin
        if ("Pass".equalsIgnoreCase(currentVerdict)) {
            ArrayList<Material> materials = FileHelper.readList("materials.bin");
            for (int i = 0; i < materials.size(); i++) {
                Material m = materials.get(i);
                if (m.getName().toLowerCase().contains(selected.getMaterial().toLowerCase()) ||
                        selected.getMaterial().toLowerCase().contains(m.getName().toLowerCase())) {
                    m.setQuantity(m.getQuantity() + selected.getQuantity());
                    break;
                }
            }
            FileHelper.writeList("materials.bin", materials);
        }

        // Notify Supply Chain Officer
        ArrayList<Notification> notifs = FileHelper.readList("notifications.bin");
        String notifId = "NOTIF-" + System.currentTimeMillis() % 10000;
        String notifMsg = "Test results recorded for " + selected.getMaterial() + " (GRN " + selected.getGrnNo() + "): " + newStatus;
        notifs.add(new Notification(notifId, "Supply Chain & Inventory Officer", "All", notifMsg, timeStr, false));
        FileHelper.writeList("notifications.bin", notifs);

        lblMessage.setText("Test results saved successfully! Line status: " + newStatus);
        loadAwaitingTests();
        lblSelectedLine.setText("Test recorded. Select another shipment if available.");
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
