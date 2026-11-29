package com.group47.foodplant.qualitycontrol;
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
public class QualityControlDashboardController {
    @FXML
    private Label welcomeLabel;
    @FXML
    private Label sessionInfoLabel;
    private AuthenticationService authService = new AuthenticationService();
    @FXML
    public void initialize() {
        UserSession session = SessionData.getCurrentSession();
        if (session != null) {
            welcomeLabel.setText("Welcome, QC Officer (ID: " + session.getUserId() + ")");
            sessionInfoLabel.setText("Active Session: " + session.getToken());
        } else {
            welcomeLabel.setText("Welcome, Quality Control Officer");
            sessionInfoLabel.setText("Session: Active");
        }
    }
    @FXML
    public void handleOpenInspectIncoming(ActionEvent event) {
        navigateTo(event, "/com/group47/foodplant/qualitycontrol/InspectIncoming.fxml", "Inspect Incoming Raw Materials");
    }
    @FXML
    public void handleOpenRecordMaterialTest(ActionEvent event) {
        navigateTo(event, "/com/group47/foodplant/qualitycontrol/RecordMaterialTest.fxml", "Record Raw-Material Test Results");
    }
    @FXML
    public void handleOpenInspectBatches(ActionEvent event) {
        navigateTo(event, "/com/group47/foodplant/qualitycontrol/InspectBatches.fxml", "Inspect Production Batches");
    }
    @FXML
    public void handleOpenPerformQualityTests(ActionEvent event) {
        navigateTo(event, "/com/group47/foodplant/qualitycontrol/PerformQualityTests.fxml", "Perform Quality Tests on Batch");
    }
    @FXML
    public void handleOpenApproveBatches(ActionEvent event) {
        navigateTo(event, "/com/group47/foodplant/qualitycontrol/ApproveBatches.fxml", "Approve Production Batches");
    }
    @FXML
    public void handleOpenRejectBatches(ActionEvent event) {
        navigateTo(event, "/com/group47/foodplant/qualitycontrol/RejectBatches.fxml", "Reject Production Batches");
    }
    @FXML
    public void handleOpenRequestReprocessing(ActionEvent event) {
        navigateTo(event, "/com/group47/foodplant/qualitycontrol/RequestReprocessing.fxml", "Request Reprocessing of Failed Batches");
    }
    @FXML
    public void handleOpenQualityRecords(ActionEvent event) {
        navigateTo(event, "/com/group47/foodplant/qualitycontrol/QualityRecords.fxml", "Maintain Quality Records & History");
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
