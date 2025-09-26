package nz.ac.auckland.se206.controllers;

/**
 * Singleton class to manage global game session state that persists across different controller
 * instances. This ensures that puzzle states and other session data are maintained even when
 * navigating between different scenes.
 */
public class GameSession {
  // === Static fields ===
  private static GameSession instance;

  /**
   * Gets the singleton instance of the GameSession.
   *
   * @return The single GameSession instance
   */
  public static GameSession getInstance() {
    if (instance == null) {
      instance = new GameSession();
    }
    return instance;
  }

  // Puzzle states
  private boolean humanMemoryPuzzleSolved = false;

  // Private constructor to prevent instantiation
  private GameSession() {}

  /**
   * Checks if the human memory puzzle has been solved in this session.
   *
   * @return true if the puzzle is solved, false otherwise
   */
  public boolean isHumanMemoryPuzzleSolved() {
    return humanMemoryPuzzleSolved;
  }

  /** Marks the human memory puzzle as solved for this session. */
  public void setHumanMemoryPuzzleSolved() {
    this.humanMemoryPuzzleSolved = true;
    System.out.println("GameSession: Human memory puzzle marked as solved globally");
  }

  /** Resets all puzzle states (useful for starting a new game). */
  public void resetSession() {
    humanMemoryPuzzleSolved = false;
    System.out.println("GameSession: All puzzle states reset");
  }
}
