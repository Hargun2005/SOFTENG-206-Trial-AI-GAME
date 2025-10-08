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
        "humanmemory/mainbackground.png",
        "humanmemory/mainbackground.png");
  }

  @Override
  public String getPuzzleFxmlPath() {
    return "/fxml/humanWitnessFlashback.fxml";
  }

  @Override
  public PuzzleComponent createPuzzleComponent(Object... puzzleElements) {
    if (puzzleElements.length >= 7) {
      Button[][] dialButtons = (Button[][]) puzzleElements[0];
      ImageView[][] dialImages = (ImageView[][]) puzzleElements[1];
      int[] targetPositions = (int[]) puzzleElements[2];
      ImageView[] correctIndicators = (ImageView[]) puzzleElements[3];
      ImageView[] wrongIndicators = (ImageView[]) puzzleElements[4];
      Label feedbackLabel = (Label) puzzleElements[5];
      ChatHelper chatHelper = (ChatHelper) puzzleElements[6];
      return new DialPuzzleComponent(
          dialButtons,
          dialImages,
          targetPositions,
          correctIndicators,
          wrongIndicators,
          feedbackLabel,
          chatHelper);
    }
    return null;
  }
}
