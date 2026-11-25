package com.mycompany.kinetix.Controller;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class SelectPageController {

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
        switchScene("linearMomentum.fxml");
    }

    @FXML
    void linearMotionButtonPressed(ActionEvent event) {
        switchScene("linearMotionSelection.fxml");
    }

    @FXML
    void projectileMotionButtonPressed(ActionEvent event) {
        switchScene("TwoDKinematics.fxml");
    }

    @FXML
    void rotDynamicsButtonPressed(ActionEvent event) {
         switchScene("RotDynamicsAnimation.fxml");
    }
    
    @FXML
    public void returnButtonPressed(ActionEvent event) {
        switchScene("MainMenu.fxml");
    }
    
    /**
     * switches the scene of the stage
     * @param fxml the FXML file
     */
    public void switchScene(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/mycompany/kinetix/View/" + fxml));
            Stage stage = (Stage) returnButton.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
