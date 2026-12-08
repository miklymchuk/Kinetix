package com.mycompany.kinetix.controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
/**
 * Controller for the page where the user chooses a 1D motion simulation
 *
 * @author Daniel Savulescu
 */
public class LinearMotionSelectionController extends PageController implements Initializable {

    //FXML elements
    @FXML
    private BorderPane root;
    @FXML
    private Label oneDimKinematicsLbl;
    @FXML
    private Button returnBtn;
    @FXML
    private HBox simulationButtonHBox;
    @FXML
    private Button carAnimationBtn;
    @FXML
    private Button freeFallBtn;
    
    /**
     * goes back to the select page
     *
     * @param event the click on the return button
     */
    @FXML
    void returnButtonPressed(ActionEvent event) {
        switchScene("SelectPageView.fxml", returnBtn);
    }
    
    /**
     * opens the car animation page
     *
     * @param event the click on the car animation button
     */
    @FXML
    void carAnimationBtnPressed(ActionEvent event) {
        switchScene("CarAnimation.fxml", returnBtn);
    }

    /**
     * opens the free fall page
     *
     * @param event the click on the free fall button
     */
    @FXML
    void freeFallButtonPressed(ActionEvent event) {
        switchScene("FreeFallView.fxml", returnBtn);
    }

    /**
     * does nothing, there is nothing to set up on this page
     *
     * @param url the location used to resolve relative paths
     * @param rb the resources used to localize the root object
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }
}
