package nz.ac.auckland.se206.participants;

import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import nz.ac.auckland.se206.controllers.ChatHelper;
import nz.ac.auckland.se206.puzzles.PasscodePuzzleComponent;
import nz.ac.auckland.se206.puzzles.PuzzleComponent;

/** Participant representing the AI Witness character. */
public class AiWitnessParticipant extends Participant {

  public AiWitnessParticipant() {
    super(
        ParticipantType.AI_WITNESS,
        "AI Witness",
        "aiwitness.txt",
        new String[] {"aiwitslide1.png", "aiwitslide2.png", "aiwitslide3.png"},
        "aiWitnessFlash.png",
        "aiWitnessFlash.png");
  }

  @Override
  public String getPuzzleFxmlPath() {
    return "/fxml/aiWitnessFlashback.fxml";
  }

  @Override
  public PuzzleComponent createPuzzleComponent(Object... puzzleElements) {
    if (puzzleElements.length >= 5) {
      TextField inputField = (TextField) puzzleElements[0];
      Button submitButton = (Button) puzzleElements[1];
      String correctPasscode = (String) puzzleElements[2];
      AnchorPane popup = (AnchorPane) puzzleElements[3];
      ChatHelper chatHelper = (ChatHelper) puzzleElements[4];
      return new PasscodePuzzleComponent(
          inputField, submitButton, correctPasscode, popup, chatHelper);
    }
    return null;
  }
}
