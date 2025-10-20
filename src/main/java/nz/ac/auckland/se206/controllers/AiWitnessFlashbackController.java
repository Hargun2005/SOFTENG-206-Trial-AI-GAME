package nz.ac.auckland.se206.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import nz.ac.auckland.se206.participants.AiWitnessParticipant;
import nz.ac.auckland.se206.puzzles.PuzzleComponent;
import nz.ac.auckland.se206.ui.ButtonUtils;

public class AiWitnessFlashbackController extends BaseFlashbackController {

  // AI Witness specific FXML elements
  @FXML private Button accessDataPacket;
  @FXML private TextField textInputDataPacket;
  @FXML private AnchorPane llog;
  @FXML private Pane aiWitness;
  @FXML private Rectangle highlightReport;
  @FXML private Text weatherFiles;
  @FXML private Text weatherReport;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    // Set up click handler for the main AI witness pane
    aiWitness.setOnMouseClicked(this::handleMainPaneClick);

    // Prevent clicks from propagating through the log popup
    llog.setOnMouseClicked(
        event -> {
          event.consume();
        });

    // Initialize common flashback controller elements with AI witness participant
    initializeCommon(new AiWitnessParticipant());

    // Apply visual effects after UI is fully loaded
    javafx.application.Platform.runLater(
        () -> {
          if (accessDataPacket != null) {
            ButtonUtils.applyHoverGlow(accessDataPacket);
          }
          if (highlightReport != null) {
            ButtonUtils.applyHoverGlow(highlightReport);
          }
        });
  }

  @Override
  protected void setupPuzzleElements() {
    // Check if all required UI elements are available before creating puzzle
    if (textInputDataPacket != null && accessDataPacket != null && llog != null) {
      // Create passcode puzzle component with specific colour scheme for AI witness
      puzzleComponent =
          currentParticipant.createPuzzleComponent(
              textInputDataPacket, accessDataPacket, "A26GB7", llog, chatHelper);
      // Initialize the puzzle component if creation was successful
      if (puzzleComponent != null) {
        puzzleComponent.initialize();
      }
    }
  }

  @Override
  protected PuzzleComponent getPuzzleComponent() {
    return puzzleComponent;
  }

  private void handleMainPaneClick(MouseEvent event) {
    // Check if the click was outside the popup
    if (llog.isVisible() && !llog.contains(event.getX(), event.getY())) {
      llog.setVisible(false);
      System.out.println("Data packet popup hidden");
    }
  }

  /**
   * Handles showing the data packet popup when the "Decrypt Data Packet/Access Data Packet" button
   * is clicked.
   *
   * @param event the action event
   */
  @FXML
  private void onAccessDataPacket(ActionEvent event) {
    System.out.println("Access Data Packet clicked");
    if (puzzleComponent != null) {
      ((nz.ac.auckland.se206.puzzles.PasscodePuzzleComponent) puzzleComponent).validateInput();
    }
  }

  /**
   * Handles validating the data packet input when the user submits it by pressing enter in the text
   * box.
   *
   * @param event the action event triggered when the user submits the input by pressing enter
   */
  @FXML
  private void onSendInputDataPacket(ActionEvent event) {
    System.out.println("Data Packet input submitted");
    if (puzzleComponent != null) {
      ((nz.ac.auckland.se206.puzzles.PasscodePuzzleComponent) puzzleComponent).validateInput();
    }
  }

  /**
   * Handles the highlight report click to show the weather report.
   *
   * @param event the mouse event
   */
  @FXML
  private void onHighlightReport(MouseEvent event) {
    highlightReport.setVisible(false);
    weatherReport.setVisible(true);
    weatherFiles.setVisible(false);
    if (chatHelper != null) {
      chatHelper.postUserNote("Player clicked the file to view weather report.");
    }
  }
}
