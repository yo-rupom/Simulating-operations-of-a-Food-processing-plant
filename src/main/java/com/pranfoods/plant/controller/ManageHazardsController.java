package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.Hazard;
import com.pranfoods.plant.model.Notification;
import com.pranfoods.plant.util.BinaryFileHelper;
import com.pranfoods.plant.util.SceneSwitcher;
import com.pranfoods.plant.util.Session;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * User 8, Goal 4: View all hazard reports and update their review/resolution status.
 */
public class ManageHazardsController {

    @FXML private TableView<Hazard> tblHazards;
    @FXML private TableColumn<Hazard, String> colHazardId;
    @FXML private TableColumn<Hazard, String> colType;
    @FXML private TableColumn<Hazard, String> colLocation;
    @FXML private TableColumn<Hazard, String> colSeverity;
    @FXML private TableColumn<Hazard, String> colStatus;
    @FXML private TableColumn<Hazard, LocalDate> colDate;

    @FXML private ComboBox<String> cmbStatusFilter;
    @FXML private ComboBox<String> cmbSeverityFilter;
    @FXML private CheckBox chkUnresolvedOnly;

    @FXML private Label lblOpen;
    @FXML private Label lblUnderReview;
    @FXML private Label lblResolved;
    @FXML private Label lblClosed;
    @FXML private PieChart pieHazardStatus;

    @FXML private TextArea taDetails;
    @FXML private ComboBox<String> cmbNewStatus;
    @FXML private TextArea taActionTaken;
    @FXML private Label lblError;
    @FXML private Label lblSuccess;

    private ArrayList<Hazard> allHazards = new ArrayList<Hazard>();

    @FXML
    public void initialize() {
        colHazardId.setCellValueFactory(new PropertyValueFactory<Hazard, String>("hazardId"));
        colType.setCellValueFactory(new PropertyValueFactory<Hazard, String>("hazardType"));
        colLocation.setCellValueFactory(new PropertyValueFactory<Hazard, String>("location"));
        colSeverity.setCellValueFactory(new PropertyValueFactory<Hazard, String>("severity"));
        colStatus.setCellValueFactory(new PropertyValueFactory<Hazard, String>("status"));
        colDate.setCellValueFactory(new PropertyValueFactory<Hazard, LocalDate>("reportedDate"));

        cmbStatusFilter.getItems().addAll("All", "Open", "Under Review", "Resolved", "Closed");
        cmbStatusFilter.setValue("All");
        cmbSeverityFilter.getItems().addAll("All", "Critical", "High", "Medium", "Low");
        cmbSeverityFilter.setValue("All");

        cmbNewStatus.getItems().addAll("Open", "Under Review", "Resolved", "Closed");
        cmbNewStatus.setDisable(true);
        taActionTaken.setDisable(true);

        loadHazards();
    }

    private void loadHazards() {
        allHazards = BinaryFileHelper.readList("hazards.bin");
        sortBySeverityAndDate(allHazards);

        if (allHazards.isEmpty()) {
            tblHazards.setPlaceholder(new Label("No hazard reports found"));
        }
        refreshView(allHazards);
    }

    private void sortBySeverityAndDate(ArrayList<Hazard> list) {
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = i + 1; j < list.size(); j++) {
                Hazard a = list.get(i);
                Hazard b = list.get(j);
                int rA = severityRank(a.getSeverity());
                int rB = severityRank(b.getSeverity());
                boolean swap = false;
                if (rB < rA) {
                    swap = true;
                } else if (rB == rA && a.getReportedDate() != null && b.getReportedDate() != null
                        && b.getReportedDate().isAfter(a.getReportedDate())) {
                    swap = true;
                }
                if (swap) {
                    list.set(i, b);
                    list.set(j, a);
                }
            }
        }
    }

    private int severityRank(String sev) {
        if ("Critical".equals(sev)) return 1;
        if ("High".equals(sev)) return 2;
        if ("Medium".equals(sev)) return 3;
        return 4;
    }

    @FXML
    private void handleFilter(ActionEvent event) {
        lblError.setText("");
        String statusF = cmbStatusFilter.getValue();
        String sevF = cmbSeverityFilter.getValue();
        boolean unresolvedOnly = chkUnresolvedOnly.isSelected();

        ArrayList<Hazard> filtered = new ArrayList<Hazard>();
        for (Hazard h : allHazards) {
            if (statusF != null && !"All".equals(statusF) && !statusF.equals(h.getStatus())) {
                continue;
            }
            if (sevF != null && !"All".equals(sevF) && !sevF.equals(h.getSeverity())) {
                continue;
            }
            if (unresolvedOnly && ("Resolved".equals(h.getStatus()) || "Closed".equals(h.getStatus()))) {
                continue;
            }
            filtered.add(h);
        }
        refreshView(filtered);
    }

    @FXML
    private void handleSelectHazard() {
        Hazard selected = tblHazards.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        cmbNewStatus.setDisable(false);
        taActionTaken.setDisable(false);

        StringBuilder sb = new StringBuilder();
        sb.append("Hazard ID: ").append(selected.getHazardId()).append("\n");
        sb.append("Type: ").append(selected.getHazardType()).append(" | Location: ").append(selected.getLocation()).append("\n");
        sb.append("Severity: ").append(selected.getSeverity()).append(" | Status: ").append(selected.getStatus()).append("\n");
        sb.append("Reported: ").append(selected.getReportedDate()).append(" by ").append(selected.getReportedBy()).append("\n");
        sb.append("Description: ").append(selected.getDescription()).append("\n");
        sb.append("Action Taken: ").append(selected.getActionTaken() == null ? "" : selected.getActionTaken());
        taDetails.setText(sb.toString());

        taActionTaken.setText(selected.getActionTaken() == null ? "" : selected.getActionTaken());
    }

    @FXML
    private void handleUpdate(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");

        Hazard selected = tblHazards.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblError.setText("Please select a hazard row first.");
            return;
        }
        String newStatus = cmbNewStatus.getValue();
        if (newStatus == null) {
            lblError.setText("Please choose a new status.");
            return;
        }

        String actionTaken = taActionTaken.getText() == null ? "" : taActionTaken.getText().trim();
        if (actionTaken.length() > 200) {
            lblError.setText("Action taken cannot exceed 200 characters.");
            return;
        }

        String curr = selected.getStatus();
        boolean legal = ("Open".equals(curr) && "Under Review".equals(newStatus))
                || ("Under Review".equals(curr) && "Resolved".equals(newStatus))
                || ("Resolved".equals(curr) && "Closed".equals(newStatus));
        if (!legal) {
            lblError.setText("Invalid status change (must follow Open -> Under Review -> Resolved -> Closed).");
            return;
        }

        if (("Resolved".equals(newStatus) || "Closed".equals(newStatus)) && actionTaken.isEmpty()) {
            lblError.setText("Action taken is required to resolve or close a hazard.");
            return;
        }

        String updater = Session.getCurrentUser() != null ? Session.getCurrentUser().getUserId() : "800001";
        for (Hazard h : allHazards) {
            if (h.getHazardId().equals(selected.getHazardId())) {
                h.setStatus(newStatus);
                h.setActionTaken(actionTaken);
                h.setUpdatedBy(updater);
                h.setUpdatedAt(LocalDateTime.now());
                break;
            }
        }
        BinaryFileHelper.writeList("hazards.bin", allHazards);

        if ("Resolved".equals(newStatus) || "Closed".equals(newStatus)) {
            ArrayList<Notification> notifs = BinaryFileHelper.readList("notifications.bin");
            boolean modified = false;
            for (Notification n : notifs) {
                if (selected.getHazardId().equals(n.getReferenceId())) {
                    n.setCleared(true);
                    modified = true;
                }
            }
            if (modified) {
                BinaryFileHelper.writeList("notifications.bin", notifs);
            }
        }

        lblSuccess.setText("Hazard status updated successfully.");
        cmbNewStatus.setValue(null);
        taActionTaken.clear();
        loadHazards();
    }

    private void refreshView(ArrayList<Hazard> list) {
        tblHazards.setItems(FXCollections.observableArrayList(list));

        int open = 0;
        int review = 0;
        int resolved = 0;
        int closed = 0;
        for (Hazard h : list) {
            if ("Open".equals(h.getStatus())) open++;
            else if ("Under Review".equals(h.getStatus())) review++;
            else if ("Resolved".equals(h.getStatus())) resolved++;
            else if ("Closed".equals(h.getStatus())) closed++;
        }

        lblOpen.setText("Open: " + open);
        lblUnderReview.setText("Under Review: " + review);
        lblResolved.setText("Resolved: " + resolved);
        lblClosed.setText("Closed: " + closed);

        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
        if (open > 0) chartData.add(new PieChart.Data("Open (" + open + ")", open));
        if (review > 0) chartData.add(new PieChart.Data("Under Review (" + review + ")", review));
        if (resolved > 0) chartData.add(new PieChart.Data("Resolved (" + resolved + ")", resolved));
        if (closed > 0) chartData.add(new PieChart.Data("Closed (" + closed + ")", closed));
        pieHazardStatus.setData(chartData);
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event, "SafetyDashboard.fxml", "Pran Foods - Safety Officer Dashboard");
    }
}
