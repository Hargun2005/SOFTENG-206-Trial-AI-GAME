// HumanWitnessSlideshowController.java
// Controller for the Human Witness Slideshow scene.
// Handles slideshow image transitions and keeps the timer label in sync with the global game timer.

package nz.ac.auckland.se206.controllers;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

public class HumanWitnessSlideshowController {
  @FXML private ImageView humanWitnessSlide1;
  @FXML private ImageView humanWitnessSlide2;
  @FXML private ImageView humanWitnessSlide3;
  @FXML private Label humanWitnessSlideShowTimer;

  private Runnable onSlideshowFinished;

  public void startSlideshow(Runnable onFinished) {
    this.onSlideshowFinished = onFinished;
    humanWitnessSlide1.setVisible(true);
    humanWitnessSlide2.setVisible(false);
    humanWitnessSlide3.setVisible(false);
    Timeline timeline = new Timeline();
    timeline
        .getKeyFrames()
        .add(
            new KeyFrame(
                Duration.seconds(8),
                e -> {
                  humanWitnessSlide1.setVisible(false);
                  humanWitnessSlide2.setVisible(true);
                }));
    timeline
        .getKeyFrames()
        .add(
            new KeyFrame(
                Duration.seconds(16),
                e -> {
                  humanWitnessSlide2.setVisible(false);
                  humanWitnessSlide3.setVisible(true);
                }));
    timeline
        .getKeyFrames()
        .add(
            new KeyFrame(
                Duration.seconds(24),
                e -> {
                  humanWitnessSlide3.setVisible(false);
                  if (onSlideshowFinished != null) {
                    onSlideshowFinished.run();
                  }
                }));
    timeline.play();
  }

  // Registers the slideshow timer label with the global timer manager
  // so it stays in sync with the main game timer.
  public void registerWithGlobalTimer() {
    GlobalTimerManager.getInstance().registerTimerLabel(humanWitnessSlideShowTimer);
  }
}
