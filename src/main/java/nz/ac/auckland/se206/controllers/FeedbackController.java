package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import java.io.InputStream;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import nz.ac.auckland.apiproxy.chat.openai.ChatCompletionRequest;
import nz.ac.auckland.apiproxy.chat.openai.ChatCompletionRequest.Model;
import nz.ac.auckland.apiproxy.chat.openai.ChatCompletionResult;
import nz.ac.auckland.apiproxy.chat.openai.ChatMessage;
import nz.ac.auckland.apiproxy.config.ApiProxyConfig;

public class FeedbackController {

  @FXML private TextArea feedbackArea;
  @FXML private ImageView resultCardImageView;
  private boolean loseMode = false;
  private String playerVerdict;
  private String playerRationale;

  /**
   * Sets the lose mode for the feedback display.
   *
   * @param lose whether to display lose mode
   */
  public void setLoseMode(boolean lose) {
    loseMode = lose;
    updateResultImage();
  }

  /** Initializes the controller, updating the result image based on the lose mode. */
  @FXML
  private void initialize() {
    updateResultImage();
  }

  /** Updates the result image based on the lose mode. */
  private void updateResultImage() {
    if (resultCardImageView == null) {
      return;
    }
    // Set the image based on which mode is active
    String path = loseMode ? "/images/popup/losecard.png" : "/images/popup/wincard.png";
    resultCardImageView.setImage(new Image(getClass().getResourceAsStream(path)));
  }

  /**
   * Sets the player's verdict and rationale, then requests feedback asynchronously.
   *
   * @param verdict the player's verdict
   * @param rationale the player's rationale
   */
  public void setVerdictAndRationale(String verdict, String rationale) {
    playerVerdict = verdict;
    playerRationale = rationale == null ? "" : rationale;
    requestFeedbackAsync();
  }

  /** Requests feedback from the language model asynchronously and updates the feedback area. */
  private void requestFeedbackAsync() {
    // Formats the feedback area
    if (feedbackArea != null) {
      feedbackArea.setWrapText(true);
      feedbackArea.setEditable(false);
      feedbackArea.setText("Generating feedback...");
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
                    .setMaxTokens(250)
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
    // Reset all puzzle states for the new game in human mechanisim
    GameSession.getInstance().resetSession();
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
