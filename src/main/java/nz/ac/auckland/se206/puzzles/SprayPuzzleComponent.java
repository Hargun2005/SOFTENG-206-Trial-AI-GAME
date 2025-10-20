package nz.ac.auckland.se206.puzzles;

import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import nz.ac.auckland.se206.controllers.ChatHelper;

/**
 * Puzzle component for handling spray-based puzzles. Players drag a spray can to a placeholder,
 * then click it to reveal particles and information.
 */
public class SprayPuzzleComponent implements PuzzleComponent {

  private final ImageView spray;
  private final ImageView sprayPlaceholder;
  private final ImageView[] particles;
  private final Label[] infoTexts;
  private final Pane mainPane;
  private final ChatHelper chatHelper;
  private final Label hint;
  private Runnable onSolvedCallback;

  private boolean isDragging = false;
  private boolean isPlaced = false;
  private boolean solved = false;
  private boolean hasInteracted = false;
  private int clickCount = 0;
  private boolean suppressNextClick = false;

  /**
   * Creates a new spray puzzle component.
   *
   * @param spray the spray ImageView to drag
   * @param sprayPlaceholder the target placeholder ImageView
   * @param particles array of particle ImageViews to show
   * @param infoTexts array of info text Labels to show
   * @param mainPane the main pane for mouse event handling
   * @param chatHelper the chat helper for interaction messages
   */
  public SprayPuzzleComponent(
      ImageView spray,
      ImageView sprayPlaceholder,
      ImageView[] particles,
      Label[] infoTexts,
      Pane mainPane,
      ChatHelper chatHelper,
      Label hint) {
    this.spray = spray;
    this.sprayPlaceholder = sprayPlaceholder;
    this.particles = particles;
    this.infoTexts = infoTexts;
    this.mainPane = mainPane;
    this.chatHelper = chatHelper;
    this.hint = hint;
  }

  @Override
  public void initialize() {
    // Set up spray mouse handlers for dragging
    spray.setOnMousePressed(this::handleSprayMousePressed);
    spray.setOnMouseDragged(this::handleSprayMouseDragged);
    spray.setOnMouseReleased(this::handleSprayMouseReleased);

    // Set up spray click handler for particle revealing
    spray.setOnMouseClicked(this::handleSprayClick);

    // Initially hide all particles and info texts
    for (ImageView particle : particles) {
      if (particle != null) {
        particle.setVisible(false);
      }
    }
    for (Label infoText : infoTexts) {
      if (infoText != null) {
        infoText.setVisible(false);
      }
    }
  }

  @Override
  public void cleanUp() {
    // Remove event handlers
    if (spray != null) {
      spray.setOnMousePressed(null);
      spray.setOnMouseDragged(null);
      spray.setOnMouseReleased(null);
      spray.setOnMouseClicked(null);
    }
  }

  @Override
  public boolean isSolved() {
    return solved;
  }

  @Override
  public void onPuzzleSolved(Runnable callback) {
    this.onSolvedCallback = callback;
  }

  /** Handles mouse press on spray to start dragging. */
  private void handleSprayMousePressed(MouseEvent event) {
    if (!isPlaced && !solved) {
      isDragging = true;
      recordInteraction();
      event.consume();
    }
  }

  /** Handles mouse drag on spray to update position when dragging. */
  private void handleSprayMouseDragged(MouseEvent event) {
    if (isDragging && !isPlaced) {
      // Convert scene coordinates to parent coordinates
      double newX = event.getSceneX() - spray.getFitWidth() / 2;
      double newY = event.getSceneY() - spray.getFitHeight() / 2;

      // Ensure spray stays within bounds of the main pane
      // Allow the spray to reach the edges by using the full width/height
      newX = Math.max(0, Math.min(newX, mainPane.getWidth()));
      newY = Math.max(0, Math.min(newY, mainPane.getHeight()));

      spray.setLayoutX(newX);
      spray.setLayoutY(newY);
      event.consume();
    }
  }

  /** Handles mouse release on spray to place spray if near placeholder. */
  private void handleSprayMouseReleased(MouseEvent event) {
    if (isDragging && !isPlaced) {
      isDragging = false;

      // Check if spray is within +-20 pixels of placeholder position
      double sprayX = spray.getLayoutX() + spray.getFitWidth() / 2;
      double sprayY = spray.getLayoutY() + spray.getFitHeight() / 2;
      double placeholderX = sprayPlaceholder.getLayoutX() + sprayPlaceholder.getFitWidth() / 2;
      double placeholderY = sprayPlaceholder.getLayoutY() + sprayPlaceholder.getFitHeight() / 2;

      if (Math.abs(sprayX - placeholderX) <= 20 && Math.abs(sprayY - placeholderY) <= 20) {
        // Snap spray to placeholder position
        spray.setLayoutX(placeholderX - spray.getFitWidth() / 2);
        spray.setLayoutY(placeholderY - spray.getFitHeight() / 2);
        isPlaced = true;
        suppressNextClick = true;

        if (chatHelper != null) {
          chatHelper.postUserNote("Player placed the spray on the correct position.");
        }

        if (hint != null) {
          hint.setText("Spray the pesticide four times");
        }
      }
      event.consume();
    }
  }

  /** Handles spray click to reveal particles sequentially. */
  private void handleSprayClick(MouseEvent event) {
    // Only handle clicks if spray is placed and we're not currently dragging
    if (isPlaced && !solved && !isDragging) {
      if (suppressNextClick) {
        suppressNextClick = false;
        event.consume();
        return;
      }
      clickCount++;

      // Show corresponding particle
      if (clickCount <= particles.length && particles[clickCount - 1] != null) {
        particles[clickCount - 1].setVisible(true);
      }

      // After 4th click, complete the puzzle
      if (clickCount >= 4) {
        completePuzzle();
      }

      event.consume();
    }
  }

  /** Completes the puzzle by hiding elements and showing info texts. */
  private void completePuzzle() {
    solved = true;

    // Hide spray and placeholder
    spray.setVisible(false);
    sprayPlaceholder.setVisible(false);

    if (hint != null) {
      hint.setVisible(false);
    }

    // Hide all particles
    for (ImageView particle : particles) {
      if (particle != null) {
        particle.setVisible(false);
      }
    }

    // Show info texts
    for (Label infoText : infoTexts) {
      if (infoText != null) {
        infoText.setVisible(true);
      }
    }

    // Notify completion
    if (chatHelper != null) {
      chatHelper.postUserNote("Player solved the spray puzzle to reveal the key information.");
    }

    // Call solved callback
    if (onSolvedCallback != null) {
      onSolvedCallback.run();
    }
  }

  /** Records the first interaction with the spray and informs the chat helper. */
  private void recordInteraction() {
    if (!hasInteracted && chatHelper != null) {
      hasInteracted = true;
      chatHelper.sendInteractionMessage("Player started moving the spray.");
    }
  }
}
