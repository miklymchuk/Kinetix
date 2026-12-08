package com.mycompany.kinetix.controller;

import com.mycompany.kinetix.model.MechanicsUtilityModel;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.animation.Animation.Status;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

/**
 * controller for the linear momentum page, where two masses collide and
 * bounce away using conservation of momentum
 * 
 * @author Michael Klymchuk
 */
public class LinearMomentumController extends SimulationController {

    //FXML elements
    @FXML
    private GridPane buttonGrid;

    @FXML
    private GridPane mainGrid;

    @FXML
    private Label massOneLabel;

    @FXML
    private Slider massOneSlider;

    @FXML
    private Label massOneText;

    @FXML
    private Label massOneTitle;

    @FXML
    private HBox massSliderBoxOne;

    @FXML
    private Label massTwoLabel;

    @FXML
    private Slider massTwoSlider;

    @FXML
    private Label massTwoText;

    @FXML
    private Label massTwoTitle;

    @FXML
    private Button pauseBtn;

    @FXML
    private Button resetBtn;


    @FXML
    private BorderPane root;

    @FXML
    private Label simulationTitle;

    @FXML
    private Button startBtn;

    @FXML
    private Label velocityOneLabel;

    @FXML
    private Slider velocityOneSlider;

    @FXML
    private Label velocityOneText;

    @FXML
    private HBox velocitySliderBoxOne;

    @FXML
    private Label velocityTwoLabel;

    @FXML
    private Slider velocityTwoSlider;

    @FXML
    private Label velocityTwoText;
    
    @FXML
    private Circle massOneCircle;
    
    @FXML
    private Circle massTwoCircle;
    
    @FXML
    private Label massOneCircleLabel;
    
    @FXML
    private Label massTwoCircleLabel;
    
    @FXML
    private Group massOneGroup;
    
    @FXML
    private Group massTwoGroup;
    
    //Values of the two masses, taken from the sliders
    private double massOne;
    
    private double velocityOne;
    
    private double massOneTime;
    
    private double massTwoTime;
    
    private double massTwo;
    
    private double velocityTwo;
    
    private double momentumOne;
    
    private double momentumTwo;
    
    //Movement of the masses before the collision
    private TranslateTransition massOnePreCollisionTransition;
    
    private TranslateTransition massTwoPreCollisionTransition;
    
    private ParallelTransition preCollisionTransition;
    
    //Movement of the masses after the collision
    private TranslateTransition massOnePostCollisionTransition;
    
    private TranslateTransition massTwoPostCollisionTransition;
    
    private ParallelTransition postCollisionTransition;
    
    //Whether the masses already collided
    private Boolean postCollision;
    
    private MediaPlayer collisionSound;
    
    /**
     * starts the two masses moving towards each other
     */
    @Override
    public void play() {       
        //Not starting if nothing moves or if the masses are already moving
        if ((velocityOne == 0 && velocityTwo == 0) || preCollisionTransition.getStatus() == Status.RUNNING || preCollisionTransition.getStatus() == Status.PAUSED || postCollisionTransition.getStatus() == Status.RUNNING || postCollisionTransition.getStatus() == Status.PAUSED) {
            return;
        }
        
        //Calculating the momentum of each mass
        momentumOne = MechanicsUtilityModel.momentum(massOne, velocityOne);
        momentumTwo = MechanicsUtilityModel.momentum(massTwo, velocityTwo);
        
        //Setting how long each mass takes to travel according to its speed
        massOneTime = MechanicsUtilityModel.timeFromVelocity(20, velocityOne);
        massOnePreCollisionTransition.setDuration(Duration.seconds(massOneTime));
        
        massTwoTime = MechanicsUtilityModel.timeFromVelocity(20, velocityTwo);
        if (massTwoTime < 0) {
            massTwoTime*=-1;
        }
        massTwoPreCollisionTransition.setDuration(Duration.seconds(massTwoTime));
        
        //Locking the sliders while the masses move
        massOneSlider.setDisable(true);
        velocityOneSlider.setDisable(true);
        massTwoSlider.setDisable(true);
        velocityTwoSlider.setDisable(true);
        preCollisionTransition.play();
    }
    
    /**
     * pauses the masses, or continues them if they were paused, and changes the text of the pause button
     */
    @Override
    public void pause() {
        //Pausing or continuing, depending on if the masses collided yet
        if (postCollision == false && preCollisionTransition.getStatus() == Status.RUNNING) {
            preCollisionTransition.pause();
            pauseBtn.setText("Play");
        } else if (postCollision == false && preCollisionTransition.getStatus() == Status.PAUSED) {
            preCollisionTransition.playFrom(preCollisionTransition.getCurrentTime());
            pauseBtn.setText("Pause");
        } else if (postCollision == true && postCollisionTransition.getStatus() == Status.RUNNING) {
            postCollisionTransition.pause();
            pauseBtn.setText("Play");
        } else if (postCollision == true && postCollisionTransition.getStatus() == Status.PAUSED) {
            postCollisionTransition.playFrom(postCollisionTransition.getCurrentTime());
            pauseBtn.setText("Pause");
        }
    }
    
    /**
     * puts the masses and the sliders back to the start
     */
    @Override
    public void reset() {
        //Stopping the masses
        preCollisionTransition.stop();
        postCollisionTransition.stop();

        //Unlocking the sliders and putting the masses back
        massOneSlider.setDisable(false);
        velocityOneSlider.setDisable(false);
        massTwoSlider.setDisable(false);
        velocityTwoSlider.setDisable(false);
        massOneGroup.setTranslateX(0);
        massTwoGroup.setTranslateX(0);
        //Getting the velocities from the sliders again, mass two moves to the left
        velocityOne = velocityOneSlider.getValue();
        velocityTwo = velocityTwoSlider.getValue();
        if (velocityTwo > 0) {
            velocityTwo*=-1;
        }
        pauseBtn.setText("Pause");
        postCollision = false;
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
     * sets up the sliders, the masses and the collision detection
     *
     * @param url the location used to resolve relative paths
     * @param rb the resources used to localize the root object
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        //Starting values
        massOne = 1;
        massTwo = 1;
        velocityOne = 0;
        velocityTwo = 0;
        
        //Link to the sound: https://pixabay.com/sound-effects/search/pool%20ball/
        URL soundLink = getClass().getResource("/com/mycompany/kinetix/sounds/collision.mp3");
        
        if (soundLink != null) {
            Media media = new Media(soundLink.toExternalForm());
            collisionSound = new MediaPlayer(media);
        }
        
        //Binding each slider to its text field and saving its value
        massOneText.textProperty().bind(massOneSlider.valueProperty().asString("%.1fkg"));
        massOneSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            massOne = newValue.doubleValue();
            
            String massOneString = massOne + "";
            
            if (massOne == 10) {
                massOneCircleLabel.setText("Mass: " + massOneString.substring(0, 4) + "kg");
            } else {
                massOneCircleLabel.setText("Mass: " + massOneString.substring(0, 3) + "kg");
            }
        });
        
        velocityOneText.textProperty().bind(velocityOneSlider.valueProperty().asString("%.1fm/s"));
        velocityOneSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            velocityOne = newValue.doubleValue();
        });
        
        massTwoText.textProperty().bind(massTwoSlider.valueProperty().asString("%.1fkg"));
        massTwoSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            massTwo = newValue.doubleValue();
            
            String massTwoString = massTwo + "";
            
            if (massTwo == 10) {
                massTwoCircleLabel.setText("Mass: " + massTwoString.substring(0, 4) + "kg");
            } else {
                massTwoCircleLabel.setText("Mass: " + massTwoString.substring(0, 3) + "kg");
            }
        });
        
        velocityTwoText.textProperty().bind(velocityTwoSlider.valueProperty().asString("%.1fm/s"));
        velocityTwoSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            velocityTwo = newValue.doubleValue();
            if (velocityTwo > 0) {
                velocityTwo*=-1;
            }
        });
        
        //Putting each circle and its label together in a group
        massOneGroup.getChildren().addAll(massOneCircle, massOneCircleLabel);
        massTwoGroup.getChildren().addAll(massTwoCircle, massTwoCircleLabel);
        
        //Building the movements, the duration is set when play is pressed
        massOnePreCollisionTransition = new TranslateTransition(Duration.ZERO, massOneGroup);
        massOnePreCollisionTransition.setToX(2000);
        massOnePreCollisionTransition.setInterpolator(Interpolator.LINEAR);
        
        massTwoPreCollisionTransition = new TranslateTransition(Duration.ZERO, massTwoGroup);
        massTwoPreCollisionTransition.setToX(-2000);
        massTwoPreCollisionTransition.setInterpolator(Interpolator.LINEAR);
        
        massOnePostCollisionTransition = new TranslateTransition(Duration.ZERO, massOneGroup);
        massOnePostCollisionTransition.setToX(2000);
        massOnePostCollisionTransition.setInterpolator(Interpolator.LINEAR);
        
        massTwoPostCollisionTransition = new TranslateTransition(Duration.ZERO, massTwoGroup);
        massTwoPostCollisionTransition.setToX(-2000);
        massTwoPostCollisionTransition.setInterpolator(Interpolator.LINEAR);
        
        //Playing the two masses together
        preCollisionTransition = new ParallelTransition();
        preCollisionTransition.getChildren().addAll(massOnePreCollisionTransition, massTwoPreCollisionTransition);
        postCollisionTransition = new ParallelTransition();
        postCollisionTransition.getChildren().addAll(massOnePostCollisionTransition, massTwoPostCollisionTransition);
        postCollision = false;
        
        //Checking every frame if the masses touched
        massTwoGroup.translateXProperty().addListener(cl -> {
            //Collision: calculating the final velocities and sending the masses away
            if ((massOneCircle.getLayoutX() + massOneGroup.getTranslateX() + 100 > massTwoCircle.getLayoutX() + massTwoGroup.getTranslateX()) && postCollision == false) {
                preCollisionTransition.stop();
                double oldVelocityOne = velocityOne;
                velocityOne = MechanicsUtilityModel.finalVelocity(massOne, velocityOne, massTwo, velocityTwo, momentumTwo);
                velocityTwo = MechanicsUtilityModel.finalVelocity(massTwo, velocityTwo, massOne, oldVelocityOne, momentumOne);
                massOnePostCollisionTransition.setDuration(Duration.seconds(10));
                massTwoPostCollisionTransition.setDuration(Duration.seconds(10));
                double displacementOne = MechanicsUtilityModel.finalPosition(velocityOne, 10) * 100;
                double displacementTwo = MechanicsUtilityModel.finalPosition(velocityTwo, 10) * 100;
                massOnePostCollisionTransition.setToX(massOneGroup.getTranslateX() + displacementOne);
                massTwoPostCollisionTransition.setToX(massTwoGroup.getTranslateX() + displacementTwo);
                //Playing the collision sound from the start
                if (collisionSound != null) {
                    collisionSound.stop();
                    collisionSound.seek(Duration.ZERO);
                    collisionSound.play();
                }
                postCollision = true;
                postCollisionTransition.play();
            }
            
            //End of the post collision movement: putting everything back to the start
            if (postCollisionTransition.getCurrentTime().toString().equals(massTwoPostCollisionTransition.getDuration().toString()) && postCollision == true) {
                massOneSlider.setDisable(false);
                velocityOneSlider.setDisable(false);
                massTwoSlider.setDisable(false);
                velocityTwoSlider.setDisable(false);
                massOneGroup.setTranslateX(0);
                massTwoGroup.setTranslateX(0);
                velocityOne = velocityOneSlider.getValue();
                velocityTwo = velocityTwoSlider.getValue();
                if (velocityTwo > 0) {
                    velocityTwo*=-1;
                }
                postCollision = false;
            }
        });
        
        
    }
}
