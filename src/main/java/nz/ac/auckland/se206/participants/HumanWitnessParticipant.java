package nz.ac.auckland.se206.participants;

import nz.ac.auckland.se206.puzzles.PuzzleComponent;

/**
 * Participant representing the Human Witness character.
 */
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
    // For now, return null - will be implemented when puzzle components are created
    return null;
  }
}
