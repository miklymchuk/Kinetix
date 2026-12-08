package com.mycompany.kinetix.controller;

import com.mycompany.kinetix.model.MechanicsUtilityModel;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.util.Duration;

/**
 * Controller for the car animation 
 * 
 * @author Daniel Savulescu
 */
public class CarSimulationController extends SimulationController {

    @FXML
    private Label accelerationSliderLabel;

    @FXML
    private Polygon carBody;

    @FXML
    private Button pauseBtn;

    @FXML
    private Button playBtn;

    @FXML
    private Button resetBtn;

    @FXML
    private Slider accelerationSlider;

    @FXML
    private Circle wheel1;

    @FXML
    private Circle wheel2;

    @FXML
    private Button hornBtn;

    @FXML
    private Arc hornWave1;

    @FXML
    private Arc hornWave2;

    @FXML
    private Arc hornWave3;

    private SequentialTransition hornAnimation;

    private MediaPlayer beepSound;

    /**
     * plays the beep beep sound and the horn animation when the horn is clicked
     *
     * @param event the click on the horn button
     */
    @FXML
    void hornBtnPressed(ActionEvent event) {
        if (beepSound != null) {
            beepSound.stop();
            beepSound.play();
        }
        hornAnimation();
    }

    /**
     * pauses the car animation
     */
    @Override
    public void pause() {
        if (movingCar != null) {
            movingCar.pause();
        }
    }

    /**
     * starts the car animation, or continues it if it was paused
     */
    @Override
    public void play() {
        if (movingCar != null && movingCar.getStatus() == Animation.Status.RUNNING) {
            return;
        }

        if (movingCar != null && movingCar.getStatus() == Animation.Status.PAUSED) {
            movingCar.play();
            return;
        }

        carMovement();
    }

    /**
     * stops the car animation and puts it and its wheels back at the start
     */
    @Override
    public void reset() {
        if (movingCar != null) {
            movingCar.stop();
        }

        carBody.setTranslateX(0);
        wheel1.setTranslateX(0);
        wheel2.setTranslateX(0);
        wheel1.setRotate(0);
        wheel2.setRotate(0);
        accelerationSlider.setDisable(false);
    }

    /**
     * gets the page of the return button to go back to the 1D Kinematics selection
     * page
     *
     * @return the fxml file of the 1D selection page
     */
    @Override
    protected String getParentPage() {
        return "LinearMotionSelectionView.fxml";
    }

    //Moving car animations
    private TranslateTransition movingCarBody = new TranslateTransition();
    private TranslateTransition movingWheel1 = new TranslateTransition();
    private TranslateTransition movingWheel2 = new TranslateTransition();
    private RotateTransition rotatingWheel1 = new RotateTransition();
    private RotateTransition rotatingWheel2 = new RotateTransition();
    private ParallelTransition movingCar;

    //Distance/movement the car covers during the animation
    private double distance = 1900;
    private static final double PIXELS_PER_METER = 5;

    /**
     * Sets up the transitions of the car and its wheels and binds the
     * acceleration label to the slider
     *
     * @param url the location
     * @param rb the resources
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        //Building the car
        movingCarBody.setNode(carBody);
        movingWheel1.setNode(wheel1);
        movingWheel2.setNode(wheel2);
        rotatingWheel1.setNode(wheel1);
        rotatingWheel2.setNode(wheel2);

        //Setting interpolators for the car's body
        movingCarBody.setInterpolator(MechanicsUtilityModel.accelerationInterpolator);
        movingWheel1.setInterpolator(MechanicsUtilityModel.accelerationInterpolator);
        movingWheel2.setInterpolator(MechanicsUtilityModel.accelerationInterpolator);
        rotatingWheel1.setInterpolator(MechanicsUtilityModel.accelerationInterpolator);
        rotatingWheel2.setInterpolator(MechanicsUtilityModel.accelerationInterpolator);

        //Binding the acceleration slider to its allocated label
        accelerationSliderLabel.textProperty().bind(accelerationSlider.valueProperty().asString("%.1f m/s²"));

        //Adding the beep beep sound
        //Source: https://youtu.be/pNoGHcIHzYo?si=6q5MYn2D-Qcicfs7
        URL soundLink = getClass().getResource("/com/mycompany/kinetix/sounds/carSound.mp3");

        if (soundLink != null) {
            Media media = new Media(soundLink.toExternalForm());
            beepSound = new MediaPlayer(media);
        }
    }

    /**
     * provides movement for the car and its components
     */
    public void carMovement() {
        //Getting the slider chosen by the user
        double acceleration = accelerationSlider.getValue();
        if (acceleration <= 0) {
            return;
        }

        if (movingCar != null) {
            movingCar.stop();
        }

        //Finding the values needed for the calculations
        double distanceInMeters = distance / PIXELS_PER_METER;
        double seconds = MechanicsUtilityModel.time(distanceInMeters, acceleration);
        Duration time = Duration.seconds(seconds);

        //Setting the values to the car body and wheels
        double startBodyX = carBody.getTranslateX();
        movingCarBody.setDuration(time);
        movingCarBody.setFromX(startBodyX);
        movingCarBody.setToX(startBodyX + distance);

        double startWheel1X = wheel1.getTranslateX();
        movingWheel1.setDuration(time);
        movingWheel1.setFromX(startWheel1X);
        movingWheel1.setToX(startWheel1X + distance);

        double startWheel2X = wheel2.getTranslateX();
        movingWheel2.setDuration(time);
        movingWheel2.setFromX(startWheel2X);
        movingWheel2.setToX(startWheel2X + distance);

        double degrees = Math.toDegrees(distance / wheel1.getRadius());
        rotatingWheel1.setDuration(time);
        rotatingWheel1.setFromAngle(wheel1.getRotate());
        rotatingWheel1.setByAngle(degrees);
        rotatingWheel2.setDuration(time);
        rotatingWheel2.setFromAngle(wheel2.getRotate());
        rotatingWheel2.setByAngle(degrees);

        //Setting the animations to the car
        movingCar = new ParallelTransition(movingCarBody, movingWheel1, movingWheel2, rotatingWheel1, rotatingWheel2);
        accelerationSlider.setDisable(true);
        movingCar.play();
        movingCar.setOnFinished(event -> accelerationSlider.setDisable(false));
    }

    /**
     * plays the "beep beep" animation: the button pops and the sound waves
     * light up outward, twice, with a short gap in between
     */
    private void hornAnimation() {
        if (hornAnimation != null) {
            hornAnimation.stop();
        }
        hornAnimation = new SequentialTransition(
                singleBeep(),
                new PauseTransition(Duration.millis(110)),
                singleBeep());
        hornAnimation.play();
    }

    /**
     * one beep: the button pops and the three waves flash from inner to outer
     *
     * @return the animation for a single beep
     */
    private ParallelTransition singleBeep() {
        ScaleTransition pop = new ScaleTransition(Duration.millis(90), hornBtn);
        pop.setToX(1.10);
        pop.setToY(1.10);
        pop.setAutoReverse(true);
        pop.setCycleCount(2);

        ParallelTransition beep = new ParallelTransition(pop);
        Arc[] waves = {hornWave1, hornWave2, hornWave3};
        for (int i = 0; i < waves.length; i++) {
            FadeTransition flash = new FadeTransition(Duration.millis(200), waves[i]);
            flash.setFromValue(1.0);
            flash.setToValue(0.2);
            flash.setDelay(Duration.millis(i * 50));
            beep.getChildren().add(flash);
        }
        return beep;
    }
}
