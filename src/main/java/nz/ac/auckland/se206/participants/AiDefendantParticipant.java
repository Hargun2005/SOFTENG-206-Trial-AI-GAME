package nz.ac.auckland.se206.participants;

import nz.ac.auckland.se206.puzzles.PuzzleComponent;

/**
 * Participant representing the AI Defendant character.
 */
public class AiDefendantParticipant extends Participant {

  public AiDefendantParticipant() {
    super(
        ParticipantType.AI_DEFENDANT,
        "AI Defendant",
        "aidefendant.txt",
        new String[] {"aidefslide1.png", "aidefslide2.png", "aidefslide3.png"},
        "aidefmemory/background.png",
        "aidefmemory/background.png");
  }

  @Override
  public String getPuzzleFxmlPath() {
    return "/fxml/aiDefendantFlashback.fxml";
  }

  @Override
  public PuzzleComponent createPuzzleComponent(Object... puzzleElements) {
    // For now, return null - will be implemented when puzzle components are created
    return null;
  }
}
