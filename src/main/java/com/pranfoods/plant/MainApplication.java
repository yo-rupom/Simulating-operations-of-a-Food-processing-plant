package com.pranfoods.plant;

import com.pranfoods.plant.util.DummyDataGenerator;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Main JavaFX Application entry point.
 */
public class MainApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        DummyDataGenerator.initializeIfEmpty();
        FXMLLoader fxmlLoader = new FXMLLoader(
                MainApplication.class.getResource("/com/pranfoods/plant/fxml/Login.fxml")
        );
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Pran Foods Plant Simulation - Login");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
