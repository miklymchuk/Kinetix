package com.mycompany.kinetix.controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;

/**
 * Controller for the main menu, where the user starts the app or exits it
 *
 * @author Daniel Savulescu
 */
public class MainMenuController extends PageController implements Initializable {
    
    //FXML elements
    @FXML
    private Button startBtn;
    @FXML
    private Button exitBtn;

    /**
     * sets what the start and exit buttons do
     *
     * @param url the location used to resolve relative paths
     * @param rb the resources used to localize the root object
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        //Start goes to the select page, exit closes the app
        startBtn.setOnAction(event -> switchScene("SelectPageView.fxml", startBtn));
        exitBtn.setOnAction(event-> Platform.exit());
    }
}
