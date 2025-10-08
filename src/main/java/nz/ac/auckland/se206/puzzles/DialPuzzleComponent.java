package nz.ac.auckland.se206.puzzles;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import nz.ac.auckland.se206.controllers.ChatHelper;

/**
 * Puzzle component for handling dial-based puzzles. Extracted from HumanWitnessFlashbackController
 * for reusability.
 */
public class DialPuzzleComponent implements PuzzleComponent {
  private final Button[][] dialButtons; // [dial][up/down]
  private final ImageView[][] dialImages; // [dial][image]
  private final int[] targetPositions;
  private final ImageView[] correctIndicators;
  private final ImageView[] wrongIndicators;
  private final Label feedbackLabel;
  private final ChatHelper chatHelper;
  private final int[] currentPositions;
  private Runnable onSolvedCallback;
  private boolean solved = false;
  private boolean hasInteracted = false;

  /**
   * Creates a new dial puzzle component.
   *
   * @param dialButtons 2D array of buttons [dial][up/down]
   * @param dialImages 2D array of images [dial][image]
   * @param targetPositions the target positions for each dial
   * @param correctIndicators the correct feedback indicators
   * @param wrongIndicators the wrong feedback indicators
   * @param feedbackLabel the feedback label for messages
   * @param chatHelper the chat helper for interaction messages
   */
  public DialPuzzleComponent(
      Button[][] dialButtons,
      ImageView[][] dialImages,
      int[] targetPositions,
      ImageView[] correctIndicators,
      ImageView[] wrongIndicators,
      Label feedbackLabel,
      ChatHelper chatHelper) {
    this.dialButtons = dialButtons;
    this.dialImages = dialImages;
    this.targetPositions = targetPositions;
    this.correctIndicators = correctIndicators;
    this.wrongIndicators = wrongIndicators;
    this.feedbackLabel = feedbackLabel;
    this.chatHelper = chatHelper;
    this.currentPositions = new int[targetPositions.length];

    // Initialize starting positions (middle position for each dial)
    for (int i = 0; i < currentPositions.length; i++) {
      currentPositions[i] = 1; // Start at middle position
    }
  }

  @Override
  public void initialize() {
    // Set up button handlers
    for (int dial = 0; dial < dialButtons.length; dial++) {
      final int dialIndex = dial;

      // Up button
      if (dialButtons[dial].length > 0 && dialButtons[dial][0] != null) {
        dialButtons[dial][0].setOnAction(event -> onDialUp(dialIndex));
      }

      // Down button
      if (dialButtons[dial].length > 1 && dialButtons[dial][1] != null) {
        dialButtons[dial][1].setOnAction(event -> onDialDown(dialIndex));
      }
    }

    // Initialize dial displays
    for (int i = 0; i < currentPositions.length; i++) {
      updateDialDisplay(i);
    }
  }

  @Override
  public void cleanUp() {
    // Remove button handlers
    for (Button[] buttons : dialButtons) {
      for (Button button : buttons) {
        if (button != null) {
          button.setOnAction(null);
        }
      }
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

  /** Handles dial up button click. */
  public void onDialUp(int dialIndex) {
    recordPuzzleInteraction();
    animateButtonClick(dialButtons[dialIndex][0]);

    if (currentPositions[dialIndex] < 2) {
      currentPositions[dialIndex]++;
      updateDialDisplay(dialIndex);
    }
  }

  /** Handles dial down button click. */
  public void onDialDown(int dialIndex) {
    recordPuzzleInteraction();
    animateButtonClick(dialButtons[dialIndex][1]);

    if (currentPositions[dialIndex] > 0) {
      currentPositions[dialIndex]--;
      updateDialDisplay(dialIndex);
    }
  }

  /** Records player interaction with puzzle (called only once per session). */
  private void recordPuzzleInteraction() {
    if (!hasInteracted) {
      hasInteracted = true;
      if (chatHelper != null) {
        chatHelper.sendInteractionMessage(
            "Started examining and manipulating the memory dial puzzle");
      }
    }
  }

  /** Updates the display for a specific dial. */
  private void updateDialDisplay(int dialIndex) {
    if (dialIndex >= dialImages.length) {
      return;
    }
    ImageView[] images = dialImages[dialIndex];
    int position = currentPositions[dialIndex];

    // Hide all images for this dial
    for (ImageView image : images) {
      if (image != null) {
        image.setVisible(false);
      }
    }

    // Show the current image
    if (position < images.length && images[position] != null) {
      images[position].setVisible(true);
    }
  }

  /** Provides visual feedback for button clicks by briefly reducing the opacity. */
  private void animateButtonClick(Button button) {
    // Get the image view from the button's graphic for animation
    ImageView imageView = (ImageView) button.getGraphic();
    if (imageView != null) {
      // Create timeline for smooth opacity animation
      Timeline timeline = new Timeline();
      // Define keyframes for opacity changes: normal -> dim -> normal
      KeyFrame keyFrame1 =
          new KeyFrame(Duration.millis(0), new KeyValue(imageView.opacityProperty(), 1.0));
      KeyFrame keyFrame2 =
          new KeyFrame(Duration.millis(100), new KeyValue(imageView.opacityProperty(), 0.3));
      KeyFrame keyFrame3 =
          new KeyFrame(Duration.millis(200), new KeyValue(imageView.opacityProperty(), 1.0));
      // Add all keyframes and start the animation
      timeline.getKeyFrames().addAll(keyFrame1, keyFrame2, keyFrame3);
      timeline.play();
    }
  }

  /** Validates the current puzzle pattern and provides feedback. */
  public void validatePuzzlePattern() {
    boolean allCorrect = true;
    boolean[] dialCorrect = new boolean[targetPositions.length];

    for (int i = 0; i < targetPositions.length; i++) {
      // For the last dial, allow multiple correct positions
      if (i == targetPositions.length - 1) {
        dialCorrect[i] = (currentPositions[i] == 0 || currentPositions[i] == 1);
      } else {
        dialCorrect[i] = (currentPositions[i] == targetPositions[i]);
      }

      if (!dialCorrect[i]) {
        allCorrect = false;
      }
    }

    if (allCorrect) {
      showSuccessFeedback();
    } else {
      showFailureFeedback(dialCorrect);
    }
  }

  /** Shows success feedback and marks puzzle as solved. */
  private void showSuccessFeedback() {
    System.out.println("Puzzle solved correctly!");

    solved = true;

    if (chatHelper != null) {
      chatHelper.sendInteractionMessage(
          "Successfully solved the memory dial puzzle, revealing the hidden letter");
    }

    // Show checkmarks on all dials
    for (ImageView indicator : correctIndicators) {
      if (indicator != null) {
        indicator.setVisible(true);
      }
    }

    // Show "SOLVED" message
    if (feedbackLabel != null) {
      feedbackLabel.setText("SOLVED");
      feedbackLabel.setStyle("-fx-text-fill: green; -fx-font-size: 30px; -fx-font-weight: bold;");
      feedbackLabel.setVisible(true);
    }

    if (onSolvedCallback != null) {
      onSolvedCallback.run();
    }
  }

  /** Shows failure feedback with specific indicators. */
  private void showFailureFeedback(boolean[] dialCorrect) {
    System.out.println("Puzzle pattern incorrect!");

    if (chatHelper != null) {
      chatHelper.sendInteractionMessage(
          "Attempted to solve the memory dial puzzle but the combination was incorrect");
    }

    // Show appropriate feedback for each dial
    for (int i = 0; i < dialCorrect.length; i++) {
      if (dialCorrect[i]) {
        if (i < correctIndicators.length && correctIndicators[i] != null) {
          correctIndicators[i].setVisible(true);
        }
      } else {
        if (i < wrongIndicators.length && wrongIndicators[i] != null) {
          wrongIndicators[i].setVisible(true);
        }
      }
    }

    // Show "TRY AGAIN" message
    if (feedbackLabel != null) {
      feedbackLabel.setText("TRY AGAIN");
      feedbackLabel.setStyle("-fx-text-fill: red; -fx-font-size: 30px; -fx-font-weight: bold;");
      feedbackLabel.setVisible(true);
    }

    // Create a timeline to hide feedback after delay
    Timeline failureTimeline = new Timeline();
    KeyFrame delayFrame = new KeyFrame(Duration.seconds(2.0), e -> hideAllFeedback());
    failureTimeline.getKeyFrames().add(delayFrame);
    failureTimeline.play();
  }

  /** Hides all feedback indicators and messages. */
  private void hideAllFeedback() {
    // Hide all correct indicators if they exist
    for (ImageView indicator : correctIndicators) {
      if (indicator != null) {
        indicator.setVisible(false);
      }
    }

    // Hide all wrong indicators if they exist
    for (ImageView indicator : wrongIndicators) {
      if (indicator != null) {
        indicator.setVisible(false);
      }
    }

    // Clear and hide the feedback label if it exists
    if (feedbackLabel != null) {
      feedbackLabel.setVisible(false);
      feedbackLabel.setText("");
    }
  }
}
