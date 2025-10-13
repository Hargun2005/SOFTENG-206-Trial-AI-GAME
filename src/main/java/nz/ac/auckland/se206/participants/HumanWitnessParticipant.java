package nz.ac.auckland.se206.participants;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import nz.ac.auckland.se206.controllers.ChatHelper;
import nz.ac.auckland.se206.puzzles.DialPuzzleComponent;
import nz.ac.auckland.se206.puzzles.PuzzleComponent;

/** Participant representing the Human Witness character. */
public class HumanWitnessParticipant extends Participant {

  public HumanWitnessParticipant() {
    super(
        ParticipantType.HUMAN_WITNESS,
        "Human Witness",
        "humanwitness.txt",
        new String[] {"humanwitslide1.png", "humanwitslide2.png", "humanwitslide3.png"},
        new String[] {
          "High wind carried the pesticide over to our farm, damaging our organic crops.",
          "We lost our organic certification because of the pesticide.",
          "The damage could have been prevented if the AI had considered its harmful impact."
        },
        "humanmemory/mainbackground.png",
        "humanmemory/mainbackground.png");
  }

  @Override
  public String getPuzzleFxmlPath() {
    return "/fxml/humanWitnessFlashback.fxml";
  }

  @Override
  public PuzzleComponent createPuzzleComponent(Object... puzzleElements) {
    // Ensure we have all required elements for the dial puzzle
    if (puzzleElements.length >= 7) {
      // Extract and cast puzzle elements to their expected types
      Button[][] dialButtons = (Button[][]) puzzleElements[0];
      ImageView[][] dialImages = (ImageView[][]) puzzleElements[1];
      int[] targetPositions = (int[]) puzzleElements[2];
      ImageView[] correctIndicators = (ImageView[]) puzzleElements[3];
      ImageView[] wrongIndicators = (ImageView[]) puzzleElements[4];
      Label feedbackLabel = (Label) puzzleElements[5];
      ChatHelper chatHelper = (ChatHelper) puzzleElements[6];
      // Create and return the dial puzzle component
      return new DialPuzzleComponent(
          dialButtons,
          dialImages,
          targetPositions,
          correctIndicators,
          wrongIndicators,
          feedbackLabel,
          chatHelper);
    }
    // Return null if insufficient elements provided
    return null;
  }
}
