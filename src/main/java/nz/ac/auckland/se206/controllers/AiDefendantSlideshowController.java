// aiDefendantSlideshowController.java
// Controller for the AI Defendant Slideshow scene.
// Handles slideshow image transitions and keeps the timer label in sync with the global game timer.

package nz.ac.auckland.se206.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;

public class AiDefendantSlideshowController {
  @FXML private ImageView aiDefendantSlide1;
  @FXML private ImageView aiDefendantSlide2;
  @FXML private ImageView aiDefendantSlide3;
  @FXML private Label aiDefendantSlideShowTimer;

  private Runnable onSlideshowFinished;
  private int currentSlide = 1;

  @FXML
  private void onAiDefendantRightSlide() {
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
    // Show only the specified slide, hide others
    aiDefendantSlide1.setVisible(slideNumber == 1);
    aiDefendantSlide2.setVisible(slideNumber == 2);
    aiDefendantSlide3.setVisible(slideNumber == 3);
    currentSlide = slideNumber;
  }

  public void startSlideshow(Runnable onFinished) {
    // Store the callback to be invoked when the slideshow finishes
    this.onSlideshowFinished = onFinished;
    setSlideVisible(1);
  }

  // Registers the slideshow timer label with the global timer manager
  // so it stays in sync with the main game timer.
  public void registerWithGlobalTimer() {
    GlobalTimerManager.getInstance().registerTimerLabel(aiDefendantSlideShowTimer);
  }
}
