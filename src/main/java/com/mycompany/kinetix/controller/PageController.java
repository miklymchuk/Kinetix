package com.mycompany.kinetix.controller;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * The base class of every page, it holds the code every page needs so it does
 * not get copied into each controller
 * 
 * @author Daniel Savulescu
 */
public abstract class PageController {

    /**
     * switches the scene of the stage
     *
     * @param fxml the fxml file of the page to show
     * @param nodeOnThisPage any node of the current page, used to find the stage
     */
    protected void switchScene(String fxml, Node nodeOnThisPage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/mycompany/kinetix/" + fxml));
            Stage stage = (Stage) nodeOnThisPage.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
