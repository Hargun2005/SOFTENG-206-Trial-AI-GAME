package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import javafx.animation.Timeline;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class VerdictController implements Initializable {

  @FXML private Button sendMessageVerdict;
  @FXML private Button buttonGuilty;
  @FXML private Button buttonNotGuilty;
  @FXML private Button goBackVerdict;
  @FXML private Label timerVerdict;
  @FXML private TextField chatInputVerdict;

  private Timeline verdictTimer;
  private int timeLeft = 60;
  private boolean isGuilty = false;
  private boolean isNotGuilty = false;

  @Override
  public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
    GlobalTimerManager.getInstance().registerTimerLabel(timerVerdict);
    buttonGuilty.setDisable(false);
    buttonNotGuilty.setDisable(false);
    // set the userdata to this controller so that the global timer manager can access it
    // when switching to the verdict scene
    // Set the user data after the scene is attached
    javafx.application.Platform.runLater(
        () -> {
          if (timerVerdict.getScene() != null) {
            timerVerdict.getScene().setUserData(this);
          }
        });
  }

  @FXML
  public void onGuilty(javafx.event.ActionEvent event) {
    isGuilty = true;
    isNotGuilty = false;
    buttonGuilty.setDisable(true);
    buttonNotGuilty.setDisable(false);
  }

  @FXML
  public void onNotGuilty(javafx.event.ActionEvent event) {
    isGuilty = false;
    isNotGuilty = true;
    buttonNotGuilty.setDisable(true);
    buttonGuilty.setDisable(false);
  }

  @FXML
  void onChatInputVerdict(javafx.event.ActionEvent event) {
    endTheGame(event);
  }

  @FXML
  public void onSendMessageVerdict(javafx.event.ActionEvent event) {
    endTheGame(event);
  }

  @FXML
  public void onGoBackVerdict(javafx.event.ActionEvent event) {
    try {
      // Load the main.fxml page
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
      Parent root = loader.load();

      // Get the current stage
      Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

      // Set the new scene
      Scene scene = new Scene(root);
      stage.setScene(scene);
      stage.show();

      System.out.println("Successfully navigated back to main page");
    } catch (IOException e) {
      System.err.println("Failed to load main page: " + e.getMessage());
      e.printStackTrace();
    }
  }

  public void initializeTimer() {
    timerVerdict.setText(formatTime(timeLeft));
    verdictTimer =
        new Timeline(
            new javafx.animation.KeyFrame(
                javafx.util.Duration.seconds(1),
                e -> {
                  timeLeft--;
                  timerVerdict.setText(formatTime(timeLeft));
                  if (timeLeft <= 0) {
                    verdictTimer.stop();
                    // If timer runs out, go to lose scene
                    loadLoseScene(timerVerdict);
                  }
                }));
    verdictTimer.setCycleCount(60);
    verdictTimer.play();

    goBackVerdict.setDisable(true); // Disable go back button during verdict phase
  }

  private String formatTime(int seconds) {
    int minutes = seconds / 60;
    int remainingSeconds = seconds % 60;
    return String.format("%d:%02d", minutes, remainingSeconds);
  }

  private void endTheGame(Event event) {
    if (verdictTimer != null) {
      verdictTimer.stop();
    }

    if (chatInputVerdict.getText().isEmpty()) {
      System.out.println("No verdict message entered, automatic loss.");
      loadLoseScene(event.getSource());
      return;
    }
    // check if each character has been interacted with using HasHstory from ChatHistoryManager
    boolean aiDefendantInteracted = ChatHistoryManager.getInstance().hasHistory("AI Defendant");
    boolean aiWitnessInteracted = ChatHistoryManager.getInstance().hasHistory("AI Witness");
    boolean humanWitnessInteracted = ChatHistoryManager.getInstance().hasHistory("Human Witness");

    if (!aiDefendantInteracted || !aiWitnessInteracted || !humanWitnessInteracted) {
      // If not all characters have been interacted with, go to lose scene
      System.out.println("Not all characters interacted with, automatic loss.");
      loadLoseScene(event.getSource());
      return;
    }

    if (isGuilty && !isNotGuilty) {
      loadWinScene(event.getSource());
    } else {
      loadLoseScene(event.getSource());
    }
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
        System.err.println("[VerdictController] Could not get stage: source has no scene/window.");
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
