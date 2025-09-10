// AiWitnessSlideshowController.java
// Controller for the AI Witness Slideshow scene.
// Handles slideshow image transitions and keeps the timer label in sync with the global game timer.

package nz.ac.auckland.se206.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;

public class AiWitnessSlideshowController {
  @FXML private ImageView aiWitnessSlide1;
  @FXML private ImageView aiWitnessSlide2;
  @FXML private ImageView aiWitnessSlide3;
  @FXML private Button aiLeftSlide;
  @FXML private Label aiWitnessSlideShowTimer;

  private Runnable onSlideshowFinished;
  private int currentSlide = 1;

  @FXML
  private void onAiRightSlide() {
    System.out.println("Right slide button clicked. Current slide: " + currentSlide);
    // Move to the next slide or finish the slideshow
    if (currentSlide < 3) {
      setSlideVisible(currentSlide + 1);
    } else if (currentSlide == 3) {
      // Redirect to chat scene
      if (onSlideshowFinished != null) {
        onSlideshowFinished.run();
      }
    }
  }

  // Handler for left slide button click
  private void setSlideVisible(int slideNumber) {
    aiWitnessSlide1.setVisible(slideNumber == 1);
    aiWitnessSlide2.setVisible(slideNumber == 2);
    aiWitnessSlide3.setVisible(slideNumber == 3);
    currentSlide = slideNumber;
  }

  // Start the slideshow from the first slide and set the callback for when it finishes
  public void startSlideshow(Runnable onFinished) {
    this.onSlideshowFinished = onFinished;
    setSlideVisible(1);
  }

  // Registers the slideshow timer label with the global timer manager
  // so it stays in sync with the main game timer.
  public void registerWithGlobalTimer() {
    GlobalTimerManager.getInstance().registerTimerLabel(aiWitnessSlideShowTimer);
  }
}
