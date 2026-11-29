package com.example.dummytest1.ashfak.hr;

import com.example.dummytest1.ashfak.common.FileHelper;
import com.example.dummytest1.ashfak.common.SceneSwitcher;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.ArrayList;

/**
 * Controller for Goal 6: Department Overview.
 * Read-only view of departments.bin showing each department's
 * capacity, minimum staffing per shift, and allowed designations.
 */
public class DepartmentController {

    @FXML private TableView<Department> tblDepts;
    @FXML private TableColumn<Department, String> colId;
    @FXML private TableColumn<Department, String> colName;
    @FXML private TableColumn<Department, Integer> colCapacity;
    @FXML private TableColumn<Department, Integer> colMinMorning;
    @FXML private TableColumn<Department, Integer> colMinEvening;
    @FXML private TableColumn<Department, Integer> colMinNight;
    @FXML private TableColumn<Department, String> colHeadId;
    @FXML private TableColumn<Department, String> colDesig;
    @FXML private Label lblCount;
    @FXML private Label lblTotalCap;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<Department, String>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<Department, String>("name"));
        colCapacity.setCellValueFactory(new PropertyValueFactory<Department, Integer>("capacity"));
        colMinMorning.setCellValueFactory(new PropertyValueFactory<Department, Integer>("minMorning"));
        colMinEvening.setCellValueFactory(new PropertyValueFactory<Department, Integer>("minEvening"));
        colMinNight.setCellValueFactory(new PropertyValueFactory<Department, Integer>("minNight"));
        colHeadId.setCellValueFactory(new PropertyValueFactory<Department, String>("departmentHeadId"));
        colDesig.setCellValueFactory(new PropertyValueFactory<Department, String>("allowedDesignations"));

        ArrayList<Department> departments = FileHelper.readList("departments.bin");

        int totalCap = 0;
        for (int i = 0; i < departments.size(); i++) {
            tblDepts.getItems().add(departments.get(i));
            totalCap = totalCap + departments.get(i).getCapacity();
        }
        lblCount.setText("Total Departments: " + departments.size());
        lblTotalCap.setText("  Total Capacity: " + totalCap + " employees");
    }

    @FXML
    public void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene(event,
                "/com/example/dummytest1/ashfak/hr/HrDashboard.fxml",
                "HR Officer Dashboard");
    }
}
