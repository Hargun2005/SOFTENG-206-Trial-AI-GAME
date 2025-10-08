package nz.ac.auckland.se206.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Slider;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import nz.ac.auckland.se206.participants.AiDefendantParticipant;
import nz.ac.auckland.se206.puzzles.PuzzleComponent;

public class AiDefendantFlashbackController extends BaseFlashbackController {

  // AI Defendant specific FXML elements
  @FXML private Button viewRiskAssesment;
  @FXML private AnchorPane riskAssessmentPopup;
  @FXML private Pane aiDefendant;
  @FXML private Slider protocolSlider;
  @FXML private Slider riskSlider;
  @FXML private Slider threatSlider;
  @FXML private ImageView decisionMatrix;

  private boolean announcedAssessmentOnce = false;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    // Set up click handler for the main pane to hide popup when clicking outside
    aiDefendant.setOnMouseClicked(this::handleMainPaneClick);

    // Set up click handler for the popup to prevent it from closing when clicked
    riskAssessmentPopup.setOnMouseClicked(
        event -> {
          event.consume(); // Consume the event so it doesn't bubble up to the main pane
        });

    // Initialize common functionality
    initializeCommon(new AiDefendantParticipant());
  }

  @Override
  protected void setupPuzzleElements() {
    // Check if all required sliders are available before creating puzzle
    if (protocolSlider != null && riskSlider != null && threatSlider != null) {
      // Create array of sliders for the puzzle component
      Slider[] sliders = {protocolSlider, riskSlider, threatSlider};
      // Create slider puzzle component with the three sliders and chat helper
      puzzleComponent =
          currentParticipant.createPuzzleComponent(sliders[0], sliders[1], sliders[2], chatHelper);
      // Initialize puzzle and set up solved callback if creation successful
      if (puzzleComponent != null) {
        puzzleComponent.initialize();
        puzzleComponent.onPuzzleSolved(this::onPuzzleSolved);
      }
    }
  }

  @Override
  protected PuzzleComponent getPuzzleComponent() {
    return puzzleComponent;
  }

  /** Handles puzzle solved event. */
  private void onPuzzleSolved() {
    // Disable sliders and decision matrix to prevent further interaction
    if (decisionMatrix != null) {
      decisionMatrix.setVisible(false);
      decisionMatrix.setDisable(true);
    }
    if (protocolSlider != null) {
      protocolSlider.setVisible(false);
      protocolSlider.setDisable(true);
    }
    if (riskSlider != null) {
      riskSlider.setVisible(false);
      riskSlider.setDisable(true);
    }
    if (threatSlider != null) {
      threatSlider.setVisible(false);
      threatSlider.setDisable(true);
    }
    // Show the risk assessment popup
    showRiskAssessmentPopup();
    if (chatHelper != null) {
      chatHelper.postUserNote(
          "Successfully matched the AI's decision-making parameters, revealing the risk"
              + " assessment");
      // Give the hint only once
      if (!announcedAssessmentOnce) {
        announcedAssessmentOnce = true;
        chatHelper.postAiHint(
            "Emergency override authorised. Parameters matched. Revealing assessment: The decision"
                + " was optimal, neutralising a catastrophic threat with calculated, minimal"
                + " collateral loss.");
      }
    }
  }

  /** Shows the risk assessment popup pane and brings it to front. */
  private void showRiskAssessmentPopup() {
    // Safety check in case called before initialization
    if (riskAssessmentPopup == null) {
      return;
    }
    // Make the popup visible and interactive
    riskAssessmentPopup.setDisable(false);
    riskAssessmentPopup.setManaged(true);
    riskAssessmentPopup.setMouseTransparent(false);
    riskAssessmentPopup.setOpacity(1.0);
    riskAssessmentPopup.setVisible(true);
    // Bring to front on the JavaFX Application Thread
    Platform.runLater(() -> riskAssessmentPopup.toFront());
  }

  /** Hides the popup when clicking outside of it on the main pane. */
  private void handleMainPaneClick(MouseEvent event) {
    // Only hide if the popup is currently visible
    if (!riskAssessmentPopup.isVisible()) {
      return;
    }
    // Check if the click was outside the popup bounds
    javafx.geometry.Point2D localPoint =
        riskAssessmentPopup.sceneToLocal(event.getSceneX(), event.getSceneY());
    boolean clickInside = riskAssessmentPopup.getBoundsInLocal().contains(localPoint);
    // If the click was outside, hide the popup
    if (!clickInside) {
      riskAssessmentPopup.setVisible(false);
      System.out.println("Risk assessment popup hidden");
    }
  }

  @FXML
  private void onViewRiskAssesment(ActionEvent event) {
    System.out.println("View Risk Assessment clicked");
    // Show the risk assessment popup
    showRiskAssessmentPopup();
    // Do not trigger the model here to avoid extra assessment messages
  }
}
