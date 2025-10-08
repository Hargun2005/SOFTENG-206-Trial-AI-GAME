package nz.ac.auckland.se206.participants;

import nz.ac.auckland.se206.puzzles.PuzzleComponent;

/**
 * Participant representing the AI Witness character.
 */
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
    // For now, return null - will be implemented when puzzle components are created
    return null;
  }
}
