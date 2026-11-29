package com.group47.foodplant.plantmanager;

import com.group47.foodplant.auth.SessionData;
import com.group47.foodplant.model.Incident;
import com.group47.foodplant.model.Notification;
import com.group47.foodplant.util.FileHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * MajorIncidentsController implements User-1 Goal-6:
 * Reviewing major plant incidents (High and Critical severity) and assigning follow-up decisions.
 */
public class MajorIncidentsController {

    @FXML
    private TableView<Incident> tblIncidents;
    @FXML
    private TableColumn<Incident, String> colIncidentId;
    @FXML
    private TableColumn<Incident, String> colDate;
    @FXML
    private TableColumn<Incident, String> colCategory;
    @FXML
    private TableColumn<Incident, String> colSeverity;
    @FXML
    private TableColumn<Incident, String> colReporter;
    @FXML
    private TableColumn<Incident, String> colStatus;

    @FXML
    private ComboBox<String> cmbTypeFilter;
    @FXML
    private ComboBox<String> cmbStatusFilter;

    @FXML
    private Label lblIncidentDetails;

    @FXML
    private RadioButton rbAcknowledge;
    @FXML
    private RadioButton rbInvestigate;
    @FXML
    private RadioButton rbEscalate;

    @FXML
    private TextField txtComments;

    @FXML
    private Label lblMessage;

    private ToggleGroup decisionToggleGroup;
    private ObservableList<Incident> allIncidents;

    @FXML
    public void initialize() {
        colIncidentId.setCellValueFactory(new PropertyValueFactory<Incident, String>("incidentId"));
        colDate.setCellValueFactory(new PropertyValueFactory<Incident, String>("occurredAt"));
        colCategory.setCellValueFactory(new PropertyValueFactory<Incident, String>("category"));
        colSeverity.setCellValueFactory(new PropertyValueFactory<Incident, String>("severity"));
        colReporter.setCellValueFactory(new PropertyValueFactory<Incident, String>("reporter"));
        colStatus.setCellValueFactory(new PropertyValueFactory<Incident, String>("status"));

        cmbTypeFilter.setItems(FXCollections.observableArrayList("All", "Production", "Safety", "Machinery"));
        cmbTypeFilter.setValue("All");

        cmbStatusFilter.setItems(FXCollections.observableArrayList("All", "Open", "Under Review", "Reviewed", "Under Investigation", "Escalated", "Closed"));
        cmbStatusFilter.setValue("All");

        decisionToggleGroup = new ToggleGroup();
        rbAcknowledge.setToggleGroup(decisionToggleGroup);
        rbInvestigate.setToggleGroup(decisionToggleGroup);
        rbEscalate.setToggleGroup(decisionToggleGroup);
        rbAcknowledge.setSelected(true);

        lblIncidentDetails.setText("Select an incident and click 'View Incident'.");
        lblMessage.setText("");

        loadIncidents();
    }

    private void loadIncidents() {
        ArrayList<Incident> rawList = FileHelper.readList("incidents.bin");
        allIncidents = FXCollections.observableArrayList();

        // By default CRA says show High and Critical incidents
        for (int i = 0; i < rawList.size(); i++) {
            Incident inc = rawList.get(i);
            if ("High".equalsIgnoreCase(inc.getSeverity()) || "Critical".equalsIgnoreCase(inc.getSeverity())) {
                allIncidents.add(inc);
            }
        }

        applyFilters();
    }

    @FXML
    public void handleFilter(ActionEvent event) {
        applyFilters();
    }

    private void applyFilters() {
        if (allIncidents == null) return;

        String type = cmbTypeFilter.getValue();
        String status = cmbStatusFilter.getValue();

        ObservableList<Incident> filtered = FXCollections.observableArrayList();
        for (int i = 0; i < allIncidents.size(); i++) {
            Incident inc = allIncidents.get(i);
            boolean typeMatch = type == null || "All".equalsIgnoreCase(type) || inc.getCategory().equalsIgnoreCase(type);
            boolean statusMatch = status == null || "All".equalsIgnoreCase(status) || inc.getStatus().equalsIgnoreCase(status);

            if (typeMatch && statusMatch) {
                filtered.add(inc);
            }
        }

        tblIncidents.setItems(filtered);
    }

    @FXML
    public void handleViewIncident(ActionEvent event) {
        Incident selected = tblIncidents.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Selection Required");
            alert.setHeaderText(null);
            alert.setContentText("Select an incident first from the table.");
            alert.showAndWait();
            return;
        }

        lblIncidentDetails.setText("Incident ID: " + selected.getIncidentId() + " | Occurred At: " + selected.getOccurredAt() + "\n" +
                "Category: " + selected.getCategory() + " | Severity: " + selected.getSeverity() + " | Status: " + selected.getStatus() + "\n" +
                "Location: " + selected.getLocation() + " | Reporter: " + selected.getReporter() + " | Linked: " + selected.getLinkedEntity() + "\n" +
                "Description: " + selected.getDescription() + "\n" +
                (selected.getManagerDecision().isEmpty() ? "" : "Previous Decision: " + selected.getManagerDecision() + " - " + selected.getManagerComments()));
    }

    @FXML
    public void handleSaveReview(ActionEvent event) {
        Incident selected = tblIncidents.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblMessage.setText("Error: Please select an incident first.");
            return;
        }

        String comments = txtComments.getText() != null ? txtComments.getText().trim() : "";
        if (comments.length() < 10) {
            lblMessage.setText("Error: Comments are required (minimum 10 characters).");
            return;
        }

        String decision = "Acknowledge";
        String newStatus = "Reviewed";

        if (rbInvestigate.isSelected()) {
            decision = "Request further investigation";
            newStatus = "Under Investigation";
        } else if (rbEscalate.isSelected()) {
            decision = "Escalate";
            newStatus = "Escalated";
        }

        String managerId = SessionData.getCurrentSession() != null ? SessionData.getCurrentSession().getUserId() : "100001";
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

        ArrayList<Incident> rawList = FileHelper.readList("incidents.bin");
        boolean updated = false;

        for (int i = 0; i < rawList.size(); i++) {
            Incident inc = rawList.get(i);
            if (inc.getIncidentId().equalsIgnoreCase(selected.getIncidentId())) {
                inc.setStatus(newStatus);
                inc.setManagerDecision(decision);
                inc.setManagerComments(comments);
                inc.setReviewedBy(managerId);
                inc.setReviewedAt(timeStr);
                updated = true;
                break;
            }
        }

        if (updated) {
            FileHelper.writeList("incidents.bin", rawList);

            // If investigation requested, notify responsible officer
            if (rbInvestigate.isSelected()) {
                ArrayList<Notification> notifs = FileHelper.readList("notifications.bin");
                String notifId = "NOTIF-" + System.currentTimeMillis() % 10000;
                String targetRole = "Safety Officer";
                if ("Machinery".equalsIgnoreCase(selected.getCategory())) {
                    targetRole = "Maintenance Technician";
                } else if ("Production".equalsIgnoreCase(selected.getCategory())) {
                    targetRole = "Production Supervisor";
                }
                String notifMsg = "Investigation requested on Incident " + selected.getIncidentId() + " (" + selected.getCategory() + "): " + comments;
                notifs.add(new Notification(notifId, targetRole, "All", notifMsg, timeStr, false));
                FileHelper.writeList("notifications.bin", notifs);
            }

            lblMessage.setText("Review saved successfully! Status updated to " + newStatus + ".");
            txtComments.clear();
            loadIncidents();
        }
    }

    @FXML
    public void handleBackToDashboard(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/group47/foodplant/plantmanager/PlantManagerDashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Plant Manager Dashboard");
            stage.setScene(new Scene(root, 950, 650));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
