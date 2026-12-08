package com.mycompany.kinetix;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.animation.Animation;
import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class FreeFallController implements Initializable {
    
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
    private Label heightValue;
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
    @FXML
    private Rectangle building1;
    @FXML
    private Rectangle building2;
    @FXML
    private Rectangle building1Window;
    @FXML        
    private Rectangle building2Window;
    @FXML
    private Line vLine1;
    @FXML
    private Line vLine2;
    @FXML
    private Line vLine3;
    @FXML
    private Line hLine1;
    @FXML
    private Line hLine2;
    @FXML
    private Line hLine3;
    @FXML
    private Line hLine4;
    @FXML
    private Line hLine5;
    @FXML
    private Line hLine6;
    @FXML
    private Line hLine7;
    @FXML
    private Line hLine8;
    @FXML
    private Line hLine9;
    @FXML
    private Line hLine10;
    @FXML
    private Line hLine11;
    @FXML
    private Line hLine12;
    @FXML
    private Line hLine13;
    @FXML
    private Line hLine14;
    @FXML
    private Line hLine15;
    @FXML
    private Line hLine16;
    @FXML
    private Line hLine17;
    @FXML
    private Line hLine18;
    @FXML
    private Circle cloudCircle1;
    @FXML
    private Circle cloudCircle2;
    @FXML
    private Circle cloudCircle3;
    @FXML
    private Circle cloudCircle4;
    @FXML
    private Circle cloudCircle5;
    @FXML
    private Circle cloudCircle6;
    @FXML
    private Circle cloudCircle7;
    @FXML
    private Circle cloudCircle8;
    @FXML
    private Circle cloudCircle9;
    @FXML
    private Circle cloudCircle10;
    @FXML
    private Circle cloudCircle11;
    @FXML
    private Circle cloudCircle12;
    @FXML
    private Rectangle antenna1;
    @FXML
    private Rectangle antenna2;
    @FXML
    private Ellipse outerDish1;
    @FXML
    private Ellipse outerDish2;
    @FXML
    private Ellipse outerDish3;
    @FXML
    private Ellipse outerDish4;
    @FXML
    private Ellipse innerDish1;
    @FXML
    private Ellipse innerDish2;
    @FXML
    private Ellipse innerDish3;
    @FXML
    private Ellipse innerDish4;
    @FXML
    private ImageView kinetixLogoView;
    @FXML
    private Rectangle moonFlag;
    @FXML
    private Rectangle moonFlagpole;
    @FXML
    private ImageView moonFlagView;
    @FXML
    private Circle earth;
    @FXML
    private Circle land1;
    @FXML
    private Circle land2;
    @FXML
    private Circle land3;
    @FXML
    private Circle land4;
    @FXML
    private Circle land5;
    @FXML
    private Circle land6;
    @FXML
    private Ellipse cloud1;
    @FXML
    private Ellipse cloud2;
    @FXML
    private Ellipse cloud3;
    @FXML
    private Ellipse cloud4;
    @FXML
    private Ellipse cloud5;
    @FXML
    private Circle sun;
    @FXML
    private Polygon marsMountains;
    @FXML
    private Group earthObjectsGroup;
    @FXML
    private Group moonObjectsGroup;
    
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
    
    private MediaPlayer bounceSound;
    
    private Button[] buttons = new Button[3];
    
    private Label[] infoLabels = new Label[3];
    
    @FXML
    private void startButtonPressed(ActionEvent event) {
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
        buttons[0] = startBtn;
        buttons[1] = resetBtn;
        buttons[2] = exitBtn;
        
        infoLabels[0] = heightInfo;
        infoLabels[1] = velocityInfo;
        infoLabels[2] = accelerationInfo;
        
        // Link to the sound: https://pixabay.com/sound-effects/search/ball%20bounce/
        URL soundLink = getClass().getResource("/com/mycompany/kinetix/sounds/bounce.mp3");
        
        if (soundLink != null) {
            Media media = new Media(soundLink.toExternalForm());
            bounceSound = new MediaPlayer(media);
        }
        
        
        heightValue.textProperty().bind(heightSlider.valueProperty().asString("%.1fm"));
        //Binding the height slider to its label and saving the chosen height
        heightValue.textProperty().bind(heightSlider.valueProperty().asString("%.1f m"));
        heightSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            height = newValue.doubleValue();
        });
        
        earthObjectsGroup.getChildren().addAll(building1, building2, building1Window, building2Window, vLine1, vLine2, vLine3, 
                hLine1, hLine2, hLine3, hLine4, hLine5, hLine6, hLine7, hLine8, hLine9, hLine10, hLine11, hLine12, hLine13, 
                hLine14, hLine15, hLine16, hLine17, hLine18, cloudCircle1, cloudCircle2, cloudCircle3, cloudCircle4, cloudCircle5, 
                cloudCircle6, cloudCircle7, cloudCircle8, cloudCircle9, cloudCircle10, cloudCircle11, cloudCircle12, antenna1,
                antenna2, outerDish1, outerDish2, outerDish3, outerDish4, innerDish1, innerDish2, innerDish3, innerDish4, kinetixLogoView);
        
        moonObjectsGroup.getChildren().addAll(moonFlag, moonFlagpole, moonFlagView, earth, land1, land2, land3, land4, land5, land6,
                cloud1, cloud2, cloud3, cloud4, cloud5);
        
        //Updating the info labels while the object falls
        freeFallObject.translateYProperty().addListener(change -> {
            //Height
            currentHeight = (freeFallObject.getTranslateY() / -10);
            String currentHeightText = "" + currentHeight;
            if (currentHeight >= 10) {
                currentHeightText = currentHeightText.substring(0, 4);
            } else if (currentHeight == 0) {
                currentHeightText = "0";
                bounceSound.stop();
                bounceSound.seek(Duration.ZERO);
                bounceSound.play();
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
                earthObjectsGroup.setVisible(true);
                moonObjectsGroup.setVisible(false);
                sun.setVisible(true);
                marsMountains.setVisible(false);
                root.setStyle("");
                for (int a = 0; a < 3; a++) {
                    buttons[a].getStyleClass().remove("free-fall-button-moon");
                    buttons[a].getStyleClass().remove("free-fall-button-mars");
                    buttons[a].getStyleClass().add("free-fall-button");
                }              
                fieldsBox.getStyleClass().remove("free-fall-box-moon");
                fieldsBox.getStyleClass().remove("free-fall-box-mars");
                fieldsBox.getStyleClass().add("free-fall-box");
                for (int a = 0; a < 3; a++) {
                    infoLabels[a].setStyle("");
                }
                heightSlider.lookup(".track").setStyle("-fx-background-color: #b3dcff;");
                freeFallObject.setStrokeWidth(0);
            } else if (moonRadioBtn.isSelected()) {
                acceleration = MechanicsUtility.MOON_GRAVITY_CONSTANT;
                earthObjectsGroup.setVisible(false);
                moonObjectsGroup.setVisible(true);
                sun.setVisible(true);
                marsMountains.setVisible(false);
                root.setStyle("-fx-background-color: black;");
                for (int a = 0; a < 3; a++) {
                    buttons[a].getStyleClass().remove("free-fall-button");
                    buttons[a].getStyleClass().remove("free-fall-button-mars");
                    buttons[a].getStyleClass().add("free-fall-button-moon");
                }              
                fieldsBox.getStyleClass().remove("free-fall-box");
                fieldsBox.getStyleClass().remove("free-fall-box-mars");
                fieldsBox.getStyleClass().add("free-fall-box-moon");
                for (int a = 0; a < 3; a++) {
                    infoLabels[a].setStyle("-fx-text-fill: white;");
                }
                heightSlider.lookup(".track").setStyle("-fx-background-color: #f0f0f0;");
                freeFallObject.setStrokeWidth(2);
            } else {
                acceleration = MechanicsUtility.MARS_GRAVITY_CONSTANT;
                earthObjectsGroup.setVisible(false);
                moonObjectsGroup.setVisible(false);
                marsMountains.setVisible(true);
                sun.setVisible(false);
                root.setStyle("-fx-background-color: linear-gradient(to bottom, #ff933a, #9a5c2f);");
                for (int a = 0; a < 3; a++) {
                    buttons[a].getStyleClass().remove("free-fall-button-moon");
                    buttons[a].getStyleClass().remove("free-fall-button");
                    buttons[a].getStyleClass().add("free-fall-button-mars");
                }              
                fieldsBox.getStyleClass().remove("free-fall-box-moon");
                fieldsBox.getStyleClass().remove("free-fall-box");
                fieldsBox.getStyleClass().add("free-fall-box-mars");
                for (int a = 0; a < 3; a++) {
                    infoLabels[a].setStyle("");
                }
                heightSlider.lookup(".track").setStyle("-fx-background-color: #ffeccf;");
                freeFallObject.setStrokeWidth(0);
            }
        });
    }
}
