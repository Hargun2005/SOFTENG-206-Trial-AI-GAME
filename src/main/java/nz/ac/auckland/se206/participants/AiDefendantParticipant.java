package nz.ac.auckland.se206.participants;

import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import nz.ac.auckland.se206.controllers.ChatHelper;
import nz.ac.auckland.se206.puzzles.PuzzleComponent;
import nz.ac.auckland.se206.puzzles.SprayPuzzleComponent;

/** Participant representing the AI Defendant character. */
public class AiDefendantParticipant extends Participant {

  public AiDefendantParticipant() {
    super(
        ParticipantType.AI_DEFENDANT,
        "AI Defendant",
        "aidefendant.txt",
        new String[] {"aidef1.png", "aidef2.png", "aidef3.png"},
        new String[] {
          "The pest outbreak was a serious threat to our farm.",
          "I had access to the weather data but I didn’t factor that in when spraying the"
              + " pesticide.",
          "I used the pesticide multiple times in the past and there was no issue, so I sprayed it"
              + " on our crops. "
        },
        "aidefmemory/background.png",
        "aidefmemory/background.png");
  }

  @Override
  public String getPuzzleFxmlPath() {
    return "/fxml/aiDefendantFlashback.fxml";
  }

  @Override
  // Create a SprayPuzzleComponent from positional UI elements: spray, sprayPlaceholder,
  // particles, infoTexts, mainPane, chatHelper, hint. Returns null if arguments are insufficient.
  public PuzzleComponent createPuzzleComponent(Object... puzzleElements) {
    if (puzzleElements.length >= 7) {
      ImageView spray = (ImageView) puzzleElements[0];
      ImageView sprayPlaceholder = (ImageView) puzzleElements[1];
      ImageView[] particles = (ImageView[]) puzzleElements[2];
      Label[] infoTexts = (Label[]) puzzleElements[3];
      Pane mainPane = (Pane) puzzleElements[4];
      ChatHelper chatHelper = (ChatHelper) puzzleElements[5];
      Label hint = (Label) puzzleElements[6];
      return new SprayPuzzleComponent(
          spray, sprayPlaceholder, particles, infoTexts, mainPane, chatHelper, hint);
    }
    return null;
  }
}
