package nz.ac.auckland.se206.participants;

import nz.ac.auckland.se206.puzzles.PuzzleComponent;

/**
 * Abstract base class for all trial participants. Contains common participant data and defines
 * interface for participant-specific functionality.
 */
public abstract class Participant {
  protected final ParticipantType type;
  protected final String displayName;
  protected final String promptFile;
  protected final String[] slideImages;
  protected final String[] slideTexts;
  protected final String backgroundImage;
  protected final String memoryImage;

  protected Participant(
      ParticipantType type,
      String displayName,
      String promptFile,
      String[] slideImages,
      String[] slideTexts,
      String backgroundImage,
      String memoryImage) {
    this.type = type;
    this.displayName = displayName;
    this.promptFile = promptFile;
    this.slideImages = slideImages;
    this.slideTexts = slideTexts;
    this.backgroundImage = backgroundImage;
    this.memoryImage = memoryImage;
  }

  public ParticipantType getType() {
    return type;
  }

  public String getDisplayName() {
    return displayName;
  }

  public String getPromptFile() {
    return promptFile;
  }

  public String[] getSlideImages() {
    return slideImages;
  }

  public String[] getSlideTexts() {
    return slideTexts;
  }

  public String getBackgroundImage() {
    return backgroundImage;
  }

  public String getMemoryImage() {
    return memoryImage;
  }

  /**
   * Returns the FXML path for this participant's flashback scene.
   *
   * @return the FXML file path
   */
  public abstract String getPuzzleFxmlPath();

  /**
   * Creates a puzzle component for this participant. The puzzle component handles
   * participant-specific interactive elements.
   *
   * @param puzzleElements the UI elements needed for the puzzle
   * @return the configured puzzle component
   */
  public abstract PuzzleComponent createPuzzleComponent(Object... puzzleElements);
}
