package nz.ac.auckland.se206.puzzles;

import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import nz.ac.auckland.se206.controllers.ChatHelper;

/**
 * Puzzle component for handling passcode-based puzzles.
 * Extracted from AiWitnessFlashbackController for reusability.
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
  public void cleanup() {
    // Remove event handlers if needed
    inputField.setOnAction(null);
    submitButton.setOnAction(null);
  }

  @Override
  public boolean isSolved() {
    return solved;
  }

  @Override
  public void onPuzzleSolved(Runnable callback) {
    this.onSolvedCallback = callback;
  }

  /**
   * Validates the passcode input.
   */
  public void validateInput() {
    if (validated) {
      // If already validated, just show the popup
      showPopup();
      return;
    }

    String input = inputField.getText().trim();
    String message;

    if (input.matches(correctPasscode)) {
      System.out.println("Valid input");
      message = "Valid passcode";
      validated = true;
      solved = true;
      inputField.setVisible(false);
      submitButton.setText("ACCESS DATA PACKET");
      showPopup();
      
      if (onSolvedCallback != null) {
        onSolvedCallback.run();
      }
    } else {
      System.out.println("Invalid input");
      message = "Invalid passcode";
    }

    // Send the message via ChatHelper
    if (chatHelper != null) {
      chatHelper.sendMessage(message);
    }
  }

  /**
   * Shows the popup.
   */
  private void showPopup() {
    if (popup != null) {
      popup.setVisible(true);
      System.out.println("Data packet popup shown");
    }
  }
}
