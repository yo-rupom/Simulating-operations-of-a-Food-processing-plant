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

    opens com.example.dummytest1 to javafx.fxml, javafx.base;
    opens com.example.dummytest1.ashfak.common to javafx.fxml, javafx.base;
    opens com.example.dummytest1.ashfak.supplychain to javafx.fxml, javafx.base;
    opens com.example.dummytest1.ashfak.hr to javafx.fxml, javafx.base;

    exports com.example.dummytest1;
    exports com.example.dummytest1.ashfak.common;
    exports com.example.dummytest1.ashfak.supplychain;
    exports com.example.dummytest1.ashfak.hr;
}
