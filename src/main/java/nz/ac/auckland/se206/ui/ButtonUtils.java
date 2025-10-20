package nz.ac.auckland.se206.ui;

import javafx.animation.PauseTransition;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/** Utility class for button effects and interactions. */
public class ButtonUtils {

  private static final int DEFAULT_EFFECT_DURATION = 200; // ms

  /**
   * Applies click effects to a button with default duration (300ms).
   *
   * @param button The button to apply effects to (no-op if null)
   */
  public static void applyClickEffects(Button button) {
    if (button != null) {
      setupButtonClickEffects(button, DEFAULT_EFFECT_DURATION);
    }
  }

  /**
   * Applies click effects to a button with custom duration.
   *
   * @param button The button to apply effects to (no-op if null)
   * @param durationMs The duration in milliseconds for the effect
   */
  public static void applyClickEffects(Button button, int durationMs) {
    if (button != null) {
      setupButtonClickEffects(button, durationMs);
    }
  }

  /**
   * Sets up click effects for a button. When pressed, applies inner shadow. When released, removes
   * the effect after a delay.
   *
   * @param button The button to set up
   * @param durationMs The duration in milliseconds for the effect to remain after release
   */
  private static void setupButtonClickEffects(Button button, int durationMs) {
    button.setOnMousePressed(
        e -> {
          InnerShadow innerShadow = new InnerShadow();
          innerShadow.setColor(Color.color(0, 0, 0, 0.5));
          innerShadow.setRadius(10);
          innerShadow.setOffsetX(2);
          innerShadow.setOffsetY(2);
          button.setEffect(innerShadow);
        });

    button.setOnMouseReleased(
        e -> {
          PauseTransition pause = new PauseTransition(Duration.millis(durationMs));
          pause.setOnFinished(event -> button.setEffect(null));
          pause.play();
        });
  }

  public static void applyHoverGlow(Node node) {
    if (node == null) {
      return;
    }

    DropShadow glow = new DropShadow();
    glow.setHeight(50.0);
    glow.setWidth(50.0);
    glow.setRadius(24.5);
    glow.setSpread(0.5);
    glow.setColor(javafx.scene.paint.Color.rgb(255, 212, 94));

    node.setOnMouseEntered(e -> node.setEffect(glow));
    node.setOnMouseExited(e -> node.setEffect(null));
  }
}
