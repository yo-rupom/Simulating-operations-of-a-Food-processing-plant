package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.Machine;
import com.pranfoods.plant.model.MaintenanceSchedule;
import com.pranfoods.plant.model.ProductionSchedule;
import com.pranfoods.plant.util.BinaryFileHelper;
import com.pranfoods.plant.util.SceneSwitcher;
import com.pranfoods.plant.util.Session;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * User 7, Goal 6: Schedule preventive maintenance, inspection, or calibration.
 */
public class ScheduleMaintenanceController {

    @FXML private ComboBox<Machine> cmbMachine;
    @FXML private RadioButton rbPreventive;
    @FXML private RadioButton rbInspection;
    @FXML private RadioButton rbCalibration;
    @FXML private ToggleGroup tgType;
    @FXML private DatePicker dpDate;
    @FXML private ComboBox<String> cmbTimeSlot;
    @FXML private TextArea taNotes;
    @FXML private CheckBox chkShowCancelled;

    @FXML private TableView<MaintenanceSchedule> tblSchedules;
    @FXML private TableColumn<MaintenanceSchedule, String> colSchedId;
    @FXML private TableColumn<MaintenanceSchedule, String> colMachine;
    @FXML private TableColumn<MaintenanceSchedule, String> colType;
    @FXML private TableColumn<MaintenanceSchedule, LocalDate> colDate;
    @FXML private TableColumn<MaintenanceSchedule, String> colSlot;
    @FXML private TableColumn<MaintenanceSchedule, String> colStatus;

    @FXML private Label lblError;
    @FXML private Label lblSuccess;

    private final String[] TIME_SLOTS = {
            "09:00 - 11:00", "11:00 - 13:00", "14:00 - 16:00", "16:00 - 18:00"
    };

    private ArrayList<MaintenanceSchedule> allSchedules = new ArrayList<MaintenanceSchedule>();
    private ArrayList<Machine> allMachines = new ArrayList<Machine>();

    @FXML
    public void initialize() {
        colSchedId.setCellValueFactory(new PropertyValueFactory<MaintenanceSchedule, String>("scheduleId"));
        colMachine.setCellValueFactory(new PropertyValueFactory<MaintenanceSchedule, String>("machineNameDisplay"));
        colType.setCellValueFactory(new PropertyValueFactory<MaintenanceSchedule, String>("maintenanceType"));
        colDate.setCellValueFactory(new PropertyValueFactory<MaintenanceSchedule, LocalDate>("scheduleDate"));
        colSlot.setCellValueFactory(new PropertyValueFactory<MaintenanceSchedule, String>("timeSlot"));
        colStatus.setCellValueFactory(new PropertyValueFactory<MaintenanceSchedule, String>("status"));

        cmbTimeSlot.getItems().addAll(TIME_SLOTS);
        loadMachines();
        loadSchedules();
    }

    private void loadMachines() {
        allMachines = BinaryFileHelper.readList("machines.bin");
        cmbMachine.getItems().clear();
        cmbMachine.getItems().addAll(allMachines);
    }

    private void loadSchedules() {
        allSchedules = BinaryFileHelper.readList("maintenance_schedule.bin");
        boolean showCancelled = chkShowCancelled.isSelected();
        ArrayList<MaintenanceSchedule> visible = new ArrayList<MaintenanceSchedule>();

        for (MaintenanceSchedule ms : allSchedules) {
            for (Machine m : allMachines) {
                if (m.getMachineId().equals(ms.getMachineId())) {
                    ms.setMachineNameDisplay(m.getMachineId() + " - " + m.getName());
                    break;
                }
            }
            if (!showCancelled && "Cancelled".equals(ms.getStatus())) {
                continue;
            }
            visible.add(ms);
        }
        tblSchedules.setItems(FXCollections.observableArrayList(visible));
    }

    @FXML
    private void handleFilterCancelled(ActionEvent event) {
        loadSchedules();
    }

    @FXML
    private void handleSchedule(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");

        Machine machine = cmbMachine.getValue();
        if (machine == null) {
            lblError.setText("Please select a machine.");
            return;
        }
        if (tgType.getSelectedToggle() == null) {
            lblError.setText("Please select a maintenance type.");
            return;
        }
        String type = ((RadioButton) tgType.getSelectedToggle()).getText();

        LocalDate date = dpDate.getValue();
        LocalDate today = LocalDate.now();
        if (date == null) {
            lblError.setText("Please select a valid date.");
            return;
        }
        if (date.isBefore(today)) {
            lblError.setText("Schedule date cannot be in the past.");
            return;
        }
        if (date.isAfter(today.plusMonths(12))) {
            lblError.setText("Schedule date must be within the next 12 months.");
            return;
        }

        String slot = cmbTimeSlot.getValue();
        if (slot == null) {
            lblError.setText("Please select a time slot.");
            return;
        }

        String notes = taNotes.getText() == null ? "" : taNotes.getText().trim();
        if (notes.length() > 150) {
            lblError.setText("Notes cannot exceed 150 characters.");
            return;
        }

        ArrayList<ProductionSchedule> prodSchedules = BinaryFileHelper.readList("production_schedule.bin");
        if (hasConflict(machine, date, slot, prodSchedules)) {
            String nextSlot = findNextAvailableSlot(machine, date, prodSchedules);
            lblError.setText("Machine is busy at this time. Suggested next available slot: " + nextSlot);
            return;
        }

        String schedId = BinaryFileHelper.generateId("MS", allSchedules.size() + 1);
        String creator = Session.getCurrentUser() != null ? Session.getCurrentUser().getUserId() : "700001";
        MaintenanceSchedule newSched = new MaintenanceSchedule(
                schedId, machine.getMachineId(), type, date, slot, notes, "Scheduled", creator
        );

        if (!BinaryFileHelper.appendObject("maintenance_schedule.bin", newSched)) {
            lblError.setText("Failed to save maintenance schedule.");
            return;
        }

        for (Machine m : allMachines) {
            if (m.getMachineId().equals(machine.getMachineId())) {
                m.setPreviousDueDate(m.getNextMaintenanceDueDate());
                m.setNextMaintenanceDueDate(date);
                break;
            }
        }
        BinaryFileHelper.writeList("machines.bin", allMachines);

        lblSuccess.setText("Maintenance scheduled successfully (" + schedId + ")");
        clearForm();
        loadMachines();
        loadSchedules();
    }

    private boolean hasConflict(Machine machine, LocalDate date, String slot, ArrayList<ProductionSchedule> prodList) {
        for (MaintenanceSchedule ms : allSchedules) {
            if ("Scheduled".equals(ms.getStatus())
                    && ms.getMachineId().equals(machine.getMachineId())
                    && date.equals(ms.getScheduleDate())
                    && slot.equals(ms.getTimeSlot())) {
                return true;
            }
        }
        for (ProductionSchedule ps : prodList) {
            if (!"Cancelled".equals(ps.getStatus())
                    && ps.getProductionLine().equals(machine.getProductionLine())
                    && date.equals(ps.getScheduleDate())
                    && slot.equals(ps.getTimeSlot())) {
                return true;
            }
        }
        return false;
    }

    private String findNextAvailableSlot(Machine machine, LocalDate startDate, ArrayList<ProductionSchedule> prodList) {
        for (int dayOffset = 0; dayOffset <= 7; dayOffset++) {
            LocalDate checkDate = startDate.plusDays(dayOffset);
            for (String s : TIME_SLOTS) {
                if (!hasConflict(machine, checkDate, s, prodList)) {
                    return checkDate + " (" + s + ")";
                }
            }
        }
        return startDate.plusDays(8) + " (09:00 - 11:00)";
    }

    @FXML
    private void handleCancelSchedule(ActionEvent event) {
        lblError.setText("");
        lblSuccess.setText("");

        MaintenanceSchedule selected = tblSchedules.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblError.setText("Please select a schedule row to cancel.");
            return;
        }
        if (!"Scheduled".equals(selected.getStatus())) {
            lblError.setText("Only Scheduled entries can be cancelled.");
            return;
        }
        if (selected.getScheduleDate() != null && selected.getScheduleDate().isBefore(LocalDate.now())) {
            lblError.setText("Past schedules cannot be cancelled.");
            return;
        }

        boolean confirm = SceneSwitcher.showYesNoConfirmation("Cancel Schedule",
                "Cancel this maintenance schedule (" + selected.getScheduleId() + ")?");
        if (!confirm) {
            return;
        }

        for (MaintenanceSchedule ms : allSchedules) {
            if (ms.getScheduleId().equals(selected.getScheduleId())) {
                ms.setStatus("Cancelled");
                break;
            }
        }
        BinaryFileHelper.writeList("maintenance_schedule.bin", allSchedules);

        for (Machine m : allMachines) {
            if (m.getMachineId().equals(selected.getMachineId()) && m.getPreviousDueDate() != null) {
                m.setNextMaintenanceDueDate(m.getPreviousDueDate());
                break;
            }
        }
        BinaryFileHelper.writeList("machines.bin", allMachines);

        lblSuccess.setText("Schedule " + selected.getScheduleId() + " cancelled.");
        loadSchedules();
    }

    private void clearForm() {
        cmbMachine.setValue(null);
        if (tgType.getSelectedToggle() != null) {
            tgType.getSelectedToggle().setSelected(false);
        }
        dpDate.setValue(null);
        cmbTimeSlot.setValue(null);
        taNotes.clear();
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event, "MaintenanceDashboard.fxml", "Pran Foods - Maintenance Technician Dashboard");
    }
}
