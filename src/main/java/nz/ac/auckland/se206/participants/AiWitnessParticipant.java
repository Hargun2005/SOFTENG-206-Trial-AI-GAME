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
        new String[] {
          "AgriPrime had access to my weather data.",
          "It contained a forecast of high wind blowing towards the neighbouring farm.",
          "I updated the weather data with wind forecast about 4 hours before the incident."
        },
        "aiWitnessFlash.png",
        "aiWitnessFlash.png");
  }

  @Override
  public String getPuzzleFxmlPath() {
    return "/fxml/aiWitnessFlashback.fxml";
  }

  @Override
  public PuzzleComponent createPuzzleComponent(Object... puzzleElements) {
    // Ensure we have all required elements for the passcode puzzle
    if (puzzleElements.length >= 5) {
      // Extract and cast puzzle elements to their expected types
      TextField inputField = (TextField) puzzleElements[0];
      Button submitButton = (Button) puzzleElements[1];
      String correctPasscode = (String) puzzleElements[2];
      AnchorPane popup = (AnchorPane) puzzleElements[3];
      ChatHelper chatHelper = (ChatHelper) puzzleElements[4];
      // Create and return the passcode puzzle component
      return new PasscodePuzzleComponent(
          inputField, submitButton, correctPasscode, popup, chatHelper);
    }
    // Return null if insufficient elements provided
    return null;
  }
}
