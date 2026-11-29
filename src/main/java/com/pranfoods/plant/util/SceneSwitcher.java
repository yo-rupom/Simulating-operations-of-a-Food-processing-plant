package com.pranfoods.plant.util;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

/**
 * Helper class for switching FXML scenes, showing standard Alert dialogs,
 * and handling Process-2 (Sign Out).
 */
public class SceneSwitcher {

    public static void switchScene(ActionEvent event, String fxmlFileName, String title) {
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        switchSceneOnStage(stage, fxmlFileName, title);
    }

    public static void switchSceneOnStage(Stage stage, String fxmlFileName, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    SceneSwitcher.class.getResource("/com/pranfoods/plant/fxml/" + fxmlFileName)
            );
            Parent root = loader.load();
            Scene scene = new Scene(root);
            stage.setTitle(title);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error",
                    "Could not load screen: " + fxmlFileName + "\n" + e.getMessage());
        }
    }

    public static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    public static boolean showYesNoConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setTitle(title);
        alert.setHeaderText(null);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.YES;
    }

    /**
     * Standard Process-2: SignOut workflow.
     */
    public static void handleSignOut(ActionEvent event) {
        boolean confirm = showYesNoConfirmation("Sign Out", "Do you want to sign out?");
        if (!confirm) {
            return;
        }
        if (Session.isUnsavedChanges()) {
            boolean confirmDiscard = showYesNoConfirmation("Unsaved Changes",
                    "Unsaved changes will be lost. Do you still want to sign out?");
            if (!confirmDiscard) {
                return;
            }
        }
        Session.clearSession();
        switchScene(event, "Login.fxml", "Pran Foods Plant Simulation - Login");
    }
}
