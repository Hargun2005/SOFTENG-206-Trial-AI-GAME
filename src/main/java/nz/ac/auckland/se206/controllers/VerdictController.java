package nz.ac.auckland.se206.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class VerdictController implements Initializable {

  @FXML private Button sendMessageVerdict;
  @FXML private Button buttonGuilty;
  @FXML private Button buttonNotGuilty;
  @FXML private Button goBackHumanWit;
  @FXML private Label timerVerdict;

  @Override
  public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
    // timerVerdict.setText("00:30");
  }
}
