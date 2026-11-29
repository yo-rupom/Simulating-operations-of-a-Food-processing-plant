package com.example.dummytest1.ashfak.supplychain;

import com.example.dummytest1.ashfak.common.Batch;
import com.example.dummytest1.ashfak.common.FileHelper;
import com.example.dummytest1.ashfak.common.RecipeLine;
import com.example.dummytest1.ashfak.common.SceneSwitcher;
import com.example.dummytest1.ashfak.common.UserAccount;
import com.example.dummytest1.ashfak.common.UserSession;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Controller for User 5, Goal 7: Issue raw materials to a production batch using FEFO.
 */
public class IssueMaterialsController {

    @FXML
    private TableView<Batch> tblBatches;
    @FXML
    private TableColumn<Batch, String> colBatchId;
    @FXML
    private TableColumn<Batch, String> colProduct;
    @FXML
    private TableColumn<Batch, Integer> colPlannedQty;
    @FXML
    private TableColumn<Batch, LocalDate> colStartDate;
    @FXML
    private TableColumn<Batch, String> colSupervisor;
    @FXML
    private TableColumn<Batch, String> colBatchStatus;

    @FXML
    private TableView<MaterialRequirementRow> tblRequirements;
    @FXML
    private TableColumn<MaterialRequirementRow, String> colReqMat;
    @FXML
    private TableColumn<MaterialRequirementRow, Double> colReqNeeded;
    @FXML
    private TableColumn<MaterialRequirementRow, Double> colReqIssued;
    @FXML
    private TableColumn<MaterialRequirementRow, Double> colReqToIssue;
    @FXML
    private TableColumn<MaterialRequirementRow, Double> colReqAvail;
    @FXML
    private TableColumn<MaterialRequirementRow, Double> colReqShort;
    @FXML
    private TableColumn<MaterialRequirementRow, String> colReqStatus;

    @FXML
    private RadioButton rbPartial;
    @FXML
    private RadioButton rbHold;
    @FXML
    private RadioButton rbRaisePo;
    @FXML
    private ToggleGroup tgShortage;

    @FXML
    private TableView<MaterialIssue> tblAllocations;
    @FXML
    private TableColumn<MaterialIssue, String> colAllocMat;
    @FXML
    private TableColumn<MaterialIssue, String> colAllocLot;
    @FXML
    private TableColumn<MaterialIssue, Double> colAllocQty;

    @FXML
    private ComboBox<String> cmbReceiver;
    @FXML
    private TextField txtNotes;
    @FXML
    private CheckBox chkHandedOver;
    @FXML
    private Label lblMessage;

    private ArrayList<Batch> allBatches = new ArrayList<Batch>();
    private ArrayList<InventoryItem> allMaterials = new ArrayList<InventoryItem>();
    private ArrayList<MaterialIssue> issueLog = new ArrayList<MaterialIssue>();
    private ObservableList<MaterialRequirementRow> requirementRows = FXCollections.observableArrayList();
    private ObservableList<MaterialIssue> plannedAllocations = FXCollections.observableArrayList();
    private ArrayList<MaterialIssue> lastSavedSlip = new ArrayList<MaterialIssue>();
    private Batch loadedBatch = null;
    private boolean hasShortfall = false;

    @FXML
    public void initialize() {
        colBatchId.setCellValueFactory(new PropertyValueFactory<Batch, String>("batchId"));
        colProduct.setCellValueFactory(new PropertyValueFactory<Batch, String>("productName"));
        colPlannedQty.setCellValueFactory(new PropertyValueFactory<Batch, Integer>("plannedQuantity"));
        colStartDate.setCellValueFactory(new PropertyValueFactory<Batch, LocalDate>("plannedStartDate"));
        colSupervisor.setCellValueFactory(new PropertyValueFactory<Batch, String>("supervisorName"));
        colBatchStatus.setCellValueFactory(new PropertyValueFactory<Batch, String>("status"));

        colReqMat.setCellValueFactory(new PropertyValueFactory<MaterialRequirementRow, String>("materialName"));
        colReqNeeded.setCellValueFactory(new PropertyValueFactory<MaterialRequirementRow, Double>("requiredQty"));
        colReqIssued.setCellValueFactory(new PropertyValueFactory<MaterialRequirementRow, Double>("alreadyIssued"));
        colReqToIssue.setCellValueFactory(new PropertyValueFactory<MaterialRequirementRow, Double>("toIssue"));
        colReqAvail.setCellValueFactory(new PropertyValueFactory<MaterialRequirementRow, Double>("availableQty"));
        colReqShort.setCellValueFactory(new PropertyValueFactory<MaterialRequirementRow, Double>("shortfall"));
        colReqStatus.setCellValueFactory(new PropertyValueFactory<MaterialRequirementRow, String>("status"));
        tblRequirements.setItems(requirementRows);

        colAllocMat.setCellValueFactory(new PropertyValueFactory<MaterialIssue, String>("materialName"));
        colAllocLot.setCellValueFactory(new PropertyValueFactory<MaterialIssue, String>("lotNumber"));
        colAllocQty.setCellValueFactory(new PropertyValueFactory<MaterialIssue, Double>("quantity"));
        tblAllocations.setItems(plannedAllocations);

        loadInitialData();
    }

    private void loadInitialData() {
        allBatches = FileHelper.readList("batches.bin");
        allMaterials = FileHelper.readList("materials.bin");
        issueLog = FileHelper.readList("issueLog.bin");

        ObservableList<Batch> waiting = FXCollections.observableArrayList();
        for (int i = 0; i < allBatches.size(); i++) {
            String st = allBatches.get(i).getStatus();
            if ("Created".equals(st) || "Awaiting Materials".equals(st)
                    || "Material Hold".equals(st) || "Partially Issued".equals(st)) {
                waiting.add(allBatches.get(i));
            }
        }
        tblBatches.setItems(waiting);
        if (waiting.isEmpty()) {
            tblBatches.setPlaceholder(new Label("No batches are waiting for materials"));
        }

        ArrayList<UserAccount> users = FileHelper.readList("users.bin");
        ObservableList<String> receivers = FXCollections.observableArrayList();
        for (int i = 0; i < users.size(); i++) {
            UserAccount u = users.get(i);
            if ("Production Supervisor".equals(u.getRole()) || "General Worker".equals(u.getRole())) {
                receivers.add(u.getUserId() + " - " + u.getName());
            }
        }
        cmbReceiver.setItems(receivers);
        if (!receivers.isEmpty()) {
            cmbReceiver.setValue(receivers.get(0));
        }
    }

    @FXML
    public void handleLoadRequirement(ActionEvent event) {
        Batch selected = tblBatches.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblMessage.setText("Select a batch first.");
            return;
        }
        loadedBatch = selected;
        requirementRows.clear();
        plannedAllocations.clear();
        hasShortfall = false;

        ArrayList<RecipeLine> recipes = FileHelper.readList("recipes.bin");
        for (int i = 0; i < recipes.size(); i++) {
            RecipeLine rl = recipes.get(i);
            if (!rl.getProductId().equals(selected.getProductId())) {
                continue;
            }
            double totalNeeded = rl.getQuantityPerUnit() * selected.getPlannedQuantity() * (1.0 + rl.getWastageAllowance());
            totalNeeded = Math.round(totalNeeded * 100.0) / 100.0;

            double alreadyIssued = getAlreadyIssuedQty(selected.getBatchId(), rl.getMaterialId());
            double toIssue = Math.max(0.0, Math.round((totalNeeded - alreadyIssued) * 100.0) / 100.0);

            InventoryItem item = findMaterialById(rl.getMaterialId());
            double avail = calculateNonExpiredAvailable(item);
            String unit = (item != null) ? item.getUnit() : "kg";
            double shortfall = 0.0;
            String status = "Sufficient";
            if (avail < toIssue) {
                shortfall = Math.round((toIssue - avail) * 100.0) / 100.0;
                status = "Short";
                hasShortfall = true;
            }

            requirementRows.add(new MaterialRequirementRow(rl.getMaterialId(), rl.getMaterialName(),
                    unit, totalNeeded, alreadyIssued, toIssue, avail, shortfall, status));
        }

        if (hasShortfall) {
            lblMessage.setText("Shortfall detected! Choose a shortage option and click 'Proceed Shortage Option'.");
        } else {
            buildFefoAllocation(false);
            lblMessage.setText("All materials sufficient. FEFO lots allocated.");
        }
    }

    @FXML
    public void handleShortageProceed(ActionEvent event) {
        if (loadedBatch == null) {
            lblMessage.setText("Load a batch requirement first.");
            return;
        }
        if (rbPartial.isSelected()) {
            buildFefoAllocation(true);
            lblMessage.setText("Allocated available quantities for partial issue.");
        } else if (rbHold.isSelected()) {
            loadedBatch.setStatus("Material Hold");
            FileHelper.writeList("batches.bin", allBatches);
            loadInitialData();
            lblMessage.setText("Batch " + loadedBatch.getBatchId() + " set to Material Hold.");
        } else if (rbRaisePo.isSelected()) {
            SceneSwitcher.switchScene(event,
                    "/com/example/dummytest1/ashfak/supplychain/CreatePurchaseOrderView.fxml",
                    "Create Purchase Order");
        }
    }

    private void buildFefoAllocation(boolean allowPartial) {
        plannedAllocations.clear();
        for (int i = 0; i < requirementRows.size(); i++) {
            MaterialRequirementRow row = requirementRows.get(i);
            double need = allowPartial ? Math.min(row.getToIssue(), row.getAvailableQty()) : row.getToIssue();
            if (need <= 0) {
                continue;
            }
            InventoryItem item = findMaterialById(row.getMaterialId());
            if (item == null) {
                continue;
            }
            ArrayList<MaterialLot> sortedLots = sortLotsByExpiryAscending(item.getLots());
            double remainingNeed = need;
            for (int j = 0; j < sortedLots.size(); j++) {
                MaterialLot lot = sortedLots.get(j);
                if (lot.getExpiryDate() == null || !lot.getExpiryDate().isAfter(LocalDate.now())) {
                    continue;
                }
                if (lot.getAvailableQuantity() <= 0) {
                    continue;
                }
                double take = Math.min(remainingNeed, lot.getAvailableQuantity());
                take = Math.round(take * 100.0) / 100.0;
                if (take > 0) {
                    plannedAllocations.add(new MaterialIssue("", loadedBatch.getBatchId(),
                            item.getItemId(), item.getItemName(), lot.getLotNumber(), take,
                            "", LocalDate.now(), "", false));
                    remainingNeed = Math.round((remainingNeed - take) * 100.0) / 100.0;
                }
                if (remainingNeed <= 0) {
                    break;
                }
            }
        }
    }

    private ArrayList<MaterialLot> sortLotsByExpiryAscending(ArrayList<MaterialLot> source) {
        ArrayList<MaterialLot> copy = new ArrayList<MaterialLot>(source);
        for (int i = 0; i < copy.size() - 1; i++) {
            for (int j = 0; j < copy.size() - 1 - i; j++) {
                LocalDate d1 = copy.get(j).getExpiryDate();
                LocalDate d2 = copy.get(j + 1).getExpiryDate();
                if (d1 != null && d2 != null && d1.isAfter(d2)) {
                    MaterialLot temp = copy.get(j);
                    copy.set(j, copy.get(j + 1));
                    copy.set(j + 1, temp);
                }
            }
        }
        return copy;
    }

    @FXML
    public void handleIssueMaterials(ActionEvent event) {
        if (loadedBatch == null) {
            lblMessage.setText("Load a batch requirement first.");
            return;
        }
        if (plannedAllocations.isEmpty()) {
            lblMessage.setText("No allocated lots ready to issue.");
            return;
        }
        String receiver = cmbReceiver.getValue();
        if (receiver == null || receiver.isEmpty()) {
            lblMessage.setText("Select a receiver.");
            return;
        }
        if (!chkHandedOver.isSelected()) {
            lblMessage.setText("Tick 'Materials physically handed over' before issuing.");
            return;
        }
        String notes = txtNotes.getText().trim();
        if (notes.length() > 200) {
            lblMessage.setText("Notes cannot exceed 200 characters.");
            return;
        }

        ArrayList<StockTransaction> txList = FileHelper.readList("stockTransactions.bin");
        String issueNo = String.format("ISS-%d-%04d", LocalDate.now().getYear(), issueLog.size() + 1);
        lastSavedSlip.clear();

        for (int i = 0; i < plannedAllocations.size(); i++) {
            MaterialIssue mi = plannedAllocations.get(i);
            mi.setIssueNumber(issueNo);
            mi.setReceiverName(receiver);
            mi.setIssuedDate(LocalDate.now());
            mi.setNotes(notes);
            mi.setHandedOver(true);

            InventoryItem item = findMaterialById(mi.getMaterialId());
            if (item != null) {
                for (int l = 0; l < item.getLots().size(); l++) {
                    MaterialLot lot = item.getLots().get(l);
                    if (lot.getLotNumber().equals(mi.getLotNumber())) {
                        lot.setAvailableQuantity(Math.max(0.0, lot.getAvailableQuantity() - mi.getQuantity()));
                        break;
                    }
                }
                item.recalculateTotalsFromLots();
            }

            issueLog.add(mi);
            lastSavedSlip.add(mi);

            String txId = String.format("TX-%05d", txList.size() + 1);
            txList.add(new StockTransaction(txId, "ISSUE", mi.getMaterialId(), mi.getMaterialName(),
                    mi.getLotNumber(), mi.getQuantity(), issueNo, LocalDate.now(), UserSession.getCurrentUserId()));
        }

        boolean partial = hasShortfall && rbPartial.isSelected();
        loadedBatch.setStatus(partial ? "Partially Issued" : "Materials Issued");

        FileHelper.writeList("materials.bin", allMaterials);
        FileHelper.writeList("issueLog.bin", issueLog);
        FileHelper.writeList("stockTransactions.bin", txList);
        FileHelper.writeList("batches.bin", allBatches);

        String lowWarning = checkLowStockWarning();
        loadInitialData();
        lblMessage.setText("Materials issued under " + issueNo + ". Batch status: " + loadedBatch.getStatus() + lowWarning);
    }

    private String checkLowStockWarning() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < allMaterials.size(); i++) {
            InventoryItem item = allMaterials.get(i);
            if (item.isLowStock()) {
                sb.append(" | LOW STOCK: ").append(item.getItemName());
            }
        }
        return sb.toString();
    }

    @FXML
    public void handleExportSlip(ActionEvent event) {
        if (lastSavedSlip.isEmpty()) {
            lblMessage.setText("Issue materials first before exporting slip.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Material Issue Slip");
        chooser.setInitialFileName(lastSavedSlip.get(0).getIssueNumber() + ".txt");
        File file = chooser.showSaveDialog(tblAllocations.getScene().getWindow());
        if (file == null) {
            return;
        }
        PrintWriter writer = null;
        try {
            writer = new PrintWriter(new FileWriter(file));
            MaterialIssue first = lastSavedSlip.get(0);
            writer.println("PRAN FOODS - MATERIAL ISSUE SLIP");
            writer.println("Issue No: " + first.getIssueNumber());
            writer.println("Batch ID: " + first.getBatchId());
            writer.println("Receiver: " + first.getReceiverName());
            writer.println("Date: " + first.getIssuedDate());
            writer.println("------------------------------------------");
            for (int i = 0; i < lastSavedSlip.size(); i++) {
                MaterialIssue mi = lastSavedSlip.get(i);
                writer.println(mi.getMaterialName() + " | Lot: " + mi.getLotNumber() + " | Qty: " + mi.getQuantity());
            }
            lblMessage.setText("Slip exported to " + file.getName());
        } catch (IOException e) {
            lblMessage.setText("Export failed: " + e.getMessage());
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    private double getAlreadyIssuedQty(String batchId, String materialId) {
        double sum = 0.0;
        for (int i = 0; i < issueLog.size(); i++) {
            MaterialIssue mi = issueLog.get(i);
            if (mi.getBatchId().equals(batchId) && mi.getMaterialId().equals(materialId)) {
                sum += mi.getQuantity();
            }
        }
        return sum;
    }

    private InventoryItem findMaterialById(String materialId) {
        for (int i = 0; i < allMaterials.size(); i++) {
            if (allMaterials.get(i).getItemId().equals(materialId)) {
                return allMaterials.get(i);
            }
        }
        return null;
    }

    private double calculateNonExpiredAvailable(InventoryItem item) {
        if (item == null) {
            return 0.0;
        }
        double sum = 0.0;
        for (int i = 0; i < item.getLots().size(); i++) {
            MaterialLot lot = item.getLots().get(i);
            if (lot.getExpiryDate() != null && lot.getExpiryDate().isAfter(LocalDate.now())) {
                sum += lot.getAvailableQuantity();
            }
        }
        return Math.round(sum * 100.0) / 100.0;
    }

    @FXML
    public void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/supplychain/SupplyChainDashboard.fxml",
                "Supply Chain & Inventory Dashboard");
    }
}
