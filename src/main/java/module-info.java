module com.example.dummytest1 {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.dummytest1 to javafx.fxml, javafx.base;
    opens com.example.dummytest1.ashfak.common to javafx.fxml, javafx.base;
    opens com.example.dummytest1.ashfak.supplychain to javafx.fxml, javafx.base;
    opens com.example.dummytest1.ashfak.hr to javafx.fxml, javafx.base;

    exports com.example.dummytest1;
    exports com.example.dummytest1.ashfak.common;
    exports com.example.dummytest1.ashfak.supplychain;
    exports com.example.dummytest1.ashfak.hr;
}
