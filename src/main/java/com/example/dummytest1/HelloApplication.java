package com.example.dummytest1;

import com.example.dummytest1.ashfak.common.SampleDataGenerator;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        SampleDataGenerator.initializeIfNeeded();
        FXMLLoader fxmlLoader = new FXMLLoader(
                HelloApplication.class.getResource("/com/example/dummytest1/ashfak/common/LoginView.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Pran Foods Operations - Login");
        stage.setScene(scene);
        stage.show();
    }
}
