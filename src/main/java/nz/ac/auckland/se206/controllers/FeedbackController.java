package nz.ac.auckland.se206.controllers;

import java.io.IOException;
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

public class FeedbackController {

  @FXML private TextArea feedbackArea;
  @FXML private ImageView resultCardImageView;
  private boolean loseMode = false;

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

  @FXML
  private void onPlayAgain(ActionEvent event) {
    MainController.hasShownHumanWitnessSlideshow = false;
    MainController.hasShownAiDefendantSlideshow = false;
    MainController.hasShownAiWitnessSlideshow = false;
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
