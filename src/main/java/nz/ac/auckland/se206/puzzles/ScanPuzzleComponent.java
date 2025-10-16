package nz.ac.auckland.se206.puzzles;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import nz.ac.auckland.se206.controllers.ChatHelper;

/**
 * Puzzle component representing the scanning interaction in the Human Witness flashback.
 *
 * <p>It watches the scanner/result panes for interaction and notifies the ChatHelper when the
 * player inspects the scene. This keeps UI handling in the controller while recording interaction
 * and solved state here.
 */
public class ScanPuzzleComponent implements PuzzleComponent {

  private final Pane screenScan;
  private final Pane resultScan;
  private final ChatHelper chatHelper;

  private boolean interacted = false;
  private boolean solved = false;
  private Runnable onSolvedCallback;

  // Handlers registered via addEventHandler so they won't be overwritten by callers
  private EventHandler<MouseEvent> dragHandler = null;
  private EventHandler<MouseEvent> pressHandler = null;

  // New flags to ensure messages are sent only once per session
  private boolean pressedNoteSent = false;
  private boolean dragInteractionSent = false;
  private boolean resultNoteSent = false;

  private final ChangeListener<Boolean> resultVisibleListener =
      new ChangeListener<Boolean>() {
        @Override
        public void changed(
            ObservableValue<? extends Boolean> obs, Boolean oldVal, Boolean newVal) {
          if (newVal != null && newVal && !solved) {
            solved = true;
            // Inform the model that the player completed the scan
            if (chatHelper != null && !resultNoteSent) {
              try {
                chatHelper.postUserNote("User has got the scanning result");
                resultNoteSent = true;
              } catch (Exception ex) {
                ex.printStackTrace();
                // Fail silently to avoid breaking UI
              }
            }
            if (onSolvedCallback != null) {
              onSolvedCallback.run();
            }
          }
        }
      };

  public ScanPuzzleComponent(
      Pane screenScan, Pane resultScan, Line scannerLine, ChatHelper chatHelper) {
    this.screenScan = screenScan;
    this.resultScan = resultScan;
    this.chatHelper = chatHelper;
  }

  @Override
  public void initialize() {
    // Watch for the user starting to interact by dragging inside the scanner pane
    if (screenScan != null) {
      // Use addEventHandler so controller setOnMouseDragged does not replace this listener
      dragHandler =
          e -> {
            if (!interacted) {
              interacted = true;
            }
            // Send interaction message on the first drag only
            if (!dragInteractionSent && chatHelper != null) {
              dragInteractionSent = true;
              try {
                chatHelper.sendInteractionMessage("Player started dragging the scanner");
              } catch (Exception ex) {
                ex.printStackTrace();
              }
            }
          };
      screenScan.addEventHandler(MouseEvent.MOUSE_DRAGGED, dragHandler);

      // Also listen for mouse press so that clicking/tapping counts as starting scan
      pressHandler =
          e -> {
            if (!interacted) {
              interacted = true;
            }
            // Post a user note for the first press only
            if (!pressedNoteSent && chatHelper != null) {
              pressedNoteSent = true;
              try {
                chatHelper.postUserNote("Started scanning the scene");
              } catch (Exception ex) {
                ex.printStackTrace();
              }
            }
          };
      screenScan.addEventHandler(MouseEvent.MOUSE_PRESSED, pressHandler);
    }

    // Observe when the result pane becomes visible to mark completion
    if (resultScan != null) {
      resultScan.visibleProperty().addListener(resultVisibleListener);
    }
  }

  @Override
  public void cleanUp() {
    // Remove listeners to avoid leaks
    if (screenScan != null) {
      if (dragHandler != null) {
        screenScan.removeEventHandler(MouseEvent.MOUSE_DRAGGED, dragHandler);
        dragHandler = null;
      }
      if (pressHandler != null) {
        screenScan.removeEventHandler(MouseEvent.MOUSE_PRESSED, pressHandler);
        pressHandler = null;
      }
    }
    if (resultScan != null) {
      resultScan.visibleProperty().removeListener(resultVisibleListener);
    }
  }

  @Override
  public boolean isSolved() {
    return solved;
  }

  @Override
  public void onPuzzleSolved(Runnable callback) {
    this.onSolvedCallback = callback;
  }
}
