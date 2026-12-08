
package com.mycompany.kinetix;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * The application is called Kinetix. It is a Mechanics simulation application where
 * multiple concepts where students struggle are visually represented to help
 * them grasp the concepts more. Created by Daniel Savulescu, Paul Djeudo and Michael Klymchuk
 */
public class App extends Application {

    private static Scene scene;
    
    /**
     * starts the application
     * @param stage the stage of the application
     * @throws IOException the IO exception
     */
    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("MainMenu"), 1920, 780);
        stage.setTitle("Kinetix");
        stage.setScene(scene);
        stage.show();
    }
    
    /**
     * loads the FXML file
     * @param fxml the fxml path
     * @throws IOException the IO exception
     */
    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }
    
    /**
     * is the fxml loader
     * @param fxml the fxml path
     * @return loaded fxml file
     * @throws IOException the IO exception
     */
    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }
    
    /**
     * main method to launch
     * @param args launch arguments
     */
    public static void main(String[] args) {
        launch();
    }
    
}
