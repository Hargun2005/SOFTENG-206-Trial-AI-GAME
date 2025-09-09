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

  public void startSlideshow(Runnable onFinished) {
    humanWitnessSlide1.setVisible(true);
    humanWitnessSlide2.setVisible(false);
    humanWitnessSlide3.setVisible(false);
  }

  // Registers the slideshow timer label with the global timer manager
  // so it stays in sync with the main game timer.
  public void registerWithGlobalTimer() {
    GlobalTimerManager.getInstance().registerTimerLabel(humanWitnessSlideShowTimer);
  }
}
