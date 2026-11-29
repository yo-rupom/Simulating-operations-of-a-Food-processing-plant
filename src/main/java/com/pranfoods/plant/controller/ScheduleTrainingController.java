package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.Employee;
import com.pranfoods.plant.model.Notification;
import com.pranfoods.plant.model.SelectableParticipant;
import com.pranfoods.plant.model.TrainingSession;
import com.pranfoods.plant.util.BinaryFileHelper;
import com.pranfoods.plant.util.SceneSwitcher;
import com.pranfoods.plant.util.Session;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * User 8, Goal 7: Schedule a safety training session with venue and participant clash checking.
 */
public class ScheduleTrainingController {

    @FXML private ComboBox<String> cmbTraining;
    @FXML private DatePicker dpDate;
    @FXML private ComboBox<String> cmbTimeSlot;
    @FXML private TextField txtVenue;
    @FXML private TextField txtSearchEmployee;

    @FXML private TableView<SelectableParticipant> tblParticipants;
    @FXML private TableColumn<SelectableParticipant, Boolean> colSelect;
    @FXML private TableColumn<SelectableParticipant, String> colEmpId;
    @FXML private TableColumn<SelectableParticipant, String> colEmpName;
    @FXML private TableColumn<SelectableParticipant, String> colEmpDept;

    @FXML private TableView<TrainingSession> tblTrainings;
    @FXML private TableColumn<TrainingSession, String> colTrId;
    @FXML private TableColumn<TrainingSession, String> colTrName;
    @FXML private TableColumn<TrainingSession, LocalDate> colTrDate;
    @FXML private TableColumn<TrainingSession, String> colTrSlot;
    @FXML private TableColumn<TrainingSession, String> colTrVenue;
    @FXML private TableColumn<TrainingSession, Integer> colTrCount;
    @FXML private TableColumn<TrainingSession, String> colTrStatus;

    @FXML private Label lblError;
    @FXML private Label lblSuccess;

    private ArrayList<SelectableParticipant> allParticipants = new ArrayList<SelectableParticipant>();
    private ArrayList<TrainingSession> allTrainings = new ArrayList<TrainingSession>();

    @FXML
    public void initialize() {
        cmbTraining.getItems().addAll(
                "Fire Safety", "First Aid", "Chemical Handling", "Machine Safety", "Food Hygiene"
        );
        cmbTimeSlot.getItems().addAll(
                "09:00 - 11:00", "10:00 - 12:00", "14:00 - 16:00", "16:00 - 18:00"
        );

        tblParticipants.setEditable(true);
        colSelect.setEditable(true);
        colSelect.setCellValueFactory(new PropertyValueFactory<SelectableParticipant, Boolean>("selected"));
        colSelect.setCellFactory(CheckBoxTableCell.forTableColumn(colSelect));
        colEmpId.setCellValueFactory(new PropertyValueFactory<SelectableParticipant, String>("userId"));
        colEmpName.setCellValueFactory(new PropertyValueFactory<SelectableParticipant, String>("name"));
        colEmpDept.setCellValueFactory(new PropertyValueFactory<SelectableParticipant, String>("department"));

        colTrId.setCellValueFactory(new PropertyValueFactory<TrainingSession, String>("trainingId"));
        colTrName.setCellValueFactory(new PropertyValueFactory<TrainingSession, String>("trainingName"));
        colTrDate.setCellValueFactory(new PropertyValueFactory<TrainingSession, LocalDate>("trainingDate"));
        colTrSlot.setCellValueFactory(new PropertyValueFactory<TrainingSession, String>("timeSlot"));
        colTrVenue.setCellValueFactory(new PropertyValueFactory<TrainingSession, String>("venue"));
        colTrCount.setCellValueFactory(new PropertyValueFactory<TrainingSession, Integer>("participantCount"));
        colTrStatus.setCellValueFactory(new PropertyValueFactory<TrainingSession, String>("status"));

        loadParticipants();
        loadTrainings();
    }

    private void loadParticipants() {
        allParticipants.clear();
        ArrayList<Employee> employees = BinaryFileHelper.readList("employees.bin");
        for (Employee e : employees) {
            if (e.isActive()) {
                allParticipants.add(new SelectableParticipant(e.getUserId(), e.getName(), e.getDepartment()));
            }
        }
        tblParticipants.setItems(FXCollections.observableArrayList(allParticipants));
    }

    private void loadTrainings() {
        allTrainings = BinaryFileHelper.readList("training_schedule.bin");
        tblTrainings.setItems(FXCollections.observableArrayList(allTrainings));
    }

    @FXML
    private void handleSearchEmployee(ActionEvent event) {
        String key = txtSearchEmployee.getText() == null ? "" : txtSearchEmployee.getText().trim().toLowerCase();
        ArrayList<SelectableParticipant> filtered = new ArrayList<SelectableParticipant>();
        for (SelectableParticipant sp : allParticipants) {
            if (key.isEmpty()
                    || sp.getUserId().toLowerCase().contains(key)
                    || sp.getName().toLowerCase().contains(key)
                    || sp.getDepartment().toLowerCase().contains(key)) {
                filtered.add(sp);
            }
        }
        tblParticipants.setItems(FXCollections.observableArrayList(filtered));
    }

    @FXML
    private void handleSchedule(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");

        String trainingName = cmbTraining.getValue();
        LocalDate date = dpDate.getValue();
        String slot = cmbTimeSlot.getValue();
        String venue = txtVenue.getText() == null ? "" : txtVenue.getText().trim();

        if (trainingName == null || date == null || slot == null || venue.isEmpty()) {
            lblError.setText("Please fill in training name, date, time slot, and venue.");
            return;
        }
        if (date.isBefore(LocalDate.now())) {
            lblError.setText("Training date cannot be in the past.");
            return;
        }

        ArrayList<String> selectedIds = new ArrayList<String>();
        for (SelectableParticipant sp : allParticipants) {
            if (sp.isSelected()) {
                selectedIds.add(sp.getUserId());
            }
        }
        if (selectedIds.isEmpty() || selectedIds.size() > 30) {
            lblError.setText("Select at least 1 and at most 30 participants.");
            return;
        }

        allTrainings = BinaryFileHelper.readList("training_schedule.bin");
        for (TrainingSession ts : allTrainings) {
            if (!"Scheduled".equals(ts.getStatus())) {
                continue;
            }
            if (date.equals(ts.getTrainingDate()) && slot.equals(ts.getTimeSlot())) {
                if (ts.getVenue().equalsIgnoreCase(venue)) {
                    lblError.setText("Venue is booked at this date and time slot.");
                    return;
                }
                ArrayList<String> clashes = new ArrayList<String>();
                for (String pId : selectedIds) {
                    if (ts.getParticipantIds() != null && ts.getParticipantIds().contains(pId)) {
                        clashes.add(pId);
                    }
                }
                if (!clashes.isEmpty()) {
                    lblError.setText("Participant clash with " + ts.getTrainingId() + ": " + clashes.toString());
                    return;
                }
            }
        }

        String trId = BinaryFileHelper.generateId("TR", allTrainings.size() + 1);
        String creator = Session.getCurrentUser() != null ? Session.getCurrentUser().getUserId() : "800001";
        TrainingSession session = new TrainingSession(
                trId, trainingName, date, slot, venue, selectedIds, "Scheduled", creator
        );

        if (!BinaryFileHelper.appendObject("training_schedule.bin", session)) {
            lblError.setText("Failed to save training schedule.");
            return;
        }

        ArrayList<Notification> notifs = BinaryFileHelper.readList("notifications.bin");
        int nextN = notifs.size() + 1;
        for (String pId : selectedIds) {
            BinaryFileHelper.appendObject("notifications.bin", new Notification(
                    BinaryFileHelper.generateId("NT", nextN++), "Employee", pId,
                    "Safety Training Scheduled",
                    trainingName + " on " + date + " (" + slot + ") at " + venue, trId
            ));
        }

        lblSuccess.setText("Training scheduled successfully. ID: " + trId);
        clearSelections();
        loadTrainings();
    }

    @FXML
    private void handleCancelTraining(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");

        TrainingSession selected = tblTrainings.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblError.setText("Please select a training session to cancel.");
            return;
        }
        if (!"Scheduled".equals(selected.getStatus())) {
            lblError.setText("Only Scheduled trainings can be cancelled.");
            return;
        }
        if (selected.getTrainingDate() != null && !selected.getTrainingDate().isAfter(LocalDate.now())) {
            lblError.setText("Cannot cancel a training that has already started or passed.");
            return;
        }

        boolean confirm = SceneSwitcher.showYesNoConfirmation("Cancel Training",
                "Cancel training " + selected.getTrainingId() + " (" + selected.getTrainingName() + ")?");
        if (!confirm) {
            return;
        }

        for (TrainingSession ts : allTrainings) {
            if (ts.getTrainingId().equals(selected.getTrainingId())) {
                ts.setStatus("Cancelled");
                break;
            }
        }
        BinaryFileHelper.writeList("training_schedule.bin", allTrainings);

        if (selected.getParticipantIds() != null) {
            ArrayList<Notification> notifs = BinaryFileHelper.readList("notifications.bin");
            int nextN = notifs.size() + 1;
            for (String pId : selected.getParticipantIds()) {
                BinaryFileHelper.appendObject("notifications.bin", new Notification(
                        BinaryFileHelper.generateId("NT", nextN++), "Employee", pId,
                        "Safety Training Cancelled",
                        selected.getTrainingName() + " scheduled for " + selected.getTrainingDate() + " was cancelled.",
                        selected.getTrainingId()
                ));
            }
        }

        lblSuccess.setText("Training " + selected.getTrainingId() + " cancelled.");
        loadTrainings();
    }

    private void clearSelections() {
        cmbTraining.setValue(null);
        dpDate.setValue(null);
        cmbTimeSlot.setValue(null);
        txtVenue.clear();
        for (SelectableParticipant sp : allParticipants) {
            sp.setSelected(false);
        }
        tblParticipants.refresh();
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event, "SafetyDashboard.fxml", "Pran Foods - Safety Officer Dashboard");
    }
}
