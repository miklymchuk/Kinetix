package com.mycompany.kinetix.controller;

import com.mycompany.kinetix.Simulation;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;

/**
 * The base class of every simulation page, it has the return, play, pause and
 * reset buttons and calls the methods of Simulation, which each page does in
 * its own way
 * 
 * @author Daniel Savulescu
 */
public abstract class SimulationController extends PageController
        implements Initializable, Simulation {

    /**
     * the return button, it comes from the fxml of the page
     */
    @FXML
    protected Button returnBtn;

    /**
     * gets the page the return button goes back to
     *
     * @return the fxml file of that page
     */
    protected abstract String getParentPage();

    /**
     * plays the simulation when the play button is pressed
     *
     * @param event the click on the play button
     */
    @FXML
    protected void playBtnPressed(ActionEvent event) {
        play();
    }

    /**
     * pauses the simulation when the pause button is pressed
     *
     * @param event the click on the pause button
     */
    @FXML
    protected void pauseBtnPressed(ActionEvent event) {
        pause();
    }

    /**
     * resets the simulation when the reset button is pressed
     *
     * @param event the click on the reset button
     */
    @FXML
    protected void resetBtnPressed(ActionEvent event) {
        reset();
    }

    /**
     * goes back to the parent page when the return button is pressed
     *
     * @param event the click on the return button
     */
    @FXML
    protected void returnBtnPressed(ActionEvent event) {
        switchScene(getParentPage(), returnBtn);
    }
}
