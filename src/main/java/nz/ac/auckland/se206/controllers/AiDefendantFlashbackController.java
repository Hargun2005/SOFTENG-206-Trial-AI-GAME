package nz.ac.auckland.se206.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import nz.ac.auckland.se206.participants.AiDefendantParticipant;
import nz.ac.auckland.se206.puzzles.PuzzleComponent;
import nz.ac.auckland.se206.ui.ButtonUtils;

public class AiDefendantFlashbackController extends BaseFlashbackController {

  // AI Defendant specific FXML elements
  @FXML private ImageView spray;
  @FXML private ImageView sprayPlaceholder;
  @FXML private ImageView particles1;
  @FXML private ImageView particles2;
  @FXML private ImageView particles3;
  @FXML private ImageView particles4;
  @FXML private Label infoText1;
  @FXML private Label infoText2;
  @FXML private Label infoText3;
  @FXML private Label hint;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    // Initialize common flashback controller elements with AI defendant participant
    initializeCommon(new AiDefendantParticipant());

    // Run UI updates on JavaFX Application Thread after scene is loaded
    javafx.application.Platform.runLater(
        () -> {
          if (spray != null) {
            ButtonUtils.applyHoverGlow(spray);
          }
        });
  }

  @Override
  protected void setupPuzzleElements() {
    // Check if all required spray puzzle elements are available before creating puzzle
    if (spray != null
        && sprayPlaceholder != null
        && particles1 != null
        && particles2 != null
        && particles3 != null
        && particles4 != null
        && infoText1 != null
        && infoText2 != null
        && infoText3 != null) {
      // Create arrays for particles and info texts
      ImageView[] particles = {particles1, particles2, particles3, particles4};
      Label[] infoTexts = {infoText1, infoText2, infoText3};
      // Create spray puzzle component with the elements and chat helper
      puzzleComponent =
          currentParticipant.createPuzzleComponent(
              spray, sprayPlaceholder, particles, infoTexts, mainPane, chatHelper, hint);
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
    // Puzzle completion is handled by SprayPuzzleComponent
    System.out.println("Spray puzzle completed successfully");
  }
}
