/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.kinetix.controller;

import com.mycompany.kinetix.model.MechanicsUtilityModel;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.animation.AnimationTimer;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Line;
import javafx.scene.shape.Shape;
import javafx.scene.shape.StrokeLineCap;
import javafx.util.Duration;

/**
 * Controller for the rotational dynamics page, where the user pulls a rope
 * around a wheel and watches it spin from the torque
 *
 * @author Paul Djeudo
 */
public class RotDynamicsAnimationController extends SimulationController {

    //FXML elements
    @FXML private Label calculatedTorqueLabel;
    @FXML private Button pullBtn;
    @FXML private Button resetBtn;
    @FXML private StackPane wheel;
    @FXML private Slider radiusSlider;
    @FXML private Slider forceSlider;
    @FXML private Slider angleSlider;
    @FXML private Label momentOfInertiaLabel;

    // Base rope pieces (solid)
    @FXML private Arc ropeArc;
    @FXML private Line ropeLeft;
    @FXML private Line ropeRight;

    // Moving texture layer drawn on top of the solid rope
    private Line ropeLeftTex;
    private Line ropeRightTex;
    private Arc ropeArcTex;

    // Physics constants
    private static final double BASE_RADIUS_M = 0.5;
    private static final double DISK_MASS_KG = 2.0;
    private static final double PULL_DURATION_S = 0.2;
    private static final double TIME_SCALE = 0.25;

    // Geometry constants
    private static final double WHEEL_BASE_PX = 152.0;
    private static final double PULL_ROPE_LENGTH_PX = 5000.0;

    //Position and size of the wheel and rope in pixels
    private double centerX;
    private double centerY;
    private double ropeHalfStroke;
    private double ropeR;

    // Starting slider values, used by Reset
    private double defaultRadius;
    private double defaultForce;
    private double defaultAngle;

    // Animation state
    //Angular acceleration, angular velocity and angle of the wheel, and the time of the pull
    private double alpha;
    private double omega;
    private double wheelAngle;
    private double pullElapsed;
    private long lastNanos;
    private boolean paused = false;

    // The sound has two parts: a short "spin-up" that lasts about as long as the pull,
    // then a seamless loop that keeps going while the wheel keeps spinning.
    // AudioClip is used because it starts instantly and loops without gaps.
    private static final double SPIN_UP_SECONDS = 0.85;   // length of wheelSpinStart.wav
    private static final double SOUND_OVERLAP_SECONDS = 0.04;   // the loop starts this early, under the end of the spin-up
    private AudioClip spinUpSound;
    private AudioClip spinLoopSound;
    private PauseTransition loopHandoff;

    //Updates the wheel every frame
    private final AnimationTimer timer = new AnimationTimer() {
        @Override
        public void handle(long now) {
            //Skipping the first frame to get a starting time
            if (lastNanos == 0) {
                lastNanos = now;
                return;
            }
            //Getting the time since the last frame, slowed down by the time scale
            double realDt = Math.min((now - lastNanos) / 1e9, 0.05);
            lastNanos = now;
            double dt = realDt * TIME_SCALE;

            //Speeding up the wheel only while the rope is being pulled
            if (pullElapsed < PULL_DURATION_S) {
                double step = Math.min(dt, PULL_DURATION_S - pullElapsed);
                omega = MechanicsUtilityModel.finalVelocity(omega, alpha, step);   // ω = ω₀ + αt
                pullElapsed += step;
            }

            //Turning the wheel and moving the rope marks with it
            wheelAngle += MechanicsUtilityModel.finalPosition(omega, dt);          // Δθ = ωt
            wheel.setRotate(-Math.toDegrees(wheelAngle) % 360.0);
            updateRopeMotion();
        }
    };

    /**
     * sets up the wheel, the rope, the sound and the sliders
     *
     * @param url the location used to resolve relative paths
     * @param rb the resources used to localize the root object
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        //Finding the center of the wheel
        centerX = wheel.getLayoutX() + WHEEL_BASE_PX;
        centerY = wheel.getLayoutY() + WHEEL_BASE_PX;
        ropeHalfStroke = ropeArc.getStrokeWidth() / 2.0;

        buildRopeTexture();
        
        //Loading the wheel sound
        //Source: https://youtu.be/cLNeLAj89vA?si=Rkqu0vQS3C7D3k4R
        URL spinUpLink = getClass().getResource("/com/mycompany/kinetix/sounds/wheelSpinStart.wav");
        URL spinLoopLink = getClass().getResource("/com/mycompany/kinetix/sounds/wheelSpinLoop.wav");
        if (spinUpLink != null && spinLoopLink != null) {
            spinUpSound = new AudioClip(spinUpLink.toExternalForm());
            spinLoopSound = new AudioClip(spinLoopLink.toExternalForm());
            spinLoopSound.setCycleCount(AudioClip.INDEFINITE);
            // start the loop just before the spin-up ends, so there is no gap between them
            loopHandoff = new PauseTransition(Duration.seconds(SPIN_UP_SECONDS - SOUND_OVERLAP_SECONDS));
            loopHandoff.setOnFinished(e -> spinLoopSound.play());
        }

        //Saving the starting slider values for reset
        defaultRadius = radiusSlider.getValue();
        defaultForce = forceSlider.getValue();
        defaultAngle = angleSlider.getValue();

        //Resizing the wheel and rope when a slider moves
        radiusSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            applyRadius(newVal.doubleValue());
            updateReadouts();
        });

        angleSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            applyAngle(newVal.doubleValue());
            updateReadouts();
        });

        forceSlider.valueProperty().addListener((obs, oldVal, newVal) -> updateReadouts());

        //Showing the starting wheel and values
        applyRadius(radiusSlider.getValue());
        updateReadouts();
    }

    //Rope visuals

    /** 
     * Makes the base rope solid and adds a moving dark-mark layer on top. 
     */
    private void buildRopeTexture() {
        for (Shape rope : new Shape[] { ropeLeft, ropeRight, ropeArc }) {
            rope.getStrokeDashArray().clear();
            rope.setStrokeLineCap(StrokeLineCap.ROUND);
        }

        ropeLeftTex = texLine(ropeLeft);
        ropeRightTex = texLine(ropeRight);
        ropeArcTex = texArc(ropeArc);

        Pane parent = (Pane) ropeLeft.getParent();
        parent.getChildren().addAll(ropeLeftTex, ropeRightTex, ropeArcTex);
    }

    /**
     * Creates a dashed overlay line whose endpoints are bound to the base rope
     * line, so it follows any resize or re-angle.
     * @param base the solid rope line to mirror
     * @return the bound, styled texture line
     */
    private Line texLine(Line base) {
        Line t = new Line();
        t.startXProperty().bind(base.startXProperty());
        t.startYProperty().bind(base.startYProperty());
        t.endXProperty().bind(base.endXProperty());
        t.endYProperty().bind(base.endYProperty());
        styleTexture(t, base);
        return t;
    }

    /**
     * Creates a dashed overlay arc whose center and radii are bound to the
     * base rope arc, so it follows any resize.
     * @param base the solid rope arc to mirror
     * @return the bound, styled texture arc
     */
    private Arc texArc(Arc base) {
        Arc t = new Arc();
        t.centerXProperty().bind(base.centerXProperty());
        t.centerYProperty().bind(base.centerYProperty());
        t.radiusXProperty().bind(base.radiusXProperty());
        t.radiusYProperty().bind(base.radiusYProperty());
        t.setStartAngle(base.getStartAngle());
        t.setLength(base.getLength());
        t.setType(base.getType());
        t.setFill(Color.TRANSPARENT);
        styleTexture(t, base);
        return t;
    }

    /**
     * Styles a texture shape as dark, dashed marks, copying the stroke width
     * and type from the base rope so they line up.
     * @param t the texture shape to style
     * @param base the base rope shape to copy stroke settings from
     */
    private void styleTexture(Shape t, Shape base) {
        t.setStroke(Color.web("#5e3f22"));
        t.setStrokeWidth(base.getStrokeWidth());
        t.setStrokeType(base.getStrokeType());
        t.setStrokeLineCap(StrokeLineCap.BUTT);
        t.getStrokeDashArray().setAll(6.0, 18.0);
    }

    /**
     * Slides the texture marks so the rope visibly travels with the rim
     * (rope length passed = {@code ropeR * wheelAngle}).
     */
    private void updateRopeMotion() {
        double s = ropeR * wheelAngle;
        ropeLeftTex.setStrokeDashOffset(s);
        ropeArcTex.setStrokeDashOffset(-s);
        ropeRightTex.setStrokeDashOffset(-s);
    }

    //Geometry

    /**
     * Scales the wheel and repositions the rope so it hugs the wheel at every
     * size. The left rope is updated through {@link #applyAngle(double)}.
     * @param radiusMeters the disk radius in meters
     */
    private void applyRadius(double radiusMeters) {
        double scale = radiusMeters / BASE_RADIUS_M;

        wheel.setScaleX(scale);
        wheel.setScaleY(scale);

        ropeR = WHEEL_BASE_PX * scale + ropeHalfStroke;

        ropeArc.setCenterX(centerX);
        ropeArc.setCenterY(centerY);
        ropeArc.setRadiusX(ropeR);
        ropeArc.setRadiusY(ropeR);

        ropeRight.setStartX(centerX + ropeR);
        ropeRight.setEndX(centerX + ropeR);
        ropeRight.setStartY(centerY + PULL_ROPE_LENGTH_PX);
        ropeRight.setEndY(centerY);

        applyAngle(angleSlider.getValue());
    }

    /**
     * Tilts the pulled (left) rope from the wheel's contact point: 90° hangs
     * straight down, 0° points straight out. Call after {@link #applyRadius(double)}.
     * @param angleDeg the pull angle in degrees
     */
    private void applyAngle(double angleDeg) {
        double theta = Math.toRadians(angleDeg);
        double contactX = centerX - ropeR;
        double contactY = centerY;

        ropeLeft.setEndX(contactX);
        ropeLeft.setEndY(contactY);
        ropeLeft.setStartX(contactX - PULL_ROPE_LENGTH_PX * Math.cos(theta));
        ropeLeft.setStartY(contactY + PULL_ROPE_LENGTH_PX * Math.sin(theta));
    }

    //Physics

    /**
     * Calculates the torque of the spinning wheel.
     * @return the torque of the spinning wheel
     */
    private double computeTorque() {
        return MechanicsUtilityModel.torque(forceSlider.getValue(), radiusSlider.getValue(),
                Math.toRadians(angleSlider.getValue()));
    }

    /**
     * Calculates the moment of inertia of the spinning wheel.
     * @return the moment of inertia of the spinning wheel
     */
    private double computeInertia() {
        return MechanicsUtilityModel.diskMomentOfInertia(DISK_MASS_KG, radiusSlider.getValue());
    }

    /**
     * Updates the torque and inertia labels upon modification of the input.
     */
    private void updateReadouts() {
        calculatedTorqueLabel.setText(String.format("%.2f", computeTorque()));
        momentOfInertiaLabel.setText(String.format("%.3f", computeInertia()));
    }

    /**
     * Disables input controls
     * @param locked true to disable the controls, false to enable them again
     */
    private void setControlsLocked(boolean locked) {
        radiusSlider.setDisable(locked);
        forceSlider.setDisable(locked);
        angleSlider.setDisable(locked);
        pullBtn.setDisable(locked);
    }

    //Handlers

    /**
     * stops the wheel and its sound before going back to the select page
     *
     * @param event the click on the return button
     */
    @Override
    protected void returnBtnPressed(ActionEvent event) {
        timer.stop();
        stopWheelSound();
        super.returnBtnPressed(event);
    }

    /**
     * stops the wheel sound
     */
    private void stopWheelSound() {
        if (spinUpSound != null) {
            loopHandoff.stop();
            spinUpSound.stop();
            spinLoopSound.stop();
        }
    }

    /**
     * starts the sound from the beginning: spin-up first, then the loop
     */
    private void startWheelSound() {
        if (spinUpSound != null) {
            stopWheelSound();
            spinUpSound.play();
            loopHandoff.playFromStart();
        }
    }

    /**
     * silences the sound (an AudioClip cannot be paused, only stopped)
     */
    private void pauseWheelSound() {
        stopWheelSound();
    }

    /**
     * brings the sound back after a pause: straight into the loop, since the wheel is already spinning
     */
    private void resumeWheelSound() {
        if (spinUpSound != null) {
            spinLoopSound.play();
        }
    }

    /**
     * gets the page the return button goes back to previous page (start page)
     * @return the fxml file of the select page
     */
    @Override
    protected String getParentPage() {
        return "SelectPageView.fxml";
    }

    /**
     * pulls the rope and spins the wheel, or continues the spin if it was paused
     */
    @Override
    public void play() {
        //Continuing if it was paused
        if (paused) {
            paused = false;
            lastNanos = 0;
            timer.start();
            resumeWheelSound();
            return;
        }

        //Not spinning if there is no torque
        double torque = computeTorque();
        if (torque <= 0) {
            return;
        }

        //Calculating the angular acceleration and starting from rest
        alpha = MechanicsUtilityModel.angularAcceleration(torque, computeInertia());
        omega = 0;
        wheelAngle = 0;
        pullElapsed = 0;
        lastNanos = 0;

        //Locking the controls and starting the wheel with its sound
        setControlsLocked(true);
        timer.start();
        startWheelSound();
    }

    /**
     * pauses the wheel and silences its sound
     */
    @Override
    public void pause() {
        timer.stop();
        paused = true;
        pauseWheelSound();
    }

    /**
     * stops the wheel and puts the sliders back to their starting values
     */
    @Override
    public void reset() {
        //Stopping the wheel and its sound
        timer.stop();
        paused = false;
        stopWheelSound();
        //Putting the wheel and rope back
        alpha = 0;
        omega = 0;
        wheelAngle = 0;
        pullElapsed = 0;
        lastNanos = 0;
        wheel.setRotate(0);
        updateRopeMotion();

        //Unlocking the controls and restoring the starting values
        setControlsLocked(false);
        radiusSlider.setValue(defaultRadius);
        forceSlider.setValue(defaultForce);
        angleSlider.setValue(defaultAngle);
    }
}