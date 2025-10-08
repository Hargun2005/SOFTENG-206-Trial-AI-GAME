package nz.ac.auckland.se206.puzzles;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.Slider;
import nz.ac.auckland.se206.controllers.ChatHelper;

/**
 * Puzzle component for handling slider-based puzzles. Extracted from AiDefendantFlashbackController
 * for reusability.
 */
public class SliderPuzzleComponent implements PuzzleComponent {

  /** Listener that reacts to slider value changes and triggers validation and visuals. */
  private class SliderChangeListener implements ChangeListener<Number> {
    @Override
    public void changed(ObservableValue<? extends Number> obs, Number oldVal, Number newVal) {
      recordSliderInteraction();
      updateSliderColours();
      validateSliderValues();
    }
  }

  private static final String DEFAULT_ACCENT = "";
  private static final String GREEN_COLOR = "-fx-background-color: #00ff00;";

  private final Slider[] sliders;
  private final double[] targetValues;
  private final ChatHelper chatHelper;
  private Runnable onSolvedCallback;
  private boolean solved = false;
  private boolean hasInteracted = false;

  /**
   * Creates a new slider puzzle component.
   *
   * @param sliders the sliders to configure
   * @param targetValues the target values for each slider
   * @param chatHelper the chat helper for interaction messages
   */
  public SliderPuzzleComponent(Slider[] sliders, double[] targetValues, ChatHelper chatHelper) {
    this.sliders = sliders;
    this.targetValues = targetValues;
    this.chatHelper = chatHelper;
  }

  @Override
  public void initialize() {
    for (int i = 0; i < sliders.length; i++) {
      Slider slider = sliders[i];

      // Set up slider properties
      slider.setMin(0);
      slider.setMax(100);
      slider.setValue(50);
      slider.setBlockIncrement(10);
      slider.setSnapToTicks(true);
      slider.setMajorTickUnit(10);
      slider.setMinorTickCount(0);

      // Add change listener
      ChangeListener<Number> listener = new SliderChangeListener();
      slider.valueProperty().addListener(listener);

      // Add value changing listener for snap-to-ticks
      slider
          .valueChangingProperty()
          .addListener(
              (obs, wasChanging, changing) -> {
                if (!changing) {
                  slider.setValue(Math.round(slider.getValue() / 10.0) * 10.0);
                }
              });
    }

    updateSliderColours();
  }

  @Override
  public void cleanUp() {
    // Cleanup is handled by JavaFX automatically when the component is destroyed
  }

  @Override
  public boolean isSolved() {
    return solved;
  }

  @Override
  public void onPuzzleSolved(Runnable callback) {
    this.onSolvedCallback = callback;
  }

  /** Records the first interaction with sliders and informs the chat helper once. */
  private void recordSliderInteraction() {
    if (!hasInteracted && chatHelper != null) {
      hasInteracted = true;
      chatHelper.sendInteractionMessage(
          "Started adjusting the AI decision matrix sliders to understand the defendant's"
              + " reasoning");
    }
  }

  /** Returns true if a value matches a target within a small tolerance. */
  private boolean isAtTarget(double value, double target) {
    return Math.abs(value - target) < 0.1;
  }

  /** Updates slider thumb colours to give immediate correctness feedback. */
  private void updateSliderColours() {
    for (int i = 0; i < sliders.length; i++) {
      applyVisual(sliders[i], isNearTarget(sliders[i].getValue(), targetValues[i]));
    }
  }

  /** Applies visual style to the slider thumb indicating correctness state. */
  private void applyVisual(Slider slider, boolean correct) {
    // Skip if slider is null to prevent null pointer exceptions
    if (slider == null) {
      return;
    }
    // Reset slider to default styling first
    slider.setStyle(DEFAULT_ACCENT);
    // Use Platform.runLater to ensure UI updates happen on JavaFX thread
    Platform.runLater(
        () -> {
          // Look up the track and thumb nodes for direct styling
          Node track = slider.lookup(".track");
          Node thumb = slider.lookup(".thumb");
          String reset = "";
          // Reset track styling if track exists
          if (track != null) {
            track.setStyle(reset);
          }
          // Apply green colour to thumb if correct, otherwise reset
          if (thumb != null) {
            thumb.setStyle(correct ? GREEN_COLOR : reset);
          }
        });
  }

  /** Returns true if value is within one unit of the target. */
  private boolean isNearTarget(double value, double target) {
    return Math.abs(value - target) <= 1.0;
  }

  /** Validates all sliders against target values and announces success once. */
  private void validateSliderValues() {
    // Check if all sliders are at their target values
    boolean allCorrect = true;
    for (int i = 0; i < sliders.length; i++) {
      if (!isAtTarget(sliders[i].getValue(), targetValues[i])) {
        allCorrect = false;
        break; // Exit early if any slider is incorrect
      }
    }

    // Only trigger success callback once when all sliders are correct
    if (allCorrect && !solved) {
      solved = true;
      if (onSolvedCallback != null) {
        onSolvedCallback.run();
      }
    }
  }
}
