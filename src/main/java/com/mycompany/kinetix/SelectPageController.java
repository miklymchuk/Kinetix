package com.mycompany.kinetix;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class SelectPageController extends PageController {

    @FXML
    private Button linMomentumButton;

    @FXML
    private Button projectileMotionButton;

    @FXML
    private Button rotDynamicsButton;

    @FXML
    private Button straightLineMotionButton;
    
    @FXML
    private Button returnButton;
    
    @FXML
    void linMomentumButtonPressed(ActionEvent event) {
        switchScene("linearMomentum.fxml", returnButton);
    }

    @FXML
    void linearMotionButtonPressed(ActionEvent event) {
        switchScene("linearMotionSelection.fxml", returnButton);
    }

    @FXML
    void projectileMotionButtonPressed(ActionEvent event) {
        switchScene("TwoDKinematics.fxml", returnButton);
    }

    @FXML
    void rotDynamicsButtonPressed(ActionEvent event) {
         switchScene("RotDynamicsAnimation.fxml", returnButton);
    }
    
    @FXML
    public void returnButtonPressed(ActionEvent event) {
        switchScene("MainMenu.fxml", returnButton);
    }
    
}
