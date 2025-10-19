package nz.ac.auckland.se206.puzzles;

import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import nz.ac.auckland.se206.controllers.ChatHelper;

/**
 * Puzzle component for handling passcode-based puzzles. Extracted from AiWitnessFlashbackController
 * for reusability.
 */
public class PasscodePuzzleComponent implements PuzzleComponent {
  private final TextField inputField;
  private final Button submitButton;
  private final String correctPasscode;
  private final AnchorPane popup;
  private final ChatHelper chatHelper;
  private Runnable onSolvedCallback;
  private boolean solved = false;
  private boolean validated = false;

  /**
   * Creates a new passcode puzzle component.
   *
   * @param inputField the text field for passcode input
   * @param submitButton the button to submit the passcode
   * @param correctPasscode the correct passcode to validate against
   * @param popup the popup to show when passcode is correct
   * @param chatHelper the chat helper for interaction messages
   */
  public PasscodePuzzleComponent(
      TextField inputField,
      Button submitButton,
      String correctPasscode,
      AnchorPane popup,
      ChatHelper chatHelper) {
    this.inputField = inputField;
    this.submitButton = submitButton;
    this.correctPasscode = correctPasscode;
    this.popup = popup;
    this.chatHelper = chatHelper;
  }

  @Override
  public void initialize() {
    // Set up input field action
    inputField.setOnAction(event -> validateInput());

    // Set up submit button action
    submitButton.setOnAction(event -> validateInput());
  }

  @Override
  public void cleanUp() {
    // Remove event handlers if needed
    inputField.setOnAction(null);
    submitButton.setOnAction(null);
  }

  @Override
  public boolean isSolved() {
    return solved; // return whether the puzzle is solved
  }

  @Override
  public void onPuzzleSolved(Runnable callback) {
    this.onSolvedCallback = callback; // store the callback
  }

  /** Validates the passcode input. */
  public void validateInput() {
    if (validated) {
      // If already validated, just show the popup
      showPopup();
      return;
    }

    String input = inputField.getText().trim(); // get trimmed input
    if (input.matches(correctPasscode)) { // check if input matches the passcode
      System.out.println("Valid input");
      if (chatHelper != null) {
        chatHelper.postUserNote( // log successful access
            "Player entered the correct passcode and clicked 'decrypt data packet'."); // log
                                                                                       // successful
                                                                                       // access to
                                                                                       // data
      }
      validated = true;
      solved = true;
      inputField.setVisible(false); // hide input field
      submitButton.setText("ACCESS DATA PACKET"); // change the button text
      showPopup(); // show the popup

      if (onSolvedCallback != null) {
        onSolvedCallback.run(); // invoke the solved callback
      }
    } else { // ifpasscode is incorrect
      System.out.println("Invalid input");
      if (chatHelper != null) {
        chatHelper.postUserNote(
            "Player entered an incorrect passcode."); // log failed access attempt
      }
    }
  }

  /** Shows the popup. */
  private void showPopup() {
    if (popup != null) {
      popup.setVisible(true); // show the data packet popup
      System.out.println("Data packet popup shown");
    }
  }
}
