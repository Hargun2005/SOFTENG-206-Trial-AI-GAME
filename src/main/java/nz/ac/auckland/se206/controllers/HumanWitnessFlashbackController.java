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
  @javafx.fxml.FXML private javafx.scene.shape.Rectangle resultDragArea;
  @javafx.fxml.FXML private javafx.scene.shape.Line scannerLine;
  // scanning area on the background and the inner scan window + button inside the scanner
  @javafx.fxml.FXML private javafx.scene.shape.Rectangle scanningArea;
  @javafx.fxml.FXML private javafx.scene.shape.Rectangle scanScreen;
  @javafx.fxml.FXML private javafx.scene.control.Button scan;
  @javafx.fxml.FXML private javafx.scene.control.Button scanAgain;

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
    // Ensure "scan again" is disabled for this flow
    try {
      if (scanAgain != null) {
        scanAgain.setDisable(true);
        scanAgain.setCursor(Cursor.DEFAULT);
      }
    } catch (Exception ex) {
      ex.printStackTrace();
    }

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
                // Prevent the scanner from being dragged above the left chat rectangle
                try {
                  double chatRectTop = Double.NEGATIVE_INFINITY;
                  for (javafx.scene.Node sib : parent.getChildren()) {
                    if (sib instanceof javafx.scene.shape.Rectangle) {
                      javafx.scene.shape.Rectangle r = (javafx.scene.shape.Rectangle) sib;
                      // Consider rectangles positioned to the left of the scanner pane as
                      // chat/background
                      if (r.getLayoutX() < screenScan.getLayoutX() && r.getWidth() >= 100) {
                        // Prefer the rectangle that sits nearest vertically to the scanner
                        if (chatRectTop == Double.NEGATIVE_INFINITY
                            || Math.abs(r.getLayoutY() - nodeLayoutY)
                                < Math.abs(chatRectTop - nodeLayoutY)) {
                          chatRectTop = r.getLayoutY();
                        }
                      }
                    }
                  }

                  if (chatRectTop != Double.NEGATIVE_INFINITY) {
                    // Compute the minimum translateY so the scanner's layoutY + translateY >=
                    // chatRectTop
                    double minAllowedTranslateY = chatRectTop - nodeLayoutY;
                    minTranslateY = Math.max(minTranslateY, minAllowedTranslateY);

                    // Also prevent horizontal overlap: ensure scanner's left edge stays to the
                    // right
                    // of the chat rectangle's right edge by adjusting minTranslateX.
                    double chatRectRight = Double.NEGATIVE_INFINITY;
                    for (javafx.scene.Node sib : parent.getChildren()) {
                      if (sib instanceof javafx.scene.shape.Rectangle) {
                        javafx.scene.shape.Rectangle r = (javafx.scene.shape.Rectangle) sib;
                        if (r.getLayoutX() < screenScan.getLayoutX() && r.getWidth() >= 100) {
                          double candidateRight = r.getLayoutX() + r.getWidth();
                          if (chatRectRight == Double.NEGATIVE_INFINITY
                              || Math.abs(r.getLayoutY() - nodeLayoutY)
                                  < Math.abs((chatRectRight - r.getWidth()) - nodeLayoutY)) {
                            chatRectRight = candidateRight;
                          }
                        }
                      }
                    }
                    if (chatRectRight != Double.NEGATIVE_INFINITY) {
                      double minAllowedTranslateX = chatRectRight - nodeLayoutX;
                      minTranslateX = Math.max(minTranslateX, minAllowedTranslateX);
                    }
                  }

                  // Prevent scanner from being dragged down to overlap the "Go Back" button
                  try {
                    double goBackTop = Double.NEGATIVE_INFINITY;
                    for (javafx.scene.Node sib : parent.getChildren()) {
                      if (sib instanceof javafx.scene.control.Button) {
                        javafx.scene.control.Button b = (javafx.scene.control.Button) sib;
                        if (b.getText() != null && b.getText().trim().equalsIgnoreCase("Go Back")) {
                          goBackTop = b.getLayoutY();
                          break;
                        }
                      }
                    }
                    if (goBackTop != Double.NEGATIVE_INFINITY) {
                      // ensure the scanner's bottom (layoutY + translateY + nodeHeight) stays above
                      // goBackTop
                      double maxAllowedTranslateY = goBackTop - nodeLayoutY - nodeHeight;
                      maxTranslateY = Math.min(maxTranslateY, maxAllowedTranslateY);
                    }
                  } catch (Exception ex) {
                    ex.printStackTrace();
                    // fall back to previous clamp behaviour
                  }
                } catch (Exception ex) {
                  ex.printStackTrace();
                  // If anything goes wrong, fall back to previous clamp behaviour
                }

                // clamp
                desiredTranslateX =
                    Math.max(minTranslateX, Math.min(maxTranslateX, desiredTranslateX));
                desiredTranslateY =
                    Math.max(minTranslateY, Math.min(maxTranslateY, desiredTranslateY));
              }
            } catch (Exception ex) {
              ex.printStackTrace();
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
              } catch (Exception ex) {
                ex.printStackTrace();
                // safe to ignore if children access fails for any reason
              }
            }
          });
    }

    // If scanningArea, scanScreen and scan button are present, attach listeners to enable the
    // scan button only when the visible scan window is fully within the scanningArea bounds.
    try {
      if (scanningArea != null && scanScreen != null && scan != null) {
        // helper runnable to evaluate containment and update button
        Runnable evaluate =
            () -> {
              boolean contained = isFullyContainedIn(scanScreen, scanningArea);
              // enable only when fully contained and not currently scanning
              javafx.application.Platform.runLater(
                  () -> scan.setDisable(!contained || scanningInProgress));
            };

        // Initial evaluation once layout bounds are valid
        scanningArea.layoutBoundsProperty().addListener((s, o, n) -> evaluate.run());
        scanningArea.localToSceneTransformProperty().addListener((s, o, n) -> evaluate.run());

        scanScreen.layoutBoundsProperty().addListener((s, o, n) -> evaluate.run());
        scanScreen.localToSceneTransformProperty().addListener((s, o, n) -> evaluate.run());

        // Listen for changes to the scanner pane's translate (movement) which affects scene
        // position
        screenScan.translateXProperty().addListener((s, o, n) -> evaluate.run());
        screenScan.translateYProperty().addListener((s, o, n) -> evaluate.run());

        // Also guard against scanning state changes
        // (whenever scanningInProgress changes we should re-evaluate - we do this in code paths
        // that change that flag; add a best-effort listener here by exposing a property would be
        // cleaner but we update scan button after scanning finishes/starts in those places)

        // Do an initial evaluation after next pulse to ensure layout computed
        javafx.application.Platform.runLater(evaluate);
      }
    } catch (Exception ex) {
      ex.printStackTrace();
      // Non-fatal: if anything goes wrong, leave scan button behavior as-is
    }
  }

  /**
   * Returns true if {@code nodeA}'s bounds in scene coordinates are fully contained within {@code
   * nodeB}'s bounds in scene coordinates.
   *
   * <p>Details: - Both nodes' local bounds are converted to scene coordinates via {@code
   * localToScene(getBoundsInLocal())} so the check accounts for translations, layout offsets and
   * transforms. - The check is inclusive: edges that touch are considered contained (>= / <=). - If
   * either node is null or an exception occurs during bounds conversion, the method returns {@code
   * false}.
   */
  private boolean isFullyContainedIn(javafx.scene.Node nodeA, javafx.scene.Node nodeB) {
    try {
      // Convert both nodes' local bounds to scene coordinates to account for position/transforms
      javafx.geometry.Bounds a = nodeA.localToScene(nodeA.getBoundsInLocal());
      javafx.geometry.Bounds b = nodeB.localToScene(nodeB.getBoundsInLocal());

      // Check if nodeA's bounds are fully within nodeB's bounds (inclusive of edges)
      return a.getMinX() >= b.getMinX()
          && a.getMaxX() <= b.getMaxX()
          && a.getMinY() >= b.getMinY()
          && a.getMaxY() <= b.getMaxY();
    } catch (Exception e) {
      return false;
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
      } catch (Exception ex) {
        ex.printStackTrace();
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
    } catch (Exception ex) {
      ex.printStackTrace();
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
          } catch (Exception ex) {
            ex.printStackTrace();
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
                  // Ensure the initial placement is clamped inside the resultDragArea if present
                  ensureResultWithinDragArea();
                } catch (Exception ex) {
                  ex.printStackTrace();
                }

                screenScan.setVisible(false);
                resultScan.setVisible(true);
                resultScan.toFront();

                // Keep the scanAgain button disabled to prevent rescanning
                if (scanAgain != null) {
                  scanAgain.setDisable(true);
                  scanAgain.setCursor(Cursor.DEFAULT);
                }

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
    // Intentionally disabled: we don't allow scanning again on this screen.
    // Keep the button disabled for safety.
    if (scanAgain != null) {
      scanAgain.setDisable(true);
    }
  }

  /**
   * Attach drag handlers to {@code resultScan} so the user can move it around.
   *
   * <p>Handlers installed: - mouse entered/exited: sets the cursor to HAND/DEFAULT - mouse pressed:
   * records the initial scene X/Y and the node's starting translate values - mouse dragged:
   * computes desired translate values and clamps them using {@link
   * #clampResultTranslateToDragArea(double,double)} before applying {@code
   * resultScan.setTranslateX/Y}
   *
   * <p>Behaviour and guarantees: - The method is idempotent: it will not re-install handlers if
   * they were already attached (guarded by {@code resultDragHandlersAttached}). - Movement is
   * clamped to {@code resultDragArea} when present; otherwise it falls back to the parent's layout
   * bounds. The clamping logic accounts for node layoutX/layoutY and node size. - No exceptions are
   * propagated from the handlers; exceptions are intentionally ignored to avoid crashing the UI
   * thread.
   *
   * <p>Threading: this method must be called on the JavaFX Application Thread since it manipulates
   * scene graph nodes.
   */
  private void attachResultDragHandlers() {
    // Return early if resultScan is null or handlers are already attached
    if (resultScan == null || resultDragHandlersAttached) {
      return;
    }

    resultScan.setOnMouseEntered(e -> resultScan.setCursor(Cursor.HAND));
    resultScan.setOnMouseExited(e -> resultScan.setCursor(Cursor.DEFAULT));

    // Store initial positions when mouse is pressed to calculate drag offsets
    resultScan.setOnMousePressed(
        e -> {
          resultDragStartSceneX = e.getSceneX();
          resultDragStartSceneY = e.getSceneY();
          resultStartTranslateX = resultScan.getTranslateX();
          resultStartTranslateY = resultScan.getTranslateY();
        });

    // Update position while dragging, keeping within bounds
    resultScan.setOnMouseDragged(
        e -> {
          double offsetX = e.getSceneX() - resultDragStartSceneX;
          double offsetY = e.getSceneY() - resultDragStartSceneY;

          double desiredTranslateX = resultStartTranslateX + offsetX;
          double desiredTranslateY = resultStartTranslateY + offsetY;

          // Clamp movement to resultDragArea if available, otherwise fallback to parent bounds
          javafx.geometry.Point2D clamped =
              clampResultTranslateToDragArea(desiredTranslateX, desiredTranslateY);

          resultScan.setTranslateX(clamped.getX());
          resultScan.setTranslateY(clamped.getY());
        });

    resultDragHandlersAttached = true;
  }

  /** Ensure current resultScan layout is inside the drag area by adjusting layoutX/Y if needed. */
  private void ensureResultWithinDragArea() {
    if (resultScan == null || resultDragArea == null) {
      return;
    }
    try {
      double nodeWidth = resultScan.getLayoutBounds().getWidth();
      double nodeHeight = resultScan.getLayoutBounds().getHeight();
      if (nodeWidth <= 0) {
        nodeWidth = resultScan.prefWidth(-1);
      }
      if (nodeHeight <= 0) {
        nodeHeight = resultScan.prefHeight(-1);
      }

      double areaLeft = resultDragArea.getLayoutX();
      double areaTop = resultDragArea.getLayoutY();
      double areaRight = areaLeft + resultDragArea.getWidth();
      double areaBottom = areaTop + resultDragArea.getHeight();

      double nodeX = resultScan.getLayoutX();
      double nodeY = resultScan.getLayoutY();

      double minX = areaLeft;
      double maxX = areaRight - nodeWidth;
      double minY = areaTop;
      double maxY = areaBottom - nodeHeight;

      // If the drag area is smaller than the node, pin to area left/top
      if (minX > maxX) {
        maxX = minX;
      }
      if (minY > maxY) {
        maxY = minY;
      }

      double clampedX = Math.max(minX, Math.min(maxX, nodeX));
      double clampedY = Math.max(minY, Math.min(maxY, nodeY));

      resultScan.setLayoutX(clampedX);
      resultScan.setLayoutY(clampedY);
      // keep translate at 0 after initial placement
      resultScan.setTranslateX(0);
      resultScan.setTranslateY(0);
    } catch (Exception ex) {
      ex.printStackTrace();
    }
  }

  /**
   * Clamp proposed translate values so that {@code resultScan} stays fully inside {@code
   * resultDragArea}. If {@code resultDragArea} is missing, clamp to the parent bounds as a
   * fallback.
   *
   * <p>Inputs: - {@code desiredTranslateX}, {@code desiredTranslateY}: the candidate translate
   * values to apply to {@code resultScan} (these are relative offsets added to the node's {@code
   * layoutX/layoutY}).
   *
   * <p>Output: - Returns a {@link javafx.geometry.Point2D} where {@code getX()/getY()} are the
   * clamped translate values safe to pass to {@code resultScan.setTranslateX/Y}.
   *
   * <p>Behaviour and edge cases: - If {@code resultDragArea} is present, the method computes
   * min/max translate values so that the node's layout position plus translate keeps the node fully
   * within the area's bounds. - If the drag area is smaller than the node, the node is pinned to
   * the area's top-left so a consistent position is produced. - If {@code resultDragArea} is absent
   * but {@code resultScan} has a parent Pane, the parent's layout bounds are used for clamping. -
   * The method queries layout bounds and falls back to preferred sizes when width/height are not
   * yet computed (<= 0) to handle initialization timing. - Any exceptions are swallowed and the
   * original desired translate values are returned as a safe fallback.
   *
   * <p>Threading: call on the JavaFX Application Thread only.
   */
  private javafx.geometry.Point2D clampResultTranslateToDragArea(
      double desiredTranslateX, double desiredTranslateY) {
    try {
      // Get node dimensions, falling back to preferred sizes if layout not computed yet
      double nodeWidth = resultScan.getLayoutBounds().getWidth();
      double nodeHeight = resultScan.getLayoutBounds().getHeight();
      if (nodeWidth <= 0) {
        nodeWidth = resultScan.prefWidth(-1);
      }
      if (nodeHeight <= 0) {
        nodeHeight = resultScan.prefHeight(-1);
      }

      double nodeLayoutX = resultScan.getLayoutX();
      double nodeLayoutY = resultScan.getLayoutY();

      if (resultDragArea != null) {
        // Calculate bounds of the drag area
        double areaLeft = resultDragArea.getLayoutX();
        double areaTop = resultDragArea.getLayoutY();
        double areaRight = areaLeft + resultDragArea.getWidth();
        double areaBottom = areaTop + resultDragArea.getHeight();

        // Calculate min/max translate values to keep node within drag area
        double minTranslateX = areaLeft - nodeLayoutX;
        double maxTranslateX = areaRight - nodeLayoutX - nodeWidth;
        double minTranslateY = areaTop - nodeLayoutY;
        double maxTranslateY = areaBottom - nodeLayoutY - nodeHeight;

        // If drag area is smaller than node, pin at min
        if (minTranslateX > maxTranslateX) {
          maxTranslateX = minTranslateX;
        }
        if (minTranslateY > maxTranslateY) {
          maxTranslateY = minTranslateY;
        }

        double clampedX = Math.max(minTranslateX, Math.min(maxTranslateX, desiredTranslateX));
        double clampedY = Math.max(minTranslateY, Math.min(maxTranslateY, desiredTranslateY));

        return new javafx.geometry.Point2D(clampedX, clampedY);
      }

      // If no drag area specified, constrain to parent bounds instead
      Pane parent = (Pane) resultScan.getParent();
      if (parent != null) {
        javafx.geometry.Bounds parentBounds = parent.getLayoutBounds();
        double parentWidth = parentBounds.getWidth();
        double parentHeight = parentBounds.getHeight();

        double minTranslateX = -nodeLayoutX;
        double maxTranslateX = parentWidth - nodeLayoutX - nodeWidth;
        double minTranslateY = -nodeLayoutY;
        double maxTranslateY = parentHeight - nodeLayoutY - nodeHeight;

        double clampedX = Math.max(minTranslateX, Math.min(maxTranslateX, desiredTranslateX));
        double clampedY = Math.max(minTranslateY, Math.min(maxTranslateY, desiredTranslateY));
        return new javafx.geometry.Point2D(clampedX, clampedY);
      }
    } catch (Exception ex) {
      ex.printStackTrace();
    }

    // If anything fails, return original values unchanged
    return new javafx.geometry.Point2D(desiredTranslateX, desiredTranslateY);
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
    } catch (Exception ex) {
      ex.printStackTrace();
      // Keep non-fatal: if anything fails, continue without puzzle component
    }
  }
}
