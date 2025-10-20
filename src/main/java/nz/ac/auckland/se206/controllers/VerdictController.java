package nz.ac.auckland.se206.controllers;

import javafx.animation.RotateTransition;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.effect.InnerShadow;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import nz.ac.auckland.se206.ui.ButtonUtils;

public class VerdictController implements Initializable {

  @FXML private Button sendMessageVerdict;
  @FXML private Button buttonGuilty;
  @FXML private Button buttonNotGuilty;
  @FXML private Label timerVerdict;
  @FXML private TextArea chatInputVerdict;
  @FXML private Label instruction;
  @FXML private ImageView gavel;
  @FXML private ImageView guilty;
  @FXML private ImageView notGuilty;

  private Timeline verdictTimer;
  private int timeLeft = 60;
  private boolean isGuilty = false;
  private boolean isNotGuilty = false;
  private int gavelClickCount = 0;

  @Override
  public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
    buttonGuilty.setDisable(false);
    buttonNotGuilty.setDisable(false);
    sendMessageVerdict.setDisable(true);

    // Initialize new 60-second timer
    initializeTimer();

    // Add text change listener to rationale TextArea
    chatInputVerdict
        .textProperty()
        .addListener(
            (observable, oldValue, newValue) -> {
              updateInstructionText();
            });

    // Add mouse press and release handlers for button effects
    buttonGuilty.setOnMousePressed(e -> setInnerShadow(buttonGuilty));
    buttonGuilty.setOnMouseReleased(
        e -> {
          // Button stays disabled until another verdict is selected
        });

    buttonNotGuilty.setOnMousePressed(e -> setInnerShadow(buttonNotGuilty));
    buttonNotGuilty.setOnMouseReleased(
        e -> {
          // Button stays disabled until another verdict is selected
        });

    // Add Enter key handler for TextArea to submit verdict
    chatInputVerdict.setOnKeyPressed(
        event -> {
          if (event.getCode() == KeyCode.ENTER && !event.isShiftDown()) {
            // Only submit if there's text and a verdict has been selected
            if (!chatInputVerdict.getText().trim().isEmpty() && (isGuilty || isNotGuilty)) {
              // Prevent the Enter from adding a new line
              event.consume();
              // Trigger the same action as the send button
              endTheGame(chatInputVerdict);
            } else {
              // Prevent the Enter from adding a new line even when not submitting
              event.consume();
            }
          }
        });

    javafx.application.Platform.runLater(
        () -> {
          if (timerVerdict.getScene() != null) {
            timerVerdict.getScene().setUserData(this);
          }
          ButtonUtils.applyHoverGlow(buttonGuilty);
          ButtonUtils.applyHoverGlow(buttonNotGuilty);
          applyHoverGlowToImageView(sendMessageVerdict, gavel);
        });
  }

  /** Applies a glowing effect to an ImageView when hovering over its associated Button. */
  private void applyHoverGlowToImageView(Button button, ImageView imageView) {
    // Return early if either component is null
    if (button == null || imageView == null) {
      return;
    }

    // Create and configure the glow effect with a warm yellow color
    javafx.scene.effect.DropShadow glow = new javafx.scene.effect.DropShadow();
    glow.setHeight(50.0);
    glow.setWidth(50.0);
    glow.setRadius(24.5);
    glow.setSpread(0.5);
    glow.setColor(javafx.scene.paint.Color.rgb(255, 212, 94));

    // Add hover listeners to apply/remove the glow effect
    button.setOnMouseEntered(e -> imageView.setEffect(glow));
    button.setOnMouseExited(e -> imageView.setEffect(null));
  }

  @FXML
  private void onPressGuilty(javafx.event.ActionEvent event) {
    isGuilty = true;
    isNotGuilty = false;
    buttonGuilty.setDisable(true);
    buttonNotGuilty.setDisable(false);

    // Change effects - guilty button to inner shadow, not guilty button back to drop shadow
    setInnerShadow(buttonGuilty);
    removeInnerShadow(buttonNotGuilty);

    // Change colors - guilty to green, not guilty back to default
    buttonGuilty.setStyle(
        "-fx-background-color:rgb(134, 186, 169); -fx-background-radius: 10; -fx-scale-x: 1.0;"
            + " -fx-scale-y: 1.0; -fx-opacity: 1.0;");
    buttonGuilty.setTextFill(Color.web("#558273"));

    buttonNotGuilty.setStyle(
        "-fx-background-color: #FFDE8B; -fx-background-radius: 10; -fx-scale-x: 1.0; -fx-scale-y:"
            + " 1.0; -fx-opacity: 1.0;");
    buttonNotGuilty.setTextFill(Color.web("#ed981a"));

    // Reset gavel click counter when verdict changes
    gavelClickCount = 0;
    updateInstructionText();
  }

  private void removeInnerShadow(Button button) {
    if (button == null) {
      return;
    }
    button.setEffect(null);
  }

  @FXML
  private void onPressNotGuilty(javafx.event.ActionEvent event) {
    isGuilty = false;
    isNotGuilty = true;
    buttonNotGuilty.setDisable(true);
    buttonGuilty.setDisable(false);

    // Change effects - not guilty button to inner shadow, guilty button back to drop shadow
    setInnerShadow(buttonNotGuilty);
    removeInnerShadow(buttonGuilty);
    // Change colors - not guilty to red, guilty back to default
    buttonNotGuilty.setStyle(
        "-fx-background-color:rgb(255, 181, 152); -fx-background-radius: 10; -fx-scale-x: 1.0;"
            + " -fx-scale-y: 1.0; -fx-opacity: 1.0;");
    buttonNotGuilty.setTextFill(Color.web("#EF6129"));

    buttonGuilty.setStyle(
        "-fx-background-color: #FFDE8B; -fx-background-radius: 10; -fx-scale-x: 1.0; -fx-scale-y:"
            + " 1.0; -fx-opacity: 1.0;");
    buttonGuilty.setTextFill(Color.web("#ed981a"));

    // Reset gavel click counter when verdict changes
    gavelClickCount = 0;
    updateInstructionText();
  }

  @FXML
  private void onChatInputVerdict(javafx.event.ActionEvent event) {
    endTheGame(event.getSource());
  }

  @FXML
  private void onSendMessageVerdict(javafx.event.ActionEvent event) {
    gavelClickCount++;

    // Animate gavel rotation on every click
    animateGavel();

    if (gavelClickCount < 3) {
      // Still counting clicks — nothing to do yet
      return;
    }

    // Third click — delay scene transition to allow animation to complete
    Timeline delayTimer =
        new Timeline(
            new javafx.animation.KeyFrame(
                Duration.millis(400), e -> endTheGame(event.getSource())));
    delayTimer.play();
  }

  public void initializeTimer() {
    timerVerdict.setText(formatTime(timeLeft));
    verdictTimer =
        new Timeline(
            new javafx.animation.KeyFrame(
                Duration.seconds(1),
                e -> {
                  timeLeft--;
                  timerVerdict.setText(formatTime(timeLeft));
                  if (timeLeft <= 0) {
                    verdictTimer.stop();
                    // If timer runs out, submit the current verdict (which may be empty)
                    endTheGame(timerVerdict);
                  }
                }));
    verdictTimer.setCycleCount(60);
    verdictTimer.play();
  }

  private String formatTime(int seconds) {
    int minutes = seconds / 60;
    int remainingSeconds = seconds % 60;
    return String.format("%d:%02d", minutes, remainingSeconds);
  }

  private void updateInstructionText() {
    if (instruction == null) {
      return;
    }

    boolean hasVerdict = isGuilty || isNotGuilty;
    boolean hasRationale = !chatInputVerdict.getText().trim().isEmpty();

    // Update prompt text based on verdict selection
    if (isGuilty) {
      chatInputVerdict.setPromptText("Why do you think the AI defendant is guilty?");
    } else if (isNotGuilty) {
      chatInputVerdict.setPromptText("Why do you think the AI defendant is not guilty?");
    } else {
      chatInputVerdict.setPromptText("Enter your rationale here...");
    }

    if (hasVerdict && hasRationale) {
      instruction.setText("Hit the gavel three times to submit your verdict");
      sendMessageVerdict.setDisable(false);
    } else {
      instruction.setText("Make a verdict and enter your rationale");
      sendMessageVerdict.setDisable(true);
    }
  }

  private void animateGavel() {
    if (gavel == null) {
      return;
    }

    RotateTransition rotateTransition = new RotateTransition(Duration.millis(200), gavel);
    rotateTransition.setByAngle(-60); // Anticlockwise rotation
    rotateTransition.setAutoReverse(true); // Return to original position
    rotateTransition.setCycleCount(2); // Go back and forth once
    rotateTransition.play();
  }

  private void setInnerShadow(Button button) {
    // Apply an InnerShadow effect to the given button (no-op if null). Call on the JavaFX
    // Application Thread. This replaces any existing effect.
    if (button == null) {
      return;
    }

    InnerShadow innerShadow = new InnerShadow();
    innerShadow.setColor(Color.color(0, 0, 0, 0.5));
    innerShadow.setRadius(10);
    innerShadow.setOffsetX(2);
    innerShadow.setOffsetY(2);
    button.setEffect(innerShadow);
  }

  private void endTheGame(Object source) {
    // Stop the timer if it's still running
    if (verdictTimer != null) {
      verdictTimer.stop();
    }
    // If no verdict or rationale entered, load lose scene
    if (chatInputVerdict.getText().isEmpty() || (!isGuilty && !isNotGuilty)) {
      System.out.println("No verdict message entered, automatic loss.");
      loadLoseScene(source);
      return;
    }
    // If Guilty selected and Not Guilty not selected, load win scene
    if (isGuilty && !isNotGuilty) {
      loadWinScene(source);
    } else {
      // Otherwise, load lose scene
      loadLoseScene(source);
    }
  }

  /**
   * Loads the win scene when the user selects the correct option.
   *
   * @param source the source object that triggered the win
   */
  private void loadWinScene(Object source) {
    // Load the win scene
    try {
      javafx.fxml.FXMLLoader loader =
          new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/feedback.fxml"));
      javafx.scene.Parent root = loader.load();
      FeedbackController controller = loader.getController();
      // Set win mode and verdict details
      if (controller != null) {
        controller.setLoseMode(false);
        String rationale = chatInputVerdict != null ? chatInputVerdict.getText() : "";
        controller.setVerdictAndRationale("Guilty", rationale);
      }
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
      javafx.fxml.FXMLLoader loader =
          new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/feedback.fxml"));
      javafx.scene.Parent root = loader.load();
      FeedbackController controller = loader.getController();
      if (controller != null) {
        controller.setLoseMode(true);
        if (!isGuilty && !isNotGuilty) {
          controller.setNoVerdict(true);
          controller.setVerdictAndRationale(
              "Loss due to not selecting a verdict",
              "Time expired without selecting Guilty or Not Guilty.");
        } else if (chatInputVerdict.getText().isEmpty()) {
          // If no verdict was entered, specify this as the reason for loss
          controller.setVerdictAndRationale(
              "Loss due to not entering a rationale",
              "Time expired without entering any rationale.");
        } else {
          // Otherwise, use the selected verdict and rationale
          String verdictText = isGuilty && !isNotGuilty ? "Guilty" : "Not Guilty";
          String rationale = chatInputVerdict != null ? chatInputVerdict.getText() : "";
          controller.setVerdictAndRationale(verdictText, rationale);
        }
      }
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
