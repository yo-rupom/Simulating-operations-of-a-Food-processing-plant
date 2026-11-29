package com.group47.foodplant.auth;

import com.group47.foodplant.model.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * LoginController implementing Shared Authentication Process-1.
 * Standard event handler without lambdas.
 */
public class LoginController {

    @FXML
    private TextField userIdField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    private AuthenticationService authService = new AuthenticationService();

    @FXML
    public void initialize() {
        if (errorLabel != null) {
            errorLabel.setText("");
        }
    }

    /**
     * Event-1 to Event-7: Handles login submission, validation, authentication, and routing.
     */
    @FXML
    public void handleLogin(ActionEvent event) {
        String userId = userIdField.getText() != null ? userIdField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText() : "";

        // Event-2: Format validation
        // 1. User ID must be exactly a 6-digit number
        if (!isValidUserId(userId)) {
            errorLabel.setText("User ID must be exactly a 6-digit number.");
            passwordField.clear();
            return;
        }

        // 2. Password: 8 to 20 characters long with at least one uppercase, one lowercase, one digit
        if (!isValidPassword(password)) {
            errorLabel.setText("Password must be 8-20 characters with uppercase, lowercase, and digit.");
            passwordField.clear();
            return;
        }

        // Event-4: Main Flow - read users.bin and verify credentials
        UserSession session = authService.login(userId, password);

        // Event-5: Alternative Flow - credential verification fails
        if (session == null) {
            errorLabel.setText("Incorrect ID or Password");
            passwordField.clear();
            return;
        }

        // Event-6 & 7: Successful login -> route to user's dashboard scene
        errorLabel.setText("");
        routeToDashboard(event, session.getRole());
    }

    private boolean isValidUserId(String id) {
        if (id == null || id.length() != 6) {
            return false;
        }
        for (int i = 0; i < id.length(); i++) {
            if (!Character.isDigit(id.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private boolean isValidPassword(String pass) {
        if (pass == null || pass.length() < 8 || pass.length() > 20) {
            return false;
        }
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;

        for (int i = 0; i < pass.length(); i++) {
            char c = pass.charAt(i);
            if (Character.isUpperCase(c)) hasUpper = true;
            if (Character.isLowerCase(c)) hasLower = true;
            if (Character.isDigit(c)) hasDigit = true;
        }
        return hasUpper && hasLower && hasDigit;
    }

    private void routeToDashboard(ActionEvent event, String role) {
        String fxmlPath = "";
        String title = "";

        if ("Plant Manager".equalsIgnoreCase(role)) {
            fxmlPath = "/com/group47/foodplant/plantmanager/PlantManagerDashboard.fxml";
            title = "Plant Manager Dashboard";
        } else if ("Quality Control Officer".equalsIgnoreCase(role)) {
            fxmlPath = "/com/group47/foodplant/qualitycontrol/QualityControlDashboard.fxml";
            title = "Quality Control Officer Dashboard";
        } else {
            // For other teammates' roles, display a friendly placeholder message
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Role Assigned to Teammate");
            alert.setHeaderText("Logged in as: " + role);
            alert.setContentText("This dashboard belongs to another teammate's CRA scope. Logging back out.");
            alert.showAndWait();
            SessionData.clearSession();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle(title);
            stage.setScene(new Scene(root, 950, 650));
            stage.show();
        } catch (IOException e) {
            errorLabel.setText("Failed to load dashboard scene: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
