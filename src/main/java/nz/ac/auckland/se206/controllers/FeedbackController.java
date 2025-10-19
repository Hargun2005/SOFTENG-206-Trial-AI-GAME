package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import java.io.InputStream;
import javafx.animation.TranslateTransition;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.util.Duration;
import nz.ac.auckland.apiproxy.chat.openai.ChatCompletionRequest;
import nz.ac.auckland.apiproxy.chat.openai.ChatCompletionRequest.Model;
import nz.ac.auckland.apiproxy.chat.openai.ChatCompletionResult;
import nz.ac.auckland.apiproxy.chat.openai.ChatMessage;
import nz.ac.auckland.apiproxy.config.ApiProxyConfig;
import nz.ac.auckland.se206.ui.ButtonUtils;

public class FeedbackController {

  @FXML private TextArea feedbackArea;
  @FXML private ImageView owl;
  @FXML private Label feedbackLabel;
  private boolean loseMode = false;
  private boolean noVerdict = false;
  private String playerVerdict;
  private String playerRationale;

  public void setLoseMode(boolean lose) {
    loseMode = lose;
  }

  public boolean isLoseMode() {
    return loseMode;
  }

  public void setNoVerdict(boolean noVerdict) {
    this.noVerdict = noVerdict;
    if (feedbackLabel != null && noVerdict) {
      feedbackLabel.setText("GAME OVER");
    }
  }

  @FXML
  private void initialize() {
    if (owl != null) {
      // Create floating animation for owl character
      TranslateTransition floatAnim = new TranslateTransition(Duration.seconds(2.5), owl);
      floatAnim.setFromY(0);
      floatAnim.setToY(-18);
      floatAnim.setAutoReverse(true);
      // Make the animation loop indefinitely
      floatAnim.setCycleCount(TranslateTransition.INDEFINITE);
      floatAnim.play();
    }
    // Update label if game ended without verdict
    if (noVerdict && feedbackLabel != null) {
      feedbackLabel.setText("GAME OVER");
    }

    // Apply button click effects
    javafx.application.Platform.runLater(
        () -> {
          javafx.scene.control.Button exit =
              (javafx.scene.control.Button) feedbackArea.getScene().lookup("#exit");
          javafx.scene.control.Button playAgain =
              (javafx.scene.control.Button) feedbackArea.getScene().lookup("#playAgain");

          if (exit != null) {
            ButtonUtils.applyClickEffects(exit);
          }
          if (playAgain != null) {
            ButtonUtils.applyClickEffects(playAgain);
          }
        });
  }

  @FXML
  private void onExit(ActionEvent event) {
    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    stage.close();
  }

  /**
   * Sets the player's verdict and rationale, then either displays a timeout message or requests AI
   * feedback depending on whether the verdict was submitted in time.
   *
   * @param verdict The player's verdict on the case
   * @param rationale The player's reasoning for their verdict, empty string if null
   */
  public void setVerdictAndRationale(String verdict, String rationale) {
    playerVerdict = verdict;
    playerRationale = rationale == null ? "" : rationale;
    if (noVerdict) {
      if (feedbackArea != null) {
        feedbackArea.setWrapText(true);
        feedbackArea.setEditable(false);
        // Display timeout message if verdict wasn't submitted in time
        feedbackArea.setText("Time's up! You didn't submit a verdict in time.");
      }
    } else {
      requestFeedbackAsync();
    }
  }

  /** Requests feedback from the language model asynchronously and updates the feedback area. */
  private void requestFeedbackAsync() {
    // Formats the feedback area
    if (feedbackArea != null) {
      feedbackArea.setWrapText(true);
      feedbackArea.setEditable(false);
      feedbackArea.setText("Reading your verdict...");
    }

    // Create a background task to call the API
    Task<String> task =
        new Task<String>() {
          @Override
          protected String call() throws Exception {
            ApiProxyConfig config = ApiProxyConfig.readConfig();
            // Load and fill the verdict prompt template
            String template = loadVerdictTemplate();
            String filled =
                template
                    .replace("{VERDICT_PLACEHOLDER}", playerVerdict == null ? "" : playerVerdict)
                    .replace(
                        "{RATIONALE_PLACEHOLDER}", playerRationale == null ? "" : playerRationale);
            // Create and execute the chat completion request
            ChatCompletionRequest req =
                new ChatCompletionRequest(config)
                    .setN(1)
                    .setTemperature(0.2)
                    .setTopP(0.5)
                    .setModel(Model.GPT_4_1_MINI)
                    .setMaxTokens(200)
                    .addMessage("system", filled)
                    .addMessage("user", "Provide a concise, constructive evaluation.");
            // Get the response
            ChatCompletionResult result = req.execute();
            ChatMessage response = result.getChoices().iterator().next().getChatMessage();
            return response.getContent();
          }

          /** Called when the task succeeds, updating the feedback area with the response. */
          @Override
          protected void succeeded() {
            String response = getValue();
            if (feedbackArea != null) {
              feedbackArea.setText(response);
            }
          }

          /** Called when the task fails, updating the feedback area with an error message. */
          @Override
          protected void failed() {
            if (feedbackArea != null) {
              feedbackArea.setText("Failed to generate feedback.");
            }
            getException().printStackTrace();
          }
        };
    // Run the task in a background thread
    Thread t = new Thread(task);
    t.setDaemon(true);
    t.start();
  }

  /**
   * Loads the verdict prompt from resources/prompts/.
   *
   * @return the loaded verdict template
   * @throws Exception if the template cannot be loaded
   */
  private String loadVerdictTemplate() throws Exception {
    try (InputStream is = getClass().getResourceAsStream("/prompts/verdict.txt")) {
      if (is == null) {
        return "";
      }
      return new String(is.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
    }
  }

  /**
   * Handles the play again button click.
   *
   * @param event the action event
   */
  @FXML
  private void onPlayAgain(ActionEvent event) {
    MainController.hasShownHumanWitnessSlideshow = false;
    MainController.hasShownAiDefendantSlideshow = false;
    MainController.hasShownAiWitnessSlideshow = false;

    // Navigate back to the startgame scene
    try {
      Parent root = FXMLLoader.load(getClass().getResource("/fxml/startgame.fxml"));
      Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
      Scene scene = new Scene(root);
      stage.setScene(scene);
      stage.show();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}
