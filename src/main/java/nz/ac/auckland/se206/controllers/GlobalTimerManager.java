package nz.ac.auckland.se206.controllers;

import java.util.ArrayList;
import java.util.List;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.util.Duration;

/**
 * Global timer manager that maintains a consistent countdown across all scenes. This ensures the
 * timer continues running even when switching between pages.
 */
public class GlobalTimerManager {

  // 5. static fields
  private static GlobalTimerManager instance;

  // 6. static methods
  /**
   * Gets the singleton instance of the GlobalTimerManager.
   *
   * @return the GlobalTimerManager instance
   */
  public static GlobalTimerManager getInstance() {
    if (instance == null) {
      instance = new GlobalTimerManager();
    }
    return instance;
  }

  // 7. instance fields
  private int currentTime = 5; // Starting time in seconds
  private Timeline timeline;
  private List<Label> timerLabels = new ArrayList<>();
  private boolean isRunning = false;

  // 8. constructors
  /** Constructs a new GlobalTimerManager and initializes the timer. */
  private GlobalTimerManager() {
    initializeTimer();
  }

  // 9. instance methods
  /**
   * Registers a timer label to be updated when the time changes.
   *
   * @param label the label to register
   */
  public void registerTimerLabel(Label label) {
    if (label != null && !timerLabels.contains(label)) {
      timerLabels.add(label);
      label.setText(formatTime(currentTime)); // Set initial value in MM:SS format
    }
  }

  /**
   * Unregisters a timer label when it's no longer needed.
   *
   * @param label the label to unregister
   */
  public void unregisterTimerLabel(Label label) {
    timerLabels.remove(label);
  }

  /** Starts the timer countdown. */
  public void startTimer() {
    if (!isRunning && currentTime > 0) {
      updateAllLabels(); // Update labels immediately before starting
      timeline.play();
      isRunning = true;
      System.out.println("Global timer started at: " + currentTime);
    }
  }

  /** Stops the timer countdown. */
  public void stopTimer() {
    if (isRunning) {
      timeline.stop();
      isRunning = false;
      System.out.println("Global timer stopped at: " + currentTime);
    }
  }

  /** Resets the timer back to 120 seconds. */
  public void resetTimer() {
    stopTimer();
    currentTime = 120;
    updateAllLabels();
    System.out.println("Global timer reset to: " + currentTime);
  }

  /**
   * Gets the current time remaining.
   *
   * @return current time in seconds
   */
  public int getCurrentTime() {
    return currentTime;
  }

  /**
   * Checks if the timer is currently running.
   *
   * @return true if timer is running, false otherwise
   */
  public boolean isRunning() {
    return isRunning;
  }

  /** Sets up the timer with a 1-second interval. */
  private void initializeTimer() {
    timeline =
        new Timeline(
            new KeyFrame(
                Duration.seconds(1),
                e -> {
                  if (currentTime > 0) {
                    currentTime--;
                    updateAllLabels();
                  } else {
                    stopTimer();
                    handleTimeUp();
                  }
                }));
    timeline.setCycleCount(Timeline.INDEFINITE);
  }

  /** Updates all registered timer labels with the current time. */
  private void updateAllLabels() {
    String formattedTime = formatTime(currentTime);
    // Remove labels that are no longer valid (garbage collected scenes)
    timerLabels.removeIf(
        label -> {
          try {
            label.setText(formattedTime);
            return false; // Keep this label
          } catch (Exception e) {
            return true; // Remove this label (scene was disposed)
          }
        });
  }

  /**
   * Formats time in seconds to MM:SS format.
   *
   * @param seconds the time in seconds
   * @return formatted time string (e.g., "2:00", "1:30", "0:05")
   */
  private String formatTime(int seconds) {
    int minutes = seconds / 60;
    int remainingSeconds = seconds % 60;
    return String.format("%d:%02d", minutes, remainingSeconds);
  }

  /**
   * Handles what happens when the timer reaches zero.
   *
   * <p>This method is called when the global timer counts down to 0. It is responsible for
   * switching the current scene to the verdict window, where the user gets a final chance to make a
   * decision. The method runs on the JavaFX Application Thread using Platform.runLater to ensure
   * thread safety.
   *
   * <p>Steps: 1. Check if any timer labels are registered (used to find the current stage). 2. Find
   * a label that is attached to a visible scene and window. 3. If a valid stage is found, load the
   * verdict.fxml and switch the scene. 4. If any step fails, log a clear error message and do not
   * attempt to switch scenes.
   */
  private void handleTimeUp() {
    System.out.println("Time's up! Timer reached 0.");
    // Ensure UI changes are made on the JavaFX Application Thread
    javafx.application.Platform.runLater(
        () -> {
          try {
            // Step 1: Check if any timer labels are registered
            if (timerLabels.isEmpty()) {
              System.err.println(
                  "[GlobalTimerManager] No timer labels registered, cannot switch scene.");
              return;
            }
            // Step 2: Find a label with a valid scene and window
            Label anyLabel = null;
            for (Label label : timerLabels) {
              if (label != null
                  && label.getScene() != null
                  && label.getScene().getWindow() != null) {
                anyLabel = label;
                break;
              }
            }
            if (anyLabel == null) {
              System.err.println(
                  "[GlobalTimerManager] No timer label with valid scene/window, cannot switch"
                      + " scene.");
              return;
            }
            // Step 3: Get the current stage from the label's scene
            javafx.scene.Scene currentScene = anyLabel.getScene();
            javafx.stage.Stage stage = (javafx.stage.Stage) currentScene.getWindow();
            if (stage == null) {
              System.err.println("[GlobalTimerManager] Stage is null, cannot switch scene.");
              return;
            }
            // if current scene is already verdict, stay in verdict and call the initializeTimer
            // method from VerdictController
            if (currentScene.getRoot().getClass().getSimpleName().equals("VerdictController")) {
              System.out.println(
                  "[GlobalTimerManager] Already in Verdict scene, not switching to Verdict.");

              // Call initializeTimer method from VerdictController to re-register the timer label
              VerdictController verdictController = (VerdictController) currentScene.getUserData();
              if (verdictController != null) {
                verdictController.initializeTimer();
              } else {
                System.err.println(
                    "[GlobalTimerManager] VerdictController instance is null, cannot re-register"
                        + " timer label.");
              }
              return;
            } else {
              System.out.println(
                  "[GlobalTimerManager] Switching to Verdict scene due to timer reaching 0.");
              // Step 4: Load the verdict.fxml file
              javafx.scene.Parent root =
                  javafx.fxml.FXMLLoader.load(getClass().getResource("/fxml/verdict.fxml"));
              javafx.scene.Scene newScene = new javafx.scene.Scene(root);
              stage.setScene(newScene);
              stage.show();
              // Store the controller instance in the scene's user data for later access
              newScene.setUserData(
                  (VerdictController) newScene.getRoot().getProperties().get("controller"));
              System.out.println("[GlobalTimerManager] Switched to Verdict scene successfully.");
            }

          } catch (Exception e) {
            // Log any exceptions that occur during scene switching
            System.err.println("Failed to load verdict.fxml: " + e.getMessage());
            e.printStackTrace();
          }
        });
  }
}
