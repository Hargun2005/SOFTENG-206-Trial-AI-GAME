package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.util.Duration;
import nz.ac.auckland.se206.participants.Participant;
import nz.ac.auckland.se206.puzzles.PuzzleComponent;
import nz.ac.auckland.se206.ui.ButtonUtils;

/**
 * Base controller for all flashback scenes. Handles common flashback functionality including chat,
 * timer, and navigation.
 */
public abstract class BaseFlashbackController implements Initializable {
  // Common FXML elements
  @FXML protected Button sendMessage;
  @FXML protected Button goBack;
  @FXML protected Label timer;
  @FXML protected TextArea chatArea;
  @FXML protected TextField chatInput;
  @FXML protected AnchorPane loading;
  @FXML protected Pane mainPane;

  // Common fields
  protected ChatHelper chatHelper;
  protected Participant currentParticipant;
  protected PuzzleComponent puzzleComponent;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    // This will be called by subclasses after they set up their specific elements
  }

  /**
   * Initializes common functionality for all flashback controllers.
   *
   * @param participant the participant for this flashback
   */
  protected void initializeCommon(Participant participant) {
    this.currentParticipant = participant;

    // Register the timer label with the global timer manager
    GlobalTimerManager.getInstance().registerTimerLabel(timer);

    // Register loading pane with global loading manager
    GlobalLoadingManager.getInstance().registerLoadingPane(loading);

    // Initialize chat functionality
    try {
      // Start tracking this character's flashback for shared knowledge
      SharedKnowledgeManager.getInstance().startFlashback(participant.getDisplayName());

      chatHelper =
          new ChatHelper(participant.getPromptFile(), participant.getDisplayName(), chatArea);

      // Refresh shared knowledge in case other characters have had conversations
      chatHelper.refreshSharedKnowledge();

      // Scroll to bottom to show latest messages when flashback opens
      chatHelper.scrollToBottomOnOpen();
    } catch (Exception e) {
      e.printStackTrace();
    }

    // Set up puzzle elements
    setupPuzzleElements();

    if (goBack != null) {
      goBack.setDisable(true);
      PauseTransition pt = new PauseTransition(Duration.seconds(2));
      pt.setOnFinished(e -> goBack.setDisable(false));
      pt.play();

      // Apply button click effects
      javafx.application.Platform.runLater(
          () -> {
            ButtonUtils.applyClickEffects(goBack);

            // Apply effects to send button if available
            if (sendMessage != null) {
              ButtonUtils.applyClickEffects(sendMessage);
            }
          });
    }
  }

  /** Sets up participant-specific puzzle elements. Must be implemented by subclasses. */
  protected abstract void setupPuzzleElements();

  /**
   * Gets the puzzle component for this flashback. Must be implemented by subclasses.
   *
   * @return the puzzle component
   */
  protected abstract PuzzleComponent getPuzzleComponent();

  /**
   * Handles sending messages to the participant.
   *
   * @param event the action event triggered when the user presses Enter or clicks Send
   */
  @FXML
  protected void onSendMessage(ActionEvent event) {
    // Get the user's message and trim whitespace
    String userMessage = chatInput.getText().trim();
    if (userMessage.isEmpty()) {
      return;
    }
    // Clear the input field immediately for better UX
    chatInput.clear();
    // Send the message via ChatHelper
    if (chatHelper != null) {
      chatHelper.sendMessage(userMessage);
    }
  }

  /**
   * Handles navigating back to the main scene from the flashback.
   *
   * @param event the action event triggered when the user clicks the "Go Back" button
   */
  @FXML
  protected void onGoBack(ActionEvent event) {
    System.out.println("Go Back from " + currentParticipant.getDisplayName() + " clicked");

    // End the flashback knowledge tracking
    SharedKnowledgeManager.getInstance().endFlashback();

    // Save current chat state before navigating away
    if (chatHelper != null) {
      ChatHistoryManager.getInstance()
          .saveChatDisplay(currentParticipant.getDisplayName(), chatArea.getText());
    }

    // Clean up puzzle component
    if (puzzleComponent != null) {
      puzzleComponent.cleanUp();
    }

    try {
      // Load the main.fxml page
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
      Parent root = loader.load();

      // Get the MainController instance to update verdict button state
      MainController mainController = loader.getController();
      if (mainController != null) {
        mainController.checkAndEnableVerdictButton();
      }

      // Get the current stage
      Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

      // Set the new scene
      Scene scene = new Scene(root);
      stage.setScene(scene);
      stage.show();

      System.out.println("Successfully navigated back to main page");
    } catch (IOException e) {
      System.err.println("Failed to load main page: " + e.getMessage());
      e.printStackTrace();
    }
  }
}
