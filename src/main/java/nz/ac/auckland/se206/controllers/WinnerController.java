package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

public class WinnerController {

  @FXML private TextArea chatAreaWinner;

  @FXML
  private void onWinPlayAgain(ActionEvent event) {
    MainController.hasShownHumanWitnessSlideshow = false;
    MainController.hasShownAiDefendantSlideshow = false;
    MainController.hasShownAiWitnessSlideshow = false;
    // Reset all puzzle states for the new game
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
