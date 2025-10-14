package nz.ac.auckland.se206.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import nz.ac.auckland.se206.participants.HumanWitnessParticipant;
import nz.ac.auckland.se206.puzzles.PuzzleComponent;

public class HumanWitnessFlashbackController extends BaseFlashbackController {

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    // Add pulsing golden glow effect to the button

    initializeCommon(new HumanWitnessParticipant());
  }

  @Override
  protected PuzzleComponent getPuzzleComponent() {
    return puzzleComponent;
  }

  @Override
  protected void setupPuzzleElements() {
    // Intentionally left blank for simplified flashback UI (no puzzle elements)
    // This prevents FXMLLoader from failing when the original puzzle nodes are absent.
  }
}
