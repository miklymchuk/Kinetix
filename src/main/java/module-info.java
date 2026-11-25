module com.mycompany.kinetix {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;

    opens com.mycompany.kinetix to javafx.fxml;
    opens com.mycompany.kinetix.Controller to javafx.fxml;

    exports com.mycompany.kinetix;
    exports com.mycompany.kinetix.Controller;
    exports com.mycompany.kinetix.Model;
}
