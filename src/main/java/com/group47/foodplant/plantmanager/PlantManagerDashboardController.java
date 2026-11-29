package com.group47.foodplant.plantmanager;
import com.group47.foodplant.auth.AuthenticationService;
import com.group47.foodplant.auth.SessionData;
import com.group47.foodplant.model.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.Optional;
public class PlantManagerDashboardController {
    @FXML
    private Label welcomeLabel;
    @FXML
    private Label sessionInfoLabel;
    private AuthenticationService authService = new AuthenticationService();
    @FXML
    public void initialize() {
        UserSession session = SessionData.getCurrentSession();
        if (session != null) {
            welcomeLabel.setText("Welcome, Plant Manager (ID: " + session.getUserId() + ")");
            sessionInfoLabel.setText("Active Session: " + session.getToken());
        } else {
            welcomeLabel.setText("Welcome, Plant Manager");
            sessionInfoLabel.setText("Session: Active");
        }
    }
    @FXML
    public void handleOpenPlantOverview(ActionEvent event) {
        navigateTo(event, "/com/group47/foodplant/plantmanager/PlantOverview.fxml", "Plant Overview Dashboard");
    }
    @FXML
    public void handleOpenSetTargets(ActionEvent event) {
        navigateTo(event, "/com/group47/foodplant/plantmanager/SetTargets.fxml", "Set Production Targets");
    }
    @FXML
    public void handleOpenApprovePlans(ActionEvent event) {
        navigateTo(event, "/com/group47/foodplant/plantmanager/ApprovePlans.fxml", "Approve Production Plans");
    }
    @FXML
    public void handleOpenProductionPerformance(ActionEvent event) {
        navigateTo(event, "/com/group47/foodplant/plantmanager/ProductionPerformance.fxml", "Production Performance Monitoring");
    }
    @FXML
    public void handleOpenPlantReports(ActionEvent event) {
        navigateTo(event, "/com/group47/foodplant/plantmanager/PlantReports.fxml", "Plant Reports & Summaries");
    }
    @FXML
    public void handleOpenMajorIncidents(ActionEvent event) {
        navigateTo(event, "/com/group47/foodplant/plantmanager/MajorIncidents.fxml", "Major Incidents Review");
    }
    @FXML
    public void handleOpenResourceRequests(ActionEvent event) {
        navigateTo(event, "/com/group47/foodplant/plantmanager/ResourceRequests.fxml", "Resource Requests & PO Approval");
    }
    @FXML
    public void handleOpenPlantEfficiency(ActionEvent event) {
        navigateTo(event, "/com/group47/foodplant/plantmanager/PlantEfficiency.fxml", "Plant Efficiency & Wastage Monitoring");
    }
    @FXML
    public void handleSignOut(ActionEvent event) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Sign Out Confirmation");
        confirmAlert.setHeaderText(null);
        confirmAlert.setContentText("Do you want to sign out?");
        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            authService.signOut(SessionData.getCurrentSession(), true);
            navigateTo(event, "/com/group47/foodplant/auth/LoginView.fxml", "PRAN Foods Plant Management System - Login");
        }
    }
    private void navigateTo(ActionEvent event, String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle(title);
            stage.setScene(new Scene(root, 950, 650));
            stage.show();
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Navigation Error");
            alert.setHeaderText("Unable to load screen");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
            e.printStackTrace();
        }
    }
}
