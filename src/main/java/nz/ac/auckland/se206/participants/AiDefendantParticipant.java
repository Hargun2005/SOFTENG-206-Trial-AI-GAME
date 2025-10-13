package nz.ac.auckland.se206.participants;

import javafx.scene.control.Slider;
import nz.ac.auckland.se206.controllers.ChatHelper;
import nz.ac.auckland.se206.puzzles.PuzzleComponent;
import nz.ac.auckland.se206.puzzles.SliderPuzzleComponent;

/** Participant representing the AI Defendant character. */
public class AiDefendantParticipant extends Participant {

  public AiDefendantParticipant() {
    super(
        ParticipantType.AI_DEFENDANT,
        "AI Defendant",
        "aidefendant.txt",
        new String[] {"ai_def_slide_1.png", "ai_def_slide_2.png", "ai_def_slide_3.png"},
        "aidefmemory/background.png",
        "aidefmemory/background.png");
  }

  @Override
  public String getPuzzleFxmlPath() {
    return "/fxml/aiDefendantFlashback.fxml";
  }

  @Override
  public PuzzleComponent createPuzzleComponent(Object... puzzleElements) {
    if (puzzleElements.length >= 4) {
      Slider[] sliders = {
        (Slider) puzzleElements[0], (Slider) puzzleElements[1], (Slider) puzzleElements[2]
      };
      ChatHelper chatHelper = (ChatHelper) puzzleElements[3];
      double[] targetValues = {0.0, 10.0, 90.0}; // protocol, risk, threat
      return new SliderPuzzleComponent(sliders, targetValues, chatHelper);
    }
    return null;
  }
}
