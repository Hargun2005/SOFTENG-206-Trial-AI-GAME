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
  // whether we've hidden the instruction text after the first drag
  private boolean hasHiddenInstructionText = false;

  @Override
  public void initialize(URL location, ResourceBundle resources) {

    initializeCommon(new HumanWitnessParticipant());

    // Make the screenScan pane draggable and show hand cursor on hover
    if (screenScan != null) {
      screenScan.setOnMouseEntered(e -> screenScan.setCursor(Cursor.HAND));
      screenScan.setOnMouseExited(e -> screenScan.setCursor(Cursor.DEFAULT));

      screenScan.setOnMousePressed(
          e -> {
            scanDragStartSceneX = e.getSceneX();
            scanDragStartSceneY = e.getSceneY();
            // record starting translate values (use translate for smooth movement)
            scanStartTranslateX = screenScan.getTranslateX();
            scanStartTranslateY = screenScan.getTranslateY();
          });

      screenScan.setOnMouseDragged(
          e -> {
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

    // If there's no scanner line, fall back to immediate behavior
    if (scannerLine == null) {
      screenScan.setVisible(false);
      resultScan.setVisible(true);
      resultScan.toFront();
      return;
    }

    // Ensure scannerLine is visible and brought to front within the screenScan pane
    scannerLine.setVisible(true);
    scannerLine.toFront();

    // We'll animate the scanner line moving vertically across the scanning rectangle.
    // Compute bounds: use the parent rectangle position if available, otherwise use
    // reasonable defaults relative to the line's current layoutY.
    double startLayoutY = scannerLine.getLayoutY();
    // target offset (pixels) to move down then up; tune as needed
    double travel = 160.0;

    // Create a Timeline that moves the layoutY of the line back and forth.
    javafx.animation.Timeline timeline = new javafx.animation.Timeline();
    timeline.setCycleCount(javafx.animation.Animation.INDEFINITE);

    // KeyFrames: move from start to start+travel and back to start over 800ms each way
    javafx.animation.KeyValue kvDown =
        new javafx.animation.KeyValue(
            scannerLine.layoutYProperty(),
            startLayoutY + travel,
            javafx.animation.Interpolator.EASE_BOTH);
    javafx.animation.KeyFrame kfDown =
        new javafx.animation.KeyFrame(javafx.util.Duration.millis(800), kvDown);

    javafx.animation.KeyValue kvUp =
        new javafx.animation.KeyValue(
            scannerLine.layoutYProperty(), startLayoutY, javafx.animation.Interpolator.EASE_BOTH);
    javafx.animation.KeyFrame kfUp =
        new javafx.animation.KeyFrame(javafx.util.Duration.millis(1600), kvUp);

    timeline.getKeyFrames().addAll(kfDown, kfUp);

    // Run the timeline for ~2 seconds (two passes: down+up), then stop and show result
    timeline.play();

    javafx.animation.PauseTransition pause =
        new javafx.animation.PauseTransition(javafx.util.Duration.seconds(2.0));
    pause.setOnFinished(
        e -> {
          timeline.stop();
          // Reset line position
          scannerLine.setLayoutY(startLayoutY);
          // Show result pane
          screenScan.setVisible(false);
          resultScan.setVisible(true);
          resultScan.toFront();
        });
    pause.play();
  }

  /** Handles pressing the scanAgain button: return to the scanner pane. */
  @javafx.fxml.FXML
  private void onScanAgain(ActionEvent event) {
    if (resultScan != null && screenScan != null) {
      resultScan.setVisible(false);
      screenScan.setVisible(true);
      screenScan.toFront();
    }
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
