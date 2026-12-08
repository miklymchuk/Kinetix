package com.mycompany.kinetix.controller;

import com.mycompany.kinetix.model.MechanicsUtilityModel;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Controller for the 2D kinematics page, where the user fires cannon balls and
 * watches them fly along a projectile path
 *
 * @author Daniel Savulescu
 */
public class TwoDKinematicsController extends SimulationController {

    //FXML elements
    @FXML
    private Label height;
    @FXML
    private Label velocity;
    @FXML
    private Label acceleration;
    @FXML
    private Rectangle cannon;
    @FXML
    private Slider angleSlider;
    @FXML
    private Slider velocitySlider;
    @FXML
    private Label angleSliderLabel;
    @FXML
    private Label velocitySliderLabel;
    @FXML
    private Button playBtn;
    @FXML
    private Button pauseBtn;
    @FXML
    private Button resetBtn;
    @FXML
    private Pane groundLevel;

    //Current values of the sliders and the state of the page
    private double ballVelocity;
    private double angle;
    private boolean paused = false;

    //Cannon ball and slider constants
    private static final double BALL_RADIUS = 19;
    private static final int MAX_BALLS_IN_SCENE = 5;

    private static final double PIXELS_PER_METER = 20;
    private static final double MAX_ANGLE = 90;
    private static final double MAX_VELOCITY = 25;
    private static final double DEFAULT_ANGLE = 45;
    private static final double DEFAULT_VELOCITY = 15;

    //The cannon balls in the scene, their animations and the latest one fired
    private final List<Circle> circles = new ArrayList<>();
    private final List<ParallelTransition> animations = new ArrayList<>();
    private ParallelTransition latest;
    
    //Cannon sound and recoil
    private MediaPlayer cannonSound;
    private static final double RECOIL_DISTANCE = 12;
    private TranslateTransition recoilAnimation;
    
    //Dust that appears when a cannon ball lands
    private static final int DUST_PARTICLES = 8;
    private static final double DUST_RADIUS = 4;
    private static final double DUST_SPREAD = 40;
    private static final double DUST_RISE = 25;
    private static final double DUST_MILLIS = 500;
    
    private final List<Circle> dustParticles = new ArrayList<>();
    private final List<ParallelTransition> dustAnimations = new ArrayList<>();
    
    //Cooldown so the cannon cannot be spammed
    private static final long COOLDOWN_MILLIS = 800;
    private long lastFireTime = 0;

    /**
     * sets up the sliders, the cannon and the cannon sound
     *
     * @param url the location used to resolve relative paths
     * @param rb the resources used to localize the root object
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        //Setting up the angle and velocity sliders
        angleSlider.setMin(0);
        angleSlider.setMax(MAX_ANGLE);
        angleSlider.setMajorTickUnit(15);
        angleSlider.setValue(DEFAULT_ANGLE);

        velocitySlider.setMin(0);
        velocitySlider.setMax(MAX_VELOCITY);
        velocitySlider.setMajorTickUnit(5);
        velocitySlider.setValue(DEFAULT_VELOCITY);

        //Pointing the cannon at the starting angle
        angle = angleSlider.getValue();
        ballVelocity = velocitySlider.getValue();
        cannon.setRotate(90 - angle);

        //Rotating the cannon when the angle changes
        angleSlider.valueProperty().addListener((obs, oldV, newV) -> {
            angle = (double) newV;
            cannon.setRotate(90 - angle);
        });

        //Updating the velocity when the slider moves
        velocitySlider.valueProperty().addListener((obs, oldV, newV) -> {
            ballVelocity = (double) newV;
        });
        
        //Loading the cannon sound
        //Source: https://youtu.be/ULw8_gmSq4g?si=SzDqGQeP7uPFGzAm
        URL soundLink = getClass().getResource("/com/mycompany/kinetix/sounds/cannonFire.mp3");

        if (soundLink != null) {
            Media media = new Media(soundLink.toExternalForm());
            cannonSound = new MediaPlayer(media);
        }
        
        cannonRecoil();
    }

    /**
     * gets the page the return button goes back to
     *
     * @return the fxml file of the select page
     */
    @Override
    protected String getParentPage() {
        return "SelectPageView.fxml";
    }

    /**
     * generates a cannon ball when the cannon is clicked
     *
     * @param event the mouse click on the cannon
     */
    @FXML
    private void cannonClicked(MouseEvent event) {
        generateCannonBall();
    }

    /**
     * continues the cannon balls that were paused and lets the cannon fire again
     */
    @Override
    public void play() {
        paused = false;

        for (ParallelTransition animation : animations) {
            if (animation.getStatus() == Animation.Status.PAUSED) {
                animation.play();
            }
        }
    }

    /**
     * pauses the cannon balls that are flying and stops the cannon from firing
     */
    @Override
    public void pause() {
        paused = true;

        for (ParallelTransition animation : animations) {
            if (animation.getStatus() == Animation.Status.RUNNING) {
                animation.pause();
            }
        }
    }

    /**
     * removes the cannon balls and puts the page back to the start
     */
    @Override
    public void reset() {
        resetBalls();
    }

    /**
     * generates a cannon ball at the end of the barrel and fires it, unless the
     * page is paused or the cannon is still cooling down
     */
    public void generateCannonBall() {
        //Not firing while paused
        if (paused) {
            return;
        }
        
        //Not firing during the cooldown
        long now = System.currentTimeMillis();
        if (now - lastFireTime < COOLDOWN_MILLIS) {
            return;
        }
        lastFireTime = now;

        //Removing the oldest ball when there are too many in the scene
        if (circles.size() >= MAX_BALLS_IN_SCENE) {
            removeBall(0);
        }

        //Finding the end of the barrel, where the ball starts
        double angleRad = Math.toRadians(angle);
        double centerX = cannon.getLayoutX() + cannon.getWidth() / 2;
        double centerY = cannon.getLayoutY() + cannon.getHeight() / 2;
        double halfBarrel = cannon.getHeight() / 2;
        double startX = centerX + halfBarrel * Math.cos(angleRad);
        double startY = centerY - halfBarrel * Math.sin(angleRad);

        //Building the cannon ball with a random color
        Circle circle = new Circle(startX, startY, BALL_RADIUS);
        circle.setFill(Color.hsb(Math.random() * 360, 0.8, 0.9));
        circle.setStroke(Color.BLACK);
        circle.setMouseTransparent(true);
        circles.add(circle);
        //Adding it at the back so it stays behind the cannon
        groundLevel.getChildren().add(0, circle);

        cannonBallMotion(circle);
        cannonRecoil();
    }

    /**
     * moves a cannon ball along its path using the angle and velocity from the sliders,
     * updates the info labels while it flies and adds the dust when it lands
     *
     * @param circle the cannon ball being moved
     */
    public void cannonBallMotion(Circle circle) {
        //Saving the values at the time of firing so moving the sliders does not change a ball in flight
        final double speed = ballVelocity;
        final double angleRad = Math.toRadians(angle);

        //Finding how high the ball starts above the base of the cannon, where it lands
        double groundY = cannon.getLayoutY() + cannon.getHeight();
        final double startHeight = Math.max(0, (groundY - BALL_RADIUS - circle.getCenterY()) / PIXELS_PER_METER);

        final double flightTime = Math.max(0.01, MechanicsUtilityModel.flightTime(speed, angleRad, startHeight));

        //Moving the ball horizontally at a constant speed
        TranslateTransition transX = new TranslateTransition(Duration.seconds(flightTime), circle);
        transX.setByX(MechanicsUtilityModel.projectileX(speed, angleRad, flightTime) * PIXELS_PER_METER);
        transX.setInterpolator(Interpolator.LINEAR);

        //Moving the ball vertically along the projectile curve
        TranslateTransition transY = new TranslateTransition(Duration.seconds(flightTime), circle);
        transY.setByY(-PIXELS_PER_METER);
        transY.setInterpolator(new Interpolator() {
            @Override
            protected double curve(double fraction) {
                return MechanicsUtilityModel.projectileY(speed, angleRad, fraction * flightTime);
            }
        });

        //Playing both movements together and updating the labels while the latest ball flies
        ParallelTransition animation = new ParallelTransition(transX, transY);
        animation.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
            if (animation == latest) {
                updateInfoLabels(speed, angleRad, startHeight, newTime.toSeconds());
            }
        });
        
        //Playing the cannon sound from the start
        if (cannonSound != null) {
            cannonSound.stop();
            cannonSound.seek(Duration.ZERO);
            cannonSound.play();
        }
        
        //Adding dust and zeroing the labels when the ball lands
        animation.setOnFinished(event -> {
            dustOnLandingAnimation(circle.getCenterX() + circle.getTranslateX(), circle.getCenterY() + circle.getTranslateY() + BALL_RADIUS);
            
            if (animation == latest) {
                velocity.setText("Velocity: 0.0 m/s");
                acceleration.setText("Acceleration: 0.0 m/s²");
            }
        });
        
        animations.add(animation);
        latest = animation;
        animation.play();
    }

    /**
     * updates the info labels of the latest cannon ball fired aka the height
     * velocity and acceleration labels
     *
     * @param speed the speed of the cannon ball
     * @param angleRad the angle of the cannon
     * @param startHeight the start height
     * @param t the time since the ball was fired
     */
    private void updateInfoLabels(double speed, double angleRad, double startHeight, double t) {
        //Getting the velocity components and the height at time t
        double g = MechanicsUtilityModel.GRAVITY_CONSTANT;
        double vx = MechanicsUtilityModel.velocityX(speed, angleRad);
        double vy = MechanicsUtilityModel.finalVelocity((MechanicsUtilityModel.velocityY(speed, angleRad)), -g, t);
        double h = startHeight + MechanicsUtilityModel.projectileY(speed, angleRad, t);

        //Showing the values
        height.setText(String.format("Height: %.1f m", Math.max(0, h)));
        velocity.setText(String.format("Velocity: %.1f m/s", MechanicsUtilityModel.speed(vx, vy)));
        acceleration.setText("Acceleration: 9.8 m/s²");
    }

    /**
     * resets the animations, cannonballs and the info labels
     */
    public void resetBalls() {
        //Resetting the state
        lastFireTime = 0;
        latest = null;
        paused = false;

        //Removing the cannon balls
        for (ParallelTransition animation : animations) {
            animation.stop();
        }

        groundLevel.getChildren().removeAll(circles);
        animations.clear();
        circles.clear();
        
        //Removing the dust
        for (ParallelTransition dustAnimation : dustAnimations) {
            dustAnimation.stop();
        }
        
        groundLevel.getChildren().removeAll(dustParticles);
        dustAnimations.clear();
        dustParticles.clear();
        
        //Clearing the labels
        height.setText("Height: ");
        velocity.setText("Velocity: ");
        acceleration.setText("Acceleration: ");
    }

    /**
     * removes the ball when the limit of cannon balls in the scene reaches the
     * max
     *
     * @param index the index of the cannon ball being removed
     */
    private void removeBall(int index) {
        ParallelTransition animation = animations.remove(index);
        animation.stop();
        if (animation == latest) {
            latest = null;
        }

        groundLevel.getChildren().remove(circles.remove(index));
    }
    
    /**
     * simulates the recoil of the cannon barrel
     */
    private void cannonRecoil() {
        //Stopping the previous recoil and putting the cannon back
        if (recoilAnimation != null) {
            recoilAnimation.stop();
        }
        
        cannon.setTranslateX(0);
        cannon.setTranslateY(0);
        
        //Pushing the cannon back along its angle and then returning it
        double angleRad = Math.toRadians(angle);
        
        recoilAnimation = new TranslateTransition(Duration.millis(400), cannon);
        recoilAnimation.setByX(-RECOIL_DISTANCE * Math.cos(angleRad));
        recoilAnimation.setByY(RECOIL_DISTANCE * Math.sin(angleRad));
        recoilAnimation.setCycleCount(2);
        recoilAnimation.setAutoReverse(true);
        recoilAnimation.play();
    }
    
    /**
     * adds dust when a cannon ball lands on the floor
     *
     * @param x the x of the cannon ball
     * @param y the y of the cannon ball
     */
    private void dustOnLandingAnimation(double x, double y) {
        for (int i = 0; i < DUST_PARTICLES; i++) {
            //Spreading the particles in a half circle above the landing point
            double a = Math.PI * (0.08 + 0.84 * i / (DUST_PARTICLES - 1));
            
            //Building the particle
            Circle particle = new Circle(x, y, DUST_RADIUS, Color.DIMGRAY);
            particle.setMouseTransparent(true);
            dustParticles.add(particle);
            groundLevel.getChildren().add(particle);
            
            //Moving it outwards while it fades and shrinks
            TranslateTransition move = new TranslateTransition(Duration.millis(DUST_MILLIS), particle);
            move.setByX(Math.cos(a) * DUST_SPREAD);
            move.setByY(-Math.sin(a) * DUST_RISE);
            
            FadeTransition fade = new FadeTransition(Duration.millis(DUST_MILLIS), particle);
            fade.setFromValue(0.9);
            fade.setToValue(0);
            
            ScaleTransition shrink = new ScaleTransition(Duration.millis(DUST_MILLIS), particle);
            shrink.setToX(0.3);
            shrink.setToY(0.3);
            
            ParallelTransition dustAnimation = new ParallelTransition(move, fade, shrink);
            //Removing the particle once it is gone
            dustAnimation.setOnFinished(event -> {
                groundLevel.getChildren().remove(particle);
                dustParticles.remove(particle);
                dustAnimations.remove(dustAnimation);
            });
            
            dustAnimations.add(dustAnimation);
            dustAnimation.play();
        }
    }
}
