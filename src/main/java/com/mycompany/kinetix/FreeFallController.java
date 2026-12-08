package com.mycompany.kinetix;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.animation.Animation;
import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

/**
 * Controller for the free fall page, where the user drops an object from a
 * chosen height under earth, moon or mars gravity
 * 
 * @author Michael Klymchuk
 */
public class FreeFallController extends SimulationController {

    //FXML elements
    @FXML
    private BorderPane root;
    @FXML
    private HBox infoBox;
    @FXML
    private Label heightInfo;
    @FXML
    private Label velocityInfo;
    @FXML
    private Label accelerationInfo;
    @FXML
    private Pane simulationPane;
    @FXML
    private Circle freeFallObject;
    @FXML
    private VBox fieldsBox;
    @FXML
    private Label heightLbl;
    @FXML
    private HBox heightSliderHBox;
    @FXML
    private Slider heightSlider;
    @FXML
    private TextField heightValue;
    @FXML
    private VBox gravityVBox;
    @FXML
    private Label gravityLbl;
    @FXML
    private RadioButton earthRadioBtn;
    @FXML
    private RadioButton moonRadioBtn;
    @FXML
    private RadioButton marsRadioBtn;
    @FXML
    private Button startBtn;
    @FXML
    private Button resetBtn;
    @FXML
    private ToggleGroup gravityButtons;
    
    //Values of the drop, from the slider and while the object falls
    private double height;
    
    private double currentHeight;
    
    private double time;
    
    private double currentTime;
    
    private double currentVelocity;
    
    private double acceleration = MechanicsUtility.GRAVITY_CONSTANT;
    
    //The falling animation
    TranslateTransition animation = new TranslateTransition();
    
    long startTime = System.currentTimeMillis();
    
    /**
     * drops the object, or continues the drop if it was paused
     */
    @Override
    public void play() {
        if (animation.getStatus() == Animation.Status.PAUSED) {
            animation.play();
            return;
        }
        //Placing the object at the chosen height
        freeFallObject.setTranslateY(height * -10);
        //Dropping it with the fall time of the chosen gravity
        time = MechanicsUtility.time(height, acceleration);
        animation.setNode(freeFallObject);
        animation.setDuration(Duration.seconds(time));
        animation.setFromY(freeFallObject.getTranslateY());
        animation.setToY(0);
        animation.setInterpolator(MechanicsUtility.accelerationInterpolator);
        animation.play();
    }

    /**
     * pauses the falling object
     */
    @Override
    public void pause() {
        animation.pause();
    }

    /**
     * puts the object back at the top and clears the info labels
     */
    @Override
    public void reset() {
        animation.stop();
        freeFallObject.setTranslateY(0);
        heightInfo.setText("Height: 0m");
        velocityInfo.setText("Velocity: 0m/s");
        accelerationInfo.setText("Acceleration: 0m/s²");
    }

    /**
     * gets the page the return button goes back to
     *
     * @return the fxml file of the 1D selection page
     */
    @Override
    protected String getParentPage() {
        return "linearMotionSelection.fxml";
    }

    /**
     * sets up the height slider, the info labels and the gravity buttons
     *
     * @param url the location used to resolve relative paths
     * @param rb the resources used to localize the root object
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        //Binding the height slider to its label and saving the chosen height
        heightValue.textProperty().bind(heightSlider.valueProperty().asString("%.1f m"));
        heightSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            height = newValue.doubleValue();
        });
        
        //Updating the info labels while the object falls
        freeFallObject.translateYProperty().addListener(change -> {
            //Height
            currentHeight = (freeFallObject.getTranslateY() / -10);
            String currentHeightText = "" + currentHeight;
            if (currentHeight >= 10) {
                currentHeightText = currentHeightText.substring(0, 4);
            } else if (currentHeight == 0) {
                currentHeightText = "0";
            } else {
                currentHeightText = currentHeightText.substring(0, 3);
            }
            heightInfo.setText("Height: " + currentHeightText + "m");
            
            //Velocity
            currentTime = MechanicsUtility.time(height - currentHeight, acceleration);
            currentVelocity = MechanicsUtility.finalVelocity(0, acceleration, currentTime);
            String currentVelocityText = "" + currentVelocity;
            if (currentVelocity >= 10) {
                currentVelocityText = currentVelocityText.substring(0, 4);
            } else if (currentVelocity == 0) {
                currentVelocityText = "0";
            } else {
                currentVelocityText = currentVelocityText.substring(0, 3);
            }
            velocityInfo.setText("Velocity: " + currentVelocityText + "m/s");
            
            //Acceleration
            accelerationInfo.setText("Acceleration: " + acceleration + "m/s²");
        });
        
        //Changing the gravity when another planet is selected
        gravityButtons.selectedToggleProperty().addListener((ov, oldButton, newButton) -> {
            if (earthRadioBtn.isSelected()) {
                acceleration = MechanicsUtility.GRAVITY_CONSTANT;
            } else if (moonRadioBtn.isSelected()) {
                acceleration = MechanicsUtility.MOON_GRAVITY_CONSTANT;
            } else {
                acceleration = MechanicsUtility.MARS_GRAVITY_CONSTANT;
            }
        });
    }
}
