package nz.ac.auckland.se206.controllers;

import java.util.ArrayList;
import java.util.List;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.util.Duration;

/**
 * Global loading manager that handles loading animations for LLM chat responses. Only shows loading
 * animation if processing takes longer than 2 seconds.
 */
public class GlobalLoadingManager {

  private static GlobalLoadingManager instance;
  private static final long LOADING_THRESHOLD_MS = 2000; // 2 seconds
  private static final long MINIMUM_DISPLAY_TIME_MS = 1000; // 1 second minimum display time

  /**
   * Gets the singleton instance of the GlobalLoadingManager.
   *
   * @return the GlobalLoadingManager instance
   */
  public static GlobalLoadingManager getInstance() {
    if (instance == null) {
      instance = new GlobalLoadingManager();
    }
    return instance;
  }

  private List<AnchorPane> loadingPanes = new ArrayList<>();
  private List<Label> loadingLabels = new ArrayList<>();
  private Timeline loadingTimeline;
  private boolean isLoadingVisible = false;
  private long requestStartTime = 0;
  private long animationStartTime = 0;

  private GlobalLoadingManager() {
    initializeLoadingTimeline();
  }

  /**
   * Registers a loading pane to be controlled by the global loading manager.
   *
   * @param loadingPane the loading pane to register
   */
  public void registerLoadingPane(AnchorPane loadingPane) {
    if (loadingPane != null && !loadingPanes.contains(loadingPane)) {
      loadingPanes.add(loadingPane);
      loadingPane.setVisible(false); // Initially hidden
    }
  }

  /**
   * Registers a loading label to be controlled by the global loading manager.
   *
   * @param loadingLabel the loading label to register
   */
  public void registerLoadingLabel(Label loadingLabel) {
    if (loadingLabel != null && !loadingLabels.contains(loadingLabel)) {
      loadingLabels.add(loadingLabel);
      loadingLabel.setVisible(false); // Initially hidden
    }
  }

  /** Starts tracking a new LLM request. Call this when a user sends a message. */
  public void startRequest() {
    requestStartTime = System.currentTimeMillis();
    animationStartTime = 0;
    isLoadingVisible = false;
  }

  /**
   * Completes the current request. Call this when the LLM response is ready. This will hide the
   * loading animation if it's currently visible and minimum display time has passed.
   */
  public void completeRequest() {
    if (isLoadingVisible) {
      long currentTime = System.currentTimeMillis();
      long animationDisplayTime = currentTime - animationStartTime;

      if (animationDisplayTime >= MINIMUM_DISPLAY_TIME_MS) {
        hideLoadingAnimation();
      } else {
        // Schedule hiding after minimum display time
        long remainingTime = MINIMUM_DISPLAY_TIME_MS - animationDisplayTime;
        Timeline hideTimeline =
            new Timeline(new KeyFrame(Duration.millis(remainingTime), e -> hideLoadingAnimation()));
        hideTimeline.play();
      }
    }
    requestStartTime = 0;
  }

  /**
   * Checks if loading animation should be shown based on elapsed time. Call this periodically
   * during request processing.
   */
  public void checkAndShowLoadingIfNeeded() {
    if (requestStartTime == 0) {
      return; // No active request
    }

    long elapsedTime = System.currentTimeMillis() - requestStartTime;

    if (elapsedTime >= LOADING_THRESHOLD_MS && !isLoadingVisible) {
      showLoadingAnimation();
    }
  }

  /** Shows the loading animation across all registered loading elements. */
  private void showLoadingAnimation() {
    isLoadingVisible = true;
    animationStartTime = System.currentTimeMillis();

    // Show all registered loading panes
    for (AnchorPane pane : loadingPanes) {
      if (pane != null) {
        pane.setVisible(true);
      }
    }

    // Show all registered loading labels
    for (Label label : loadingLabels) {
      if (label != null) {
        label.setVisible(true);
      }
    }

    System.out.println("Global loading animation shown");
  }

  /** Hides the loading animation across all registered loading elements. */
  private void hideLoadingAnimation() {
    isLoadingVisible = false;

    // Hide all registered loading panes
    for (AnchorPane pane : loadingPanes) {
      if (pane != null) {
        pane.setVisible(false);
      }
    }

    // Hide all registered loading labels
    for (Label label : loadingLabels) {
      if (label != null) {
        label.setVisible(false);
      }
    }

    System.out.println("Global loading animation hidden");
  }

  /** Initialises the loading timeline for periodic checks. */
  private void initializeLoadingTimeline() {
    loadingTimeline =
        new Timeline(
            new KeyFrame(
                Duration.millis(100), // Check every 100ms
                e -> checkAndShowLoadingIfNeeded()));
    loadingTimeline.setCycleCount(Timeline.INDEFINITE);
    loadingTimeline.play();
  }

  /**
   * Unregisters a loading pane when it's no longer needed.
   *
   * @param loadingPane the loading pane to unregister
   */
  public void unregisterLoadingPane(AnchorPane loadingPane) {
    loadingPanes.remove(loadingPane);
  }

  /**
   * Unregisters a loading label when it's no longer needed.
   *
   * @param loadingLabel the loading label to unregister
   */
  public void unregisterLoadingLabel(Label loadingLabel) {
    loadingLabels.remove(loadingLabel);
  }

  /**
   * Checks if loading animation is currently visible.
   *
   * @return true if loading animation is visible, false otherwise
   */
  public boolean isLoadingVisible() {
    return isLoadingVisible;
  }
}
