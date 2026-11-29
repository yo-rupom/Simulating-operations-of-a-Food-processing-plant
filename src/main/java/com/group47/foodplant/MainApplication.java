package com.group47.foodplant;
import com.group47.foodplant.util.GenerateSampleData;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
public class MainApplication extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        GenerateSampleData.generateIfMissing();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/group47/foodplant/auth/LoginView.fxml"));
        Parent root = loader.load();
        primaryStage.setTitle("PRAN Foods Plant Management System - Login");
        primaryStage.setScene(new Scene(root, 750, 550));
        primaryStage.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}
