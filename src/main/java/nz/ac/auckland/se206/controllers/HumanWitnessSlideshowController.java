// HumanWitnessSlideshowController.java
// Controller for the Human Witness Slideshow scene.
// Handles slideshow image transitions and keeps the timer label in sync with the global game timer.

package nz.ac.auckland.se206.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;

public class HumanWitnessSlideshowController {
  @FXML private ImageView humanWitnessSlide1;
  @FXML private ImageView humanWitnessSlide2;
  @FXML private ImageView humanWitnessSlide3;
  @FXML private Label humanWitnessSlideShowTimer;

  private Runnable onSlideshowFinished;
  private int currentSlide = 1;

  @FXML
  private void onHumanLeftSlide() {
    System.out.println("Left slide button clicked. Current slide: " + currentSlide);
    if (currentSlide > 1) {
      setSlideVisible(currentSlide - 1);
    }
  }

  @FXML
  private void onHumanRightSlide() {
    System.out.println("Right slide button clicked. Current slide: " + currentSlide);
    if (currentSlide < 3) {
      setSlideVisible(currentSlide + 1);
    } else if (currentSlide == 3) {
      // Redirect to chat scene
      if (onSlideshowFinished != null) {
        onSlideshowFinished.run();
      }
    }
  }

  private void setSlideVisible(int slideNumber) {
    humanWitnessSlide1.setVisible(slideNumber == 1);
    humanWitnessSlide2.setVisible(slideNumber == 2);
    humanWitnessSlide3.setVisible(slideNumber == 3);
    currentSlide = slideNumber;
  }

  public void startSlideshow(Runnable onFinished) {
    this.onSlideshowFinished = onFinished;
    setSlideVisible(1);
    // Remove automatic transition logic
  }

  // Registers the slideshow timer label with the global timer manager
  // so it stays in sync with the main game timer.
  public void registerWithGlobalTimer() {
    GlobalTimerManager.getInstance().registerTimerLabel(humanWitnessSlideShowTimer);
  }
}
