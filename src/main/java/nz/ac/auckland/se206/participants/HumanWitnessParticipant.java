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
    if (puzzleElements.length >= 4) {
      try {
        javafx.scene.layout.Pane screenScan = (javafx.scene.layout.Pane) puzzleElements[0];
        javafx.scene.layout.Pane resultScan = (javafx.scene.layout.Pane) puzzleElements[1];
        javafx.scene.shape.Line scannerLine = (javafx.scene.shape.Line) puzzleElements[2];
        nz.ac.auckland.se206.controllers.ChatHelper chatHelper =
            (nz.ac.auckland.se206.controllers.ChatHelper) puzzleElements[3];

        return new nz.ac.auckland.se206.puzzles.ScanPuzzleComponent(
            screenScan, resultScan, scannerLine, chatHelper);
      } catch (ClassCastException e) {
        return null;
      }
    }
    return null;
  }
}
