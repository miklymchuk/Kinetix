package com.mycompany.kinetix;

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
 * FXML Controller class
 *
 * @author Michael Klymchuk
 */
public class LinearMotionSelectionController extends PageController implements Initializable {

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
    
    @FXML
    void returnButtonPressed(ActionEvent event) {
        switchScene("selectpage.fxml", returnBtn);
    }
    
    @FXML
    void carAnimationBtnPressed(ActionEvent event) {
        switchScene("CarAnimation.fxml", returnBtn);
    }

    @FXML
    void freeFallButtonPressed(ActionEvent event) {
        switchScene("freeFall.fxml", returnBtn);
    }
    
    
    /**
     *
     * @param url
     * @param rb
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
    }    
}
