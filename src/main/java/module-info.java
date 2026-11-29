module com.pranfoods.plant {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.pranfoods.plant to javafx.fxml;
    opens com.pranfoods.plant.controller to javafx.fxml;
    opens com.pranfoods.plant.model to javafx.base;

    exports com.pranfoods.plant;
    exports com.pranfoods.plant.controller;
    exports com.pranfoods.plant.model;
    exports com.pranfoods.plant.util;
}
