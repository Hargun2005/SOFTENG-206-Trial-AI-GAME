package nz.ac.auckland.se206.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;
import nz.ac.auckland.se206.participants.Participant;
import nz.ac.auckland.se206.ui.ButtonUtils;

/**
 * Base controller for all slideshow scenes. Handles common slideshow functionality with dynamic
 * participant-specific content.
 */
public class BaseSlideshowController implements Initializable {
  @FXML private ImageView slide1;
  @FXML private ImageView slide2;
  @FXML private ImageView slide3;
  @FXML private Label slideshowTimer;
  @FXML private Button rightSlideButton;
  @FXML private Text slideText;

  private Runnable onSlideshowFinished;
  private int currentSlide = 1;
  private Participant currentParticipant;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    javafx.application.Platform.runLater(
        () -> {
          if (rightSlideButton != null) {
            ButtonUtils.applyHoverGlow(rightSlideButton);
          }
        });
  }

  /**
   * Sets the participant for this slideshow and loads their slide images.
   *
   * @param participant the participant whose slides to display
   */
  public void setParticipant(Participant participant) {
    this.currentParticipant = participant;
    loadSlideImages();
  }

  /** Loads the slide images for the current participant. */
  private void loadSlideImages() {
    // Ensure participant is set before attempting to load images
    if (currentParticipant == null) {
      return;
    }

    // Get the participant-specific slide image filenames
    String[] slideImages = currentParticipant.getSlideImages();
    String basePath = "/images/flashback/";

    // Load each slide image if available, checking array bounds
    if (slideImages.length >= 1) {
      slide1.setImage(new Image(getClass().getResourceAsStream(basePath + slideImages[0])));
    }
    if (slideImages.length >= 2) {
      slide2.setImage(new Image(getClass().getResourceAsStream(basePath + slideImages[1])));
    }
    if (slideImages.length >= 3) {
      slide3.setImage(new Image(getClass().getResourceAsStream(basePath + slideImages[2])));
    }
  }

  /** Handles the right slide button click to advance through slides. */
  @FXML
  private void onRightSlide() {
    System.out.println("Right slide button clicked. Current slide: " + currentSlide);

    if (currentSlide < 3) {
      setSlideVisible(currentSlide + 1);

      // Reapply hover glow after slide change
      javafx.application.Platform.runLater(
          () -> {
            if (rightSlideButton != null) {
              ButtonUtils.applyHoverGlow(rightSlideButton);
            }
          });
    } else if (currentSlide == 3) {
      if (onSlideshowFinished != null) {
        onSlideshowFinished.run();
      }
    }
  }

  /**
   * Sets which slide is visible and hides the others.
   *
   * @param slideNumber the slide number to show (1, 2, or 3)
   */
  private void setSlideVisible(int slideNumber) {
    slide1.setVisible(slideNumber == 1);
    slide2.setVisible(slideNumber == 2);
    slide3.setVisible(slideNumber == 3);
    currentSlide = slideNumber;
    updateSlideText(slideNumber);
  }

  // Update the slide text for the given 1-based slideNumber (1-3). No-op if participant or
  // slideText is null or if no corresponding text exists.
  private void updateSlideText(int slideNumber) {
    // Early return if we don't have required objects
    if (currentParticipant == null || slideText == null) {
      return;
    }
    String[] texts = currentParticipant.getSlideTexts();
    // Early return if no slide texts available
    if (texts == null || texts.length == 0) {
      return;
    }
    // Convert 1-based slide number to 0-based array index, clamping between 0-2
    int index = Math.min(Math.max(slideNumber, 1), 3) - 1;
    if (index < texts.length) {
      slideText.setText(texts[index]);
    }
  }

  /**
   * Starts the slideshow from the first slide and sets the callback for when it finishes.
   *
   * @param onFinished callback to execute when slideshow completes
   */
  public void startSlideshow(Runnable onFinished) {
    this.onSlideshowFinished = onFinished;
    setSlideVisible(1);
  }

  /**
   * Registers the slideshow timer label with the global timer manager so it stays in sync with the
   * main game timer.
   */
  public void registerWithGlobalTimer() {
    GlobalTimerManager.getInstance().registerTimerLabel(slideshowTimer);
  }
}
