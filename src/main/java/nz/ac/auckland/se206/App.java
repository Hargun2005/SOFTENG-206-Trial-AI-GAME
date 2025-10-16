package nz.ac.auckland.se206;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

// import nz.ac.auckland.se206.speech.TextToSpeech;

/**
 * This is the entry point of the JavaFX application. This class initializes and runs the JavaFX
 * application.
 */
public class App extends Application {

  private static Scene scene;

  /**
   * The main method that launches the JavaFX application.
   *
   * @param args the command line arguments
   */
  public static void main(final String[] args) {
    launch();
  }

  /**
   * Sets the root of the scene to the specified FXML file.
   *
   * @param fxml the name of the FXML file (without extension)
   * @throws IOException if the FXML file is not found
   */
  public static void setRoot(String fxml) throws IOException {
    scene.setRoot(loadFxml(fxml));
  }

  /**
   * Loads the FXML file and returns the associated node. The method expects that the file is
   * located in "src/main/resources/fxml".
   *
   * @param fxml the name of the FXML file (without extension)
   * @return the root node of the FXML file
   * @throws IOException if the FXML file is not found
   */
  private static Parent loadFxml(final String fxml) throws IOException {
    return new FXMLLoader(App.class.getResource("/fxml/" + fxml + ".fxml")).load();
  }

  /**
   * This method is invoked when the application starts. It loads and shows the "startgame" scene.
   *
   * @param stage the primary stage of the application
   * @throws IOException if the "src/main/resources/fxml/startgame.fxml" file is not found
   */
  @Override
  public void start(final Stage stage) throws IOException {
    // Uncomment the code below to generate and download new introduction audio.
    // The intro String can be altered to change the audio content.
    // String intro =
    //     "An agricultural AI sprayed pesticide. The neighbouring organic farm was affected. As"
    //         + " adjudicator, your role is to uncover the truth, "
    //         + " hear from witnesses, and decide if "
    //         + " ethical boundaries were crossed.";
    // TextToSpeech.downloadAudio(intro);

    Parent root = loadFxml("startgame");
    scene = new Scene(root);
    stage.setScene(scene);
    stage.setResizable(false);
    stage.setMinWidth(1000);
    stage.setMinHeight(675);
    stage.show();
    root.requestFocus();
  }
}
