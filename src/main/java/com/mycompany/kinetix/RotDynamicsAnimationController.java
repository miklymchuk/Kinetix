/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.kinetix;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.animation.AnimationTimer;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Line;
import javafx.scene.shape.Shape;
import javafx.scene.shape.StrokeLineCap;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author Paul Djeudo
 */
public class RotDynamicsAnimationController implements Initializable {

    @FXML private Button returnBtn;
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

    private double centerX;
    private double centerY;
    private double ropeHalfStroke;
    private double ropeR;

    // Starting slider values, used by Reset
    private double defaultRadius;
    private double defaultForce;
    private double defaultAngle;

    // Animation state
    private double alpha;
    private double omega;
    private double wheelAngle;
    private double pullElapsed;
    private long lastNanos;

    private final AnimationTimer timer = new AnimationTimer() {
        @Override
        public void handle(long now) {
            if (lastNanos == 0) {
                lastNanos = now;
                return;
            }
            double realDt = Math.min((now - lastNanos) / 1e9, 0.05);
            lastNanos = now;
            double dt = realDt * TIME_SCALE;

            if (pullElapsed < PULL_DURATION_S) {
                double step = Math.min(dt, PULL_DURATION_S - pullElapsed);
                omega = MechanicsUtility.finalVelocity(omega, alpha, step);   // ω = ω₀ + αt
                pullElapsed += step;
            }

            wheelAngle += MechanicsUtility.finalPosition(omega, dt);          // Δθ = ωt
            wheel.setRotate(-Math.toDegrees(wheelAngle) % 360.0);
            updateRopeMotion();
        }
    };

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        centerX = wheel.getLayoutX() + WHEEL_BASE_PX;
        centerY = wheel.getLayoutY() + WHEEL_BASE_PX;
        ropeHalfStroke = ropeArc.getStrokeWidth() / 2.0;

        buildRopeTexture();

        defaultRadius = radiusSlider.getValue();
        defaultForce = forceSlider.getValue();
        defaultAngle = angleSlider.getValue();

        radiusSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            applyRadius(newVal.doubleValue());
            updateReadouts();
        });

        angleSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            applyAngle(newVal.doubleValue());
            updateReadouts();
        });

        forceSlider.valueProperty().addListener((obs, oldVal, newVal) -> updateReadouts());

        applyRadius(radiusSlider.getValue());
        updateReadouts();
    }

    // Rope visuals 

    /** 
     * Makes the base rope solid and adds a moving dark-mark layer on top. 
     */
    private void buildRopeTexture() {
        for (Shape rope : new Shape[] { ropeLeft, ropeRight, ropeArc }) {
            rope.setStyle("");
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

    // Geometry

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

    // Physics

    /**
     * Calculates the torque of the spinning wheel.
     * @return the torque of the spinning wheel
     */
    private double computeTorque() {
        return MechanicsUtility.torque(forceSlider.getValue(), radiusSlider.getValue(),
                Math.toRadians(angleSlider.getValue()));
    }

    /**
     * Calculates the moment of inertia of the spinning wheel.
     * @return the moment of inertia of the spinning wheel
     */
    private double computeInertia() {
        return MechanicsUtility.diskMomentOfInertia(DISK_MASS_KG, radiusSlider.getValue());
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

    // Handlers

    @FXML
    private void returnBtnPressed(ActionEvent event) {
        timer.stop();
        switchScene("selectpage.fxml");
    }

    @FXML
    private void pullBtnPressed(ActionEvent event) {
        double torque = computeTorque();
        if (torque <= 0) {
            return;
        }

        alpha = MechanicsUtility.angularAcceleration(torque, computeInertia());
        omega = 0;
        wheelAngle = 0;
        pullElapsed = 0;
        lastNanos = 0;

        setControlsLocked(true);
        timer.start();
    }

    @FXML
    private void resetBtnPressed(ActionEvent event) {
        timer.stop();
        alpha = 0;
        omega = 0;
        wheelAngle = 0;
        pullElapsed = 0;
        lastNanos = 0;
        wheel.setRotate(0);
        updateRopeMotion();

        setControlsLocked(false);
        radiusSlider.setValue(defaultRadius);
        forceSlider.setValue(defaultForce);
        angleSlider.setValue(defaultAngle);
    }

    public void switchScene(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Stage stage = (Stage) returnBtn.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}