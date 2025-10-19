package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import nz.ac.auckland.se206.ui.ButtonUtils;

public class StartPageController implements Initializable {

  @FXML private Button startButton;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    // Apply button click effects
    javafx.application.Platform.runLater(
        () -> {
          if (startButton != null) {
            ButtonUtils.applyClickEffects(startButton);
          }
        });
  }

  /**
   * This method is called when the Start button is clicked. It loads the main.fxml and replaces the
   * current scene.
   */
  @FXML
  private void onStartButtonAction(ActionEvent event) {
    System.out.println("Start button clicked!"); // Debug output
    // Reset the global timer so it starts fresh every game
    GlobalTimerManager.getInstance().resetTimer();

    // Clear all chat history for a fresh start
    ChatHistoryManager.getInstance().clearAllHistory();

    try {
      // Load the FXML file for the new scene
      Parent root = FXMLLoader.load(getClass().getResource("/fxml/main.fxml"));

      // Get the current stage (window) from the event source
      Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

      // Create a new scene with the loaded FXML content
      Scene scene = new Scene(root);

      // Set the new scene on the stage
      stage.setScene(scene);
      stage.show();

      System.out.println("Successfully navigated to main page!"); // Debug output

    } catch (IOException e) {
      System.err.println("Failed to load the intropage.fxml file.");
      e.printStackTrace();
    }
  }
}
