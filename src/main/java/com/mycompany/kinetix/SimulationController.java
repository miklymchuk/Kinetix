package com.mycompany.kinetix;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;

/**
 * Base class for every simulation page (inheritance + abstraction).
 *
 * It owns the Return button and the Play / Pause / Reset button handlers.
 * The handlers only call the abstract methods of {@link Simulation}, and each
 * subclass supplies its own version (polymorphism): the same button click
 * moves a car on one page and fires cannon balls on another.
 */
public abstract class SimulationController extends PageController
        implements Initializable, Simulation {

    /** the Return button, injected from the FXML of whichever page extends this class */
    @FXML
    protected Button returnBtn;

    /**
     * @return the FXML file of the page the Return button goes back to
     */
    protected abstract String getParentPage();

    @FXML
    protected void playBtnPressed(ActionEvent event) {
        play();
    }

    @FXML
    protected void pauseBtnPressed(ActionEvent event) {
        pause();
    }

    @FXML
    protected void resetBtnPressed(ActionEvent event) {
        reset();
    }

    @FXML
    protected void returnBtnPressed(ActionEvent event) {
        switchScene(getParentPage(), returnBtn);
    }
}
