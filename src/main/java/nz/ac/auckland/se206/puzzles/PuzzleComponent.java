package nz.ac.auckland.se206.puzzles;

/**
 * Interface for puzzle components that handle participant-specific interactive elements.
 */
public interface PuzzleComponent {
  /**
   * Initializes the puzzle component.
   */
  void initialize();

  /**
   * Cleans up resources when the puzzle is no longer needed.
   */
  void cleanup();

  /**
   * Checks if the puzzle has been solved.
   *
   * @return true if the puzzle is solved, false otherwise
   */
  boolean isSolved();

  /**
   * Sets a callback to be executed when the puzzle is solved.
   *
   * @param callback the callback to execute
   */
  void onPuzzleSolved(Runnable callback);
}
