package com.example.dummytest1.ashfak.common;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.ArrayList;

/**
 * Controller for Process-1 (Login). Validates ID & password formats,
 * checks users.bin, and opens the dashboard for the user's role.
 */
public class LoginController {

    @FXML
    private TextField txtUserId;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblError;

    @FXML
    public void initialize() {
        lblError.setText("");
    }

    @FXML
    public void handleFillUser5(ActionEvent event) {
        txtUserId.setText("100005");
        txtPassword.setText("Pass1234");
        lblError.setText("");
    }

    @FXML
    public void handleFillUser6(ActionEvent event) {
        txtUserId.setText("100006");
        txtPassword.setText("Pass1234");
        lblError.setText("");
    }

    @FXML
    public void handleLogin(ActionEvent event) {
        String id = txtUserId.getText().trim();
        String password = txtPassword.getText();

        if (!isValidUserId(id)) {
            lblError.setText("ID must be 6 digits.");
            txtPassword.clear();
            return;
        }
        if (!isValidPassword(password)) {
            lblError.setText("Password must be 8 to 20 characters with uppercase, lowercase, and a digit.");
            txtPassword.clear();
            return;
        }

        ArrayList<UserAccount> users = FileHelper.readList("users.bin");
        UserAccount matched = null;
        for (int i = 0; i < users.size(); i++) {
            UserAccount acc = users.get(i);
            if (acc.getUserId().equals(id)) {
                matched = acc;
                break;
            }
        }

        if (matched == null) {
            SceneSwitcher.showAlert(Alert.AlertType.ERROR, "Login Failed", "Incorrect ID or Password.");
            txtPassword.clear();
            return;
        }

        if (!"Active".equalsIgnoreCase(matched.getStatus())) {
            SceneSwitcher.showAlert(Alert.AlertType.WARNING, "Account Inactive", "This user account is inactive or locked.");
            txtPassword.clear();
            return;
        }

        if (!matched.getPassword().equals(password)) {
            matched.setFailedLoginCount(matched.getFailedLoginCount() + 1);
            if (matched.getFailedLoginCount() > 5) {
                matched.setStatus("Locked");
            }
            FileHelper.writeList("users.bin", users);
            SceneSwitcher.showAlert(Alert.AlertType.ERROR, "Login Failed", "Incorrect ID or Password.");
            txtPassword.clear();
            return;
        }

        matched.setFailedLoginCount(0);
        FileHelper.writeList("users.bin", users);
        UserSession.login(matched);

        String role = matched.getRole();
        if ("Supply Chain & Inventory Officer".equalsIgnoreCase(role)) {
            SceneSwitcher.switchScene(event,
                    "/com/example/dummytest1/ashfak/supplychain/SupplyChainDashboard.fxml",
                    "Supply Chain & Inventory Dashboard");
        } else if ("HR Officer".equalsIgnoreCase(role)) {
            SceneSwitcher.switchScene(event,
                    "/com/example/dummytest1/ashfak/hr/HrDashboard.fxml",
                    "HR Officer Dashboard");
        } else {
            SceneSwitcher.showAlert(Alert.AlertType.INFORMATION, "Login Succeeded",
                    "Logged in as " + role + ". Only User 5 (Supply Chain) and User 6 (HR Officer) dashboards are implemented in this module.");
        }
    }

    public static boolean isValidUserId(String id) {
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

    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 20) {
            return false;
        }
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            if (Character.isUpperCase(ch)) {
                hasUpper = true;
            } else if (Character.isLowerCase(ch)) {
                hasLower = true;
            } else if (Character.isDigit(ch)) {
                hasDigit = true;
            }
        }
        return hasUpper && hasLower && hasDigit;
    }
}
