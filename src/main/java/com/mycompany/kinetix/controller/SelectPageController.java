package com.mycompany.kinetix.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

/**
 * Controller for the page where the user chooses which topic to open
 * 
 * @author Paul Djeudo
 */
public class SelectPageController extends PageController {

    //FXML elements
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
    
    /**
     * opens the linear momentum page
     *
     * @param event the click on the linear momentum button
     */
    @FXML
    void linMomentumButtonPressed(ActionEvent event) {
        switchScene("LinearMomentumView.fxml", returnButton);
    }

    /**
     * opens the page where the user chooses a 1D motion simulation
     *
     * @param event the click on the straight line motion button
     */
    @FXML
    void linearMotionButtonPressed(ActionEvent event) {
        switchScene("LinearMotionSelectionView.fxml", returnButton);
    }

    /**
     * opens the 2D kinematics page
     *
     * @param event the click on the projectile motion button
     */
    @FXML
    void projectileMotionButtonPressed(ActionEvent event) {
        switchScene("TwoDKinematics.fxml", returnButton);
    }

    /**
     * opens the rotational dynamics page
     *
     * @param event the click on the rotational dynamics button
     */
    @FXML
    void rotDynamicsButtonPressed(ActionEvent event) {
        switchScene("RotDynamicsAnimation.fxml", returnButton);
    }
    
    /**
     * goes back to the main menu
     *
     * @param event the click on the return button
     */
    @FXML
    public void returnButtonPressed(ActionEvent event) {
        switchScene("MainMenu.fxml", returnButton);
    }
}
