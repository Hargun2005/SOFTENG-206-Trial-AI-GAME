package nz.ac.auckland.se206.participants;

import nz.ac.auckland.se206.puzzles.PuzzleComponent;

/** Participant representing the Human Witness character. */
public class HumanWitnessParticipant extends Participant {

  public HumanWitnessParticipant() {
    super(
        ParticipantType.HUMAN_WITNESS,
        "Human Witness",
        "humanwitness.txt",
        new String[] {"humwit1.png", "humwit2.png", "humwit3.png"},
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

    // Return null if insufficient elements provided
    return null;
  }
}
