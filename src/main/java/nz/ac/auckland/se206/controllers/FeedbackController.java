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

  public void setLoseMode(boolean lose) {
    loseMode = lose;
    updateResultImage();
  }

  @FXML
  private void initialize() {
    updateResultImage();
  }

  private void updateResultImage() {
    if (resultCardImageView == null) {
      return;
    }
    String path = loseMode ? "/images/popup/losecard.png" : "/images/popup/wincard.png";
    resultCardImageView.setImage(new Image(getClass().getResourceAsStream(path)));
  }

  public void setVerdictAndRationale(String verdict, String rationale) {
    playerVerdict = verdict;
    playerRationale = rationale == null ? "" : rationale;
    requestFeedbackAsync();
  }

  private void requestFeedbackAsync() {
    if (feedbackArea != null) {
      feedbackArea.setWrapText(true);
      feedbackArea.setEditable(false);
      feedbackArea.setText("Generating feedback...");
    }

    Task<String> task =
        new Task<String>() {
          @Override
          protected String call() throws Exception {
            ApiProxyConfig config = ApiProxyConfig.readConfig();
            String template = loadVerdictTemplate();
            String filled =
                template
                    .replace("{VERDICT_PLACEHOLDER}", playerVerdict == null ? "" : playerVerdict)
                    .replace(
                        "{RATIONALE_PLACEHOLDER}", playerRationale == null ? "" : playerRationale);

            ChatCompletionRequest req =
                new ChatCompletionRequest(config)
                    .setN(1)
                    .setTemperature(0.2)
                    .setTopP(0.5)
                    .setModel(Model.GPT_4_1_MINI)
                    .setMaxTokens(250)
                    .addMessage("system", filled)
                    .addMessage("user", "Provide a concise, constructive evaluation.");

            ChatCompletionResult result = req.execute();
            ChatMessage response = result.getChoices().iterator().next().getChatMessage();
            return response.getContent();
          }

          @Override
          protected void succeeded() {
            String response = getValue();
            if (feedbackArea != null) {
              feedbackArea.setText(response);
            }
          }

          @Override
          protected void failed() {
            if (feedbackArea != null) {
              feedbackArea.setText("Failed to generate feedback.");
            }
            getException().printStackTrace();
          }
        };

    Thread t = new Thread(task);
    t.setDaemon(true);
    t.start();
  }

  private String loadVerdictTemplate() throws Exception {
    try (InputStream is = getClass().getResourceAsStream("/prompts/verdict.txt")) {
      if (is == null) {
        return "";
      }
      return new String(is.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
    }
  }

  @FXML
  private void onPlayAgain(ActionEvent event) {
    MainController.hasShownHumanWitnessSlideshow = false;
    MainController.hasShownAiDefendantSlideshow = false;
    MainController.hasShownAiWitnessSlideshow = false;
    // Reset all puzzle states for the new game in human mechanisim
    GameSession.getInstance().resetSession();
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
