package nz.ac.auckland.se206.ui.animations;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/**
 * Utility class for creating golden glow animations on buttons. Provides methods to create, start,
 * and stop golden flickering effects.
 */
public class GoldenGlowAnimator {

  private Timeline flickerAnimation;
  private DropShadow glowEffect;
  private Button targetButton;

  /**
   * Creates a new GoldenGlowAnimator for the specified button.
   *
   * @param button the button to apply the golden glow animation to
   */
  public GoldenGlowAnimator(Button button) {
    this.targetButton = button;
    initializeGlowEffect();
    createAnimation();
  }

  /** Initializes the drop shadow effect used for the golden glow. */
  private void initializeGlowEffect() {
    glowEffect = new DropShadow();
    glowEffect.setColor(Color.GOLD);
    glowEffect.setRadius(8);
    glowEffect.setSpread(0.4);
    targetButton.setEffect(glowEffect);
  }

  /** Creates a continuous flickering animation between dull and bright states. */
  private void createAnimation() {
    flickerAnimation =
        new Timeline(
            // Dull state
            new KeyFrame(
                Duration.seconds(0),
                e -> {
                  glowEffect.setRadius(5);
                  glowEffect.setSpread(0.2);
                  glowEffect.setColor(Color.DARKGOLDENROD);
                  targetButton.setStyle(
                      "-fx-background-color: transparent; -fx-border-color: #B8860B;"
                          + " -fx-border-width: 1px;");
                }),
            // Full brightness
            new KeyFrame(
                Duration.seconds(0.5),
                e -> {
                  glowEffect.setRadius(15);
                  glowEffect.setSpread(0.67);
                  glowEffect.setColor(Color.GOLD);
                  targetButton.setStyle(
                      "-fx-background-color: transparent; -fx-border-color: #FFD700;"
                          + " -fx-border-width: 3px;");
                }),
            // Back to dull
            new KeyFrame(
                Duration.seconds(1.0),
                e -> {
                  glowEffect.setRadius(5);
                  glowEffect.setSpread(0.2);
                  glowEffect.setColor(Color.DARKGOLDENROD);
                  targetButton.setStyle(
                      "-fx-background-color: transparent; -fx-border-color: #B8860B;"
                          + " -fx-border-width: 1px;");
                }));

    flickerAnimation.setCycleCount(Timeline.INDEFINITE);
  }

  /** Starts the golden glow animation. */
  public void startAnimation() {
    if (flickerAnimation != null) {
      flickerAnimation.play();
    }
  }

  /** Stops the golden glow animation and removes all visual effects. */
  public void stopAnimation() {
    if (flickerAnimation != null) {
      flickerAnimation.stop();
    }

    // Remove the glow effect and reset button appearance
    targetButton.setEffect(null);
    targetButton.setStyle(
        "-fx-background-color: transparent; -fx-border-color: transparent; -fx-border-width: 0px;");
  }

  /**
   * Checks if the animation is currently running.
   *
   * @return true if the animation is running, false otherwise
   */
  public boolean isAnimationRunning() {
    return flickerAnimation != null && flickerAnimation.getStatus() == Timeline.Status.RUNNING;
  }

  /**
   * Sets a custom animation cycle count.
   *
   * @param cycleCount the number of cycles to run, or Timeline.INDEFINITE for infinite
   */
  public void setCycleCount(int cycleCount) {
    if (flickerAnimation != null) {
      flickerAnimation.setCycleCount(cycleCount);
    }
  }
}
