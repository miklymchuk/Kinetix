module com.mycompany.kinetix {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;
    requires javafx.media;

    opens com.mycompany.kinetix to javafx.fxml;
    opens com.mycompany.kinetix.controller to javafx.fxml;
    exports com.mycompany.kinetix;
    exports com.mycompany.kinetix.controller;
    exports com.mycompany.kinetix.model;
}
