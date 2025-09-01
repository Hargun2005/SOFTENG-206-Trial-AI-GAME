package nz.ac.auckland.se206.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.util.Duration;

public class TenSecondsWindowController implements Initializable {

  @FXML private Label tenSecondsLabel;
  private Timeline tenSecondTimer;
  private int secondsLeft = 10;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    tenSecondsLabel.setText(String.valueOf(secondsLeft));
    tenSecondTimer =
        new Timeline(
            new KeyFrame(
                Duration.seconds(1),
                e -> {
                  secondsLeft--;
                  tenSecondsLabel.setText(String.valueOf(secondsLeft));
                  if (secondsLeft <= 0) {
                    tenSecondTimer.stop();
                    // If timer runs out, go to lose scene
                    loadLoseScene(tenSecondsLabel);
                  }
                }));
    tenSecondTimer.setCycleCount(10);
    tenSecondTimer.play();
  }

  @FXML
  private void onGuiltyPressed(javafx.event.ActionEvent event) {
    tenSecondTimer.stop();
    loadWinScene(event.getSource());
  }

  @FXML
  private void onNotGuiltyPressed(javafx.event.ActionEvent event) {
    tenSecondTimer.stop();
    loadLoseScene(event.getSource());
  }

  private void loadWinScene(Object source) {
    try {
      javafx.scene.Parent root =
          javafx.fxml.FXMLLoader.load(getClass().getResource("/fxml/winner.fxml"));
      javafx.stage.Stage stage =
          (javafx.stage.Stage) ((javafx.scene.Node) source).getScene().getWindow();
      javafx.scene.Scene scene = new javafx.scene.Scene(root);
      stage.setScene(scene);
      stage.show();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * Loads the lose scene when the user runs out of time or selects the wrong option.
   *
   * <p>This method attempts to switch the current stage to the lose.fxml scene. It determines the
   * stage from the provided source object, which can be either a Node (e.g., Button) or a Label
   * (for timer expiry). If the stage cannot be found, it logs an error and does not attempt to
   * switch scenes.
   *
   * <p>Steps: 1. Load the lose.fxml file as the new scene root. 2. Determine the current stage from
   * the source object's scene. 3. If a valid stage is found, set the new scene and show it. 4. If
   * any step fails, log a clear error message.
   *
   * @param source The event source or label used to find the current stage.
   */
  private void loadLoseScene(Object source) {
    try {
      // Step 1: Load the lose.fxml file
      javafx.scene.Parent root =
          javafx.fxml.FXMLLoader.load(getClass().getResource("/fxml/lose.fxml"));
      javafx.stage.Stage stage = null;
      // Step 2: Determine the stage from the source (Node or Label)
      if (source instanceof javafx.scene.Node) {
        javafx.scene.Scene scene = ((javafx.scene.Node) source).getScene();
        if (scene != null) {
          stage = (javafx.stage.Stage) scene.getWindow();
        }
      } else if (source instanceof Label) {
        javafx.scene.Scene scene = ((Label) source).getScene();
        if (scene != null) {
          stage = (javafx.stage.Stage) scene.getWindow();
        }
      }
      // Step 3: If stage is found, set and show the new scene
      if (stage == null) {
        System.err.println(
            "[TenSecondsWindowController] Could not get stage: source has no scene/window.");
        return;
      }
      javafx.scene.Scene newScene = new javafx.scene.Scene(root);
      stage.setScene(newScene);
      stage.show();
    } catch (Exception e) {
      // Step 4: Log any exceptions that occur during scene switching
      e.printStackTrace();
    }
  }
}
