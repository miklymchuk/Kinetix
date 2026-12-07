package com.mycompany.kinetix;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;

/**
 * FXML Main Menu controller class
 *
 * @author 2540408
 */
public class MainMenu extends PageController implements Initializable {
    
    @FXML
    private Button startBtn;
    @FXML
    private Button exitBtn;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        startBtn.setOnAction(event -> switchScene("selectpage.fxml", startBtn));
        exitBtn.setOnAction(event-> Platform.exit());
    }    
    
}
