package com.pranfoods.plant.controller;

import com.pranfoods.plant.model.User;
import com.pranfoods.plant.util.BinaryFileHelper;
import com.pranfoods.plant.util.SceneSwitcher;
import com.pranfoods.plant.util.Session;
import com.pranfoods.plant.util.ValidationHelper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.ArrayList;

/**
 * Controller for Process-1: Login.
 */
public class LoginController {

    @FXML
    private TextField txtUserId;
    @FXML
    private PasswordField pfPassword;
    @FXML
    private Label lblError;
    @FXML
    private Button btnLogin;

    private int failedAttempts = 0;
    private boolean locked = false;

    @FXML
    private void handleLogin(ActionEvent event) {
        lblError.setText("");

        if (locked) {
            SceneSwitcher.showAlert(Alert.AlertType.ERROR, "Account Locked",
                    "Too many failed login attempts (more than 5). Please restart the application.");
            return;
        }

        String userId = txtUserId.getText() == null ? "" : txtUserId.getText().trim();
        String password = pfPassword.getText() == null ? "" : pfPassword.getText();

        if (!ValidationHelper.isValidSixDigitId(userId)) {
            lblError.setText("ID must be exactly 6 digits");
            pfPassword.clear();
            return;
        }

        if (!ValidationHelper.isValidPassword(password)) {
            lblError.setText("Password must be 8-20 chars with uppercase, lowercase, and digit");
            pfPassword.clear();
            return;
        }

        ArrayList<User> users = BinaryFileHelper.readList("users.bin");
        User matchedUser = null;
        for (User u : users) {
            if (u.getUserId().equals(userId) && u.verifyPassword(password)) {
                matchedUser = u;
                break;
            }
        }

        if (matchedUser == null) {
            failedAttempts++;
            pfPassword.clear();
            if (failedAttempts > 5) {
                locked = true;
                btnLogin.setDisable(true);
                SceneSwitcher.showAlert(Alert.AlertType.ERROR, "Account Locked",
                        "Account locked after exceeding 5 failed login attempts.");
            } else {
                SceneSwitcher.showAlert(Alert.AlertType.ERROR, "Login Failed",
                        "Incorrect ID or Password (Attempt " + failedAttempts + " of 5)");
            }
            return;
        }

        String dashboardFxml = matchedUser.getDashboardFxml();
        if (dashboardFxml == null) {
            SceneSwitcher.showAlert(Alert.AlertType.INFORMATION, "Role Notice",
                    "Logged in as " + matchedUser.getRole() + ".\n"
                    + "This module implements User 7 (700001 / Maint123) and User 8 (800001 / Safety123).");
            pfPassword.clear();
            return;
        }

        Session.startSession(matchedUser);
        SceneSwitcher.switchScene(event, dashboardFxml,
                "Pran Foods - " + matchedUser.getRole() + " Dashboard");
    }
}
