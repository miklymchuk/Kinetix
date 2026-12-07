package com.mycompany.kinetix;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Base class for every page of the app. It holds the code that every page
 * needs (changing to another page), so that code is written once and
 * inherited, not copy-pasted into each controller.
 */
public abstract class PageController {

    /**
     * switches the scene of the stage
     *
     * @param fxml the FXML file of the page to show
     * @param nodeOnThisPage any node of the current page, used to find the stage
     */
    protected void switchScene(String fxml, Node nodeOnThisPage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Stage stage = (Stage) nodeOnThisPage.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
