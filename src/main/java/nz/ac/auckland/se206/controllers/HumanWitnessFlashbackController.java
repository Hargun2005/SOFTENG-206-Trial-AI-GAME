package nz.ac.auckland.se206.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.scene.Cursor;
import javafx.scene.layout.Pane;
import nz.ac.auckland.se206.participants.HumanWitnessParticipant;
import nz.ac.auckland.se206.puzzles.PuzzleComponent;

public class HumanWitnessFlashbackController extends BaseFlashbackController {

  @javafx.fxml.FXML private Pane screenScan;
  @javafx.fxml.FXML private Pane resultScan;
  @javafx.fxml.FXML private javafx.scene.shape.Line scannerLine;

  // drag state for screenScan
  private double scanDragStartSceneX;
  private double scanDragStartSceneY;
  private double scanStartTranslateX;
  private double scanStartTranslateY;
  // drag state for resultScan
  private double resultDragStartSceneX;
  private double resultDragStartSceneY;
  private double resultStartTranslateX;
  private double resultStartTranslateY;
  // whether we've hidden the instruction text after the first drag
  private boolean hasHiddenInstructionText = false;
  // whether result drag handlers are attached
  private boolean resultDragHandlersAttached = false;
  // whether a scan animation is currently running
  private boolean scanningInProgress = false;

  @Override
  public void initialize(URL location, ResourceBundle resources) {

    initializeCommon(new HumanWitnessParticipant());

    // Make the screenScan pane draggable and show hand cursor on hover
    if (screenScan != null) {
      screenScan.setOnMouseEntered(e -> screenScan.setCursor(Cursor.HAND));
      screenScan.setOnMouseExited(e -> screenScan.setCursor(Cursor.DEFAULT));

      screenScan.setOnMousePressed(
          e -> {
            if (scanningInProgress) {
              return;
            }
            scanDragStartSceneX = e.getSceneX();
            scanDragStartSceneY = e.getSceneY();
            // record starting translate values (use translate for smooth movement)
            scanStartTranslateX = screenScan.getTranslateX();
            scanStartTranslateY = screenScan.getTranslateY();
          });

      screenScan.setOnMouseDragged(
          e -> {
            if (scanningInProgress) {
              return;
            }
            double offsetX = e.getSceneX() - scanDragStartSceneX;
            double offsetY = e.getSceneY() - scanDragStartSceneY;
            // Calculate desired translates
            double desiredTranslateX = scanStartTranslateX + offsetX;
            double desiredTranslateY = scanStartTranslateY + offsetY;

            // Clamp movement so the screenScan pane stays within its parent's bounds
            try {
              Pane parent = (Pane) screenScan.getParent();
              if (parent != null) {
                // Use layout bounds which are more reliable during initial layout and
                // resizing than getWidth/getHeight. This ensures the clamp allows the
                // pane to reach the parent's right and bottom edges.
                javafx.geometry.Bounds parentBounds = parent.getLayoutBounds();
                javafx.geometry.Bounds nodeBounds = screenScan.getLayoutBounds();

                double parentWidth = parentBounds.getWidth();
                double parentHeight = parentBounds.getHeight();

                // node's layout position and size (without translate)
                double nodeLayoutX = screenScan.getLayoutX();
                double nodeLayoutY = screenScan.getLayoutY();
                double nodeWidth = nodeBounds.getWidth();
                double nodeHeight = nodeBounds.getHeight();

                // If width/height are not ready yet (0), fall back to pref sizes
                if (nodeWidth <= 0) {
                  nodeWidth = screenScan.prefWidth(-1);
                }
                if (nodeHeight <= 0) {
                  nodeHeight = screenScan.prefHeight(-1);
                }

                // min/max translate so that nodeLayoutX + translate stays within [0, parentWidth -
                // nodeWidth]
                double minTranslateX = -nodeLayoutX;
                double maxTranslateX = parentWidth - nodeLayoutX - nodeWidth;

                double minTranslateY = -nodeLayoutY;
                double maxTranslateY = parentHeight - nodeLayoutY - nodeHeight;

                // clamp
                desiredTranslateX =
                    Math.max(minTranslateX, Math.min(maxTranslateX, desiredTranslateX));
                desiredTranslateY =
                    Math.max(minTranslateY, Math.min(maxTranslateY, desiredTranslateY));
              }
            } catch (Exception ignore) {
              // If anything goes wrong (e.g., parent not a Pane), fall back to unclamped movement
            }

            screenScan.setTranslateX(desiredTranslateX);
            screenScan.setTranslateY(desiredTranslateY);

            // On first drag, hide any instruction Text inside the scanner pane
            if (!hasHiddenInstructionText) {
              hasHiddenInstructionText = true;
              try {
                for (javafx.scene.Node child : screenScan.getChildren()) {
                  if (child instanceof javafx.scene.text.Text) {
                    child.setVisible(false);
                  }
                }
              } catch (Exception ignore) {
                // safe to ignore if children access fails for any reason
              }
            }
          });
    }
  }

  /** Handles pressing the scan button: show the result pane and hide the scanner pane. */
  @javafx.fxml.FXML
  private void onScan(ActionEvent event) {
    if (resultScan == null || screenScan == null) {
      return;
    }

    // If there's no scanner line, fall back to immediate behavior: position result on top
    if (scannerLine == null) {
      // If there's no scanner line, treat this as a completed immediate scan — disable dragging
      scanningInProgress = true;
      try {
        double resultX = screenScan.getLayoutX() + screenScan.getTranslateX();
        double resultY = screenScan.getLayoutY() + screenScan.getTranslateY();
        resultScan.setLayoutX(resultX);
        resultScan.setLayoutY(resultY);
        resultScan.setTranslateX(0);
        resultScan.setTranslateY(0);
      } catch (Exception ignore) {
      }

      screenScan.setVisible(false);
      resultScan.setVisible(true);
      resultScan.toFront();

      // Make result draggable at its new position
      attachResultDragHandlers();
      // scanning finished — allow dragging again (screenScan is hidden)
      scanningInProgress = false;
      return;
    }

    // Ensure scannerLine is visible and brought to front within the screenScan pane
    scannerLine.setVisible(true);
    scannerLine.toFront();

    // We'll animate the scanner line moving vertically across the scanning rectangle.
    // Compute bounds using the Rectangle inside screenScan if available so the line
    // stays within the visible scan area even after the rectangle dimensions change.
    double startLayoutY = scannerLine.getLayoutY();
    final double[] travelRef = new double[] {0.0};

    try {
      // Find a Rectangle child in the scanner pane which represents the scan area
      javafx.scene.shape.Rectangle scanRect = null;
      for (javafx.scene.Node child : screenScan.getChildren()) {
        if (child instanceof javafx.scene.shape.Rectangle) {
          javafx.scene.shape.Rectangle r = (javafx.scene.shape.Rectangle) child;
          // Prefer the semi-transparent rectangle used as the scanning window (height > 10)
          if (r.getHeight() > 10) {
            scanRect = r;
            break;
          }
        }
      }

      if (scanRect != null) {
        double rectTop = scanRect.getLayoutY();
        double rectBottom = rectTop + scanRect.getHeight();

        // Choose a target Y near the bottom of the rectangle leaving a small margin
        double desiredDownY = rectBottom - 4.0;

        // Compute travel as the distance from the current line position to desiredDownY
        travelRef[0] = desiredDownY - startLayoutY;

        // Ensure travel is positive (if line is below desiredDownY, use absolute distance)
        if (travelRef[0] < 0) {
          travelRef[0] = Math.abs(travelRef[0]);
        }
      } else {
        // Fallback: use a proportional travel based on the pane height
        travelRef[0] = Math.max(80.0, Math.min(220.0, screenScan.getHeight() * 0.45));
      }
    } catch (Exception ignore) {
      // On any failure, fall back to a reasonable default
      travelRef[0] = 160.0;
    }

    // Create a Timeline that moves the layoutY of the line back and forth.
    javafx.animation.Timeline timeline = new javafx.animation.Timeline();
    timeline.setCycleCount(javafx.animation.Animation.INDEFINITE);

    // KeyFrames: move from start to start+travel and back to start over 800ms each way
    javafx.animation.KeyValue kvDown =
        new javafx.animation.KeyValue(
            scannerLine.layoutYProperty(),
            startLayoutY + travelRef[0],
            javafx.animation.Interpolator.EASE_BOTH);
    javafx.animation.KeyFrame kfDown =
        new javafx.animation.KeyFrame(javafx.util.Duration.millis(800), kvDown);

    javafx.animation.KeyValue kvUp =
        new javafx.animation.KeyValue(
            scannerLine.layoutYProperty(), startLayoutY, javafx.animation.Interpolator.EASE_BOTH);
    javafx.animation.KeyFrame kfUp =
        new javafx.animation.KeyFrame(javafx.util.Duration.millis(1600), kvUp);

    timeline.getKeyFrames().addAll(kfDown, kfUp);

    // Disable dragging while the scanner is animating
    scanningInProgress = true;
    // Run the timeline for 5 seconds (scanning), then stop and after a 1s transition show result
    timeline.play();

    javafx.animation.PauseTransition pause =
        new javafx.animation.PauseTransition(javafx.util.Duration.seconds(5.0));
    pause.setOnFinished(
        e -> {
          timeline.stop();

          // Reset the scanner line to its starting position so it appears unchanged after scan
          try {
            scannerLine.setLayoutY(startLayoutY);
          } catch (Exception ignore) {
            // if setting fails, leave the line where it stopped
          }

          // After a short 1 second pause (transition), show the result pane
          javafx.animation.PauseTransition transitionPause =
              new javafx.animation.PauseTransition(javafx.util.Duration.seconds(1.0));
          transitionPause.setOnFinished(
              ev -> {
                // Position the result pane at the scanner's visual position
                try {
                  double resultX = screenScan.getLayoutX() + screenScan.getTranslateX();
                  double resultY = screenScan.getLayoutY() + screenScan.getTranslateY();
                  resultScan.setLayoutX(resultX);
                  resultScan.setLayoutY(resultY);
                  resultScan.setTranslateX(0);
                  resultScan.setTranslateY(0);
                } catch (Exception ignore) {
                }

                screenScan.setVisible(false);
                resultScan.setVisible(true);
                resultScan.toFront();

                // Make result draggable so the user can move it
                attachResultDragHandlers();

                // scanning finished; re-enable dragging (result is draggable instead)
                scanningInProgress = false;
              });
          transitionPause.play();
        });
    pause.play();
  }

  /** Handles pressing the scanAgain button: return to the scanner pane. */
  @javafx.fxml.FXML
  private void onScanAgain(ActionEvent event) {
    if (resultScan != null && screenScan != null) {
      // Remove drag handlers from result pane when returning
      detachResultDragHandlers();
      resultScan.setVisible(false);
      screenScan.setVisible(true);
      screenScan.toFront();
    }
  }

  /**
   * Attach drag handlers to `resultScan` so the user can move it around. Movement is clamped to the
   * parent bounds similar to `screenScan` behaviour.
   */
  private void attachResultDragHandlers() {
    if (resultScan == null || resultDragHandlersAttached) {
      return;
    }

    resultScan.setOnMouseEntered(e -> resultScan.setCursor(javafx.scene.Cursor.HAND));
    resultScan.setOnMouseExited(e -> resultScan.setCursor(javafx.scene.Cursor.DEFAULT));

    resultScan.setOnMousePressed(
        e -> {
          resultDragStartSceneX = e.getSceneX();
          resultDragStartSceneY = e.getSceneY();
          resultStartTranslateX = resultScan.getTranslateX();
          resultStartTranslateY = resultScan.getTranslateY();
        });

    resultScan.setOnMouseDragged(
        e -> {
          double offsetX = e.getSceneX() - resultDragStartSceneX;
          double offsetY = e.getSceneY() - resultDragStartSceneY;

          double desiredTranslateX = resultStartTranslateX + offsetX;
          double desiredTranslateY = resultStartTranslateY + offsetY;

          // Clamp movement to parent bounds
          try {
            Pane parent = (Pane) resultScan.getParent();
            if (parent != null) {
              javafx.geometry.Bounds parentBounds = parent.getLayoutBounds();
              javafx.geometry.Bounds nodeBounds = resultScan.getLayoutBounds();

              double parentWidth = parentBounds.getWidth();
              double parentHeight = parentBounds.getHeight();

              double nodeLayoutX = resultScan.getLayoutX();
              double nodeLayoutY = resultScan.getLayoutY();
              double nodeWidth = nodeBounds.getWidth();
              double nodeHeight = nodeBounds.getHeight();

              if (nodeWidth <= 0) {
                nodeWidth = resultScan.prefWidth(-1);
              }
              if (nodeHeight <= 0) {
                nodeHeight = resultScan.prefHeight(-1);
              }

              double minTranslateX = -nodeLayoutX;
              double maxTranslateX = parentWidth - nodeLayoutX - nodeWidth;

              double minTranslateY = -nodeLayoutY;
              double maxTranslateY = parentHeight - nodeLayoutY - nodeHeight;

              desiredTranslateX =
                  Math.max(minTranslateX, Math.min(maxTranslateX, desiredTranslateX));
              desiredTranslateY =
                  Math.max(minTranslateY, Math.min(maxTranslateY, desiredTranslateY));
            }
          } catch (Exception ignore) {
          }

          resultScan.setTranslateX(desiredTranslateX);
          resultScan.setTranslateY(desiredTranslateY);
        });

    resultDragHandlersAttached = true;
  }

  private void detachResultDragHandlers() {
    if (resultScan == null || !resultDragHandlersAttached) {
      return;
    }
    resultScan.setOnMousePressed(null);
    resultScan.setOnMouseDragged(null);
    resultScan.setOnMouseEntered(null);
    resultScan.setOnMouseExited(null);
    resultDragHandlersAttached = false;
  }

  @Override
  protected PuzzleComponent getPuzzleComponent() {
    return puzzleComponent;
  }

  @Override
  protected void setupPuzzleElements() {
    // Create and initialize a ScanPuzzleComponent if the required nodes are present.
    try {
      if (screenScan != null && resultScan != null && scannerLine != null && chatHelper != null) {
        puzzleComponent =
            currentParticipant.createPuzzleComponent(
                screenScan, resultScan, scannerLine, chatHelper);
        if (puzzleComponent != null) {
          puzzleComponent.initialize();
          // Optionally handle solved callback
          puzzleComponent.onPuzzleSolved(
              () -> {
                System.out.println("Human witness scan puzzle solved");
              });
        }
      }
    } catch (Exception ignore) {
      // Keep non-fatal: if anything fails, continue without puzzle component
    }
  }
}
