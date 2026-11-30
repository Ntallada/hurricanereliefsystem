module com.gpprelief {
    requires javafx.controls;
    requires javafx.fxml;
    requires json.simple;
    requires java.net.http;
    requires junit;
    //requires com.fasterxml.jackson.databind;
    //requires javafx.web;

    opens com.controllers to javafx.fxml;
    opens com.gpprelief to javafx.fxml, javafx.graphics;
    exports com.gpprelief;

    opens com.model to javafx.fxml;
    exports com.model;
}

