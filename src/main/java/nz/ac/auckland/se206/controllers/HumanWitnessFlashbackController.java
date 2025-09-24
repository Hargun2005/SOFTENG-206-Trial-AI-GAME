package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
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
import javafx.stage.Stage;
import nz.ac.auckland.se206.ui.animations.GoldenGlowAnimator;

public class HumanWitnessFlashbackController implements Initializable {

  @FXML private Button sendMessageHumanWitness;

  @FXML private Button goBackHumanWit;

  @FXML private Button letter;

  @FXML private Label timerHumanWit;

  @FXML private TextArea chatAreaHumanWitness;

  @FXML private TextField chatInputHumanWitness;

  @FXML private AnchorPane dialpuzzzle;

  @FXML private AnchorPane openletter;

  @FXML private AnchorPane readLetter;

  @FXML private Button openLetter;

  @FXML private Button readLetterButton;

  private ChatHelper chatHelper;

  private GoldenGlowAnimator glowAnimator;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    // Register the timer label with the global timer manager
    GlobalTimerManager.getInstance().registerTimerLabel(timerHumanWit);

    // Initialize chat functionality
    try {
      // Start tracking this character's flashback for shared knowledge
      SharedKnowledgeManager.getInstance().startFlashback("Human Witness");

      chatHelper = new ChatHelper("humanwitness.txt", "Human Witness", chatAreaHumanWitness);

      // Refresh shared knowledge in case other characters have had conversations
      chatHelper.refreshSharedKnowledge();
    } catch (Exception e) {
      e.printStackTrace();
    }

    // Add pulsing golden glow effect to the button
    setupGoldenGlowAnimation();
  }

  /** Sets up a flickering golden glow animation for the letter button. */
  private void setupGoldenGlowAnimation() {
    glowAnimator = new GoldenGlowAnimator(letter);
    glowAnimator.startAnimation();
  }

  /**
   * Handles sending messages to the Human Witness.
   *
   * @param event the action event triggered when the user presses Enter or clicks Send
   */
  @FXML
  private void onSendMessageHumanWitness(ActionEvent event) {
    String userMessage = chatInputHumanWitness.getText().trim();
    if (userMessage.isEmpty()) {
      return;
    }

    chatInputHumanWitness.clear();

    if (chatHelper != null) {
      chatHelper.sendMessage(userMessage);
    }
  }

  @FXML
  private void onGoBackHumanWit(ActionEvent event) {
    System.out.println("Go Back from Human Witness clicked");

    // End the flashback knowledge tracking
    SharedKnowledgeManager.getInstance().endFlashback();

    // Save current chat state before navigating away
    if (chatHelper != null) {
      ChatHistoryManager.getInstance()
          .saveChatDisplay("Human Witness", chatAreaHumanWitness.getText());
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

  @FXML
  private void onLetter(ActionEvent event) {
    System.out.println("Letter button clicked");

    // Stop the glowing animation using the animator
    if (glowAnimator != null) {
      glowAnimator.stopAnimation();
    }

    // Show the dialog puzzle
    if (dialpuzzzle != null) {
      dialpuzzzle.setVisible(true);
      dialpuzzzle.toFront(); // Bring to front to ensure it's visible
      System.out.println("Dialog puzzle displayed");
    }
  }

  @FXML
  private void onOpenLetter(ActionEvent event) {
    System.out.println("Open Letter button clicked");
    // Hide the dial puzzle and show the open letter
    if (dialpuzzzle != null) {
      dialpuzzzle.setVisible(false);
    }
    if (openletter != null) {
      openletter.setVisible(true);
      openletter.toFront();
      System.out.println("Open letter displayed");
    }
  }

  @FXML
  private void onReadLetter(ActionEvent event) {
    System.out.println("Read Letter button clicked");
    // Hide the open letter and show the final letter content
    if (openletter != null) {
      openletter.setVisible(false);
    }
    if (readLetter != null) {
      readLetter.setVisible(true);
      readLetter.toFront();
      System.out.println("Letter content displayed");
    }
  }

  // Dial control methods - these can be implemented later with puzzle logic
  @FXML
  private void onDial1Up(ActionEvent event) {
    System.out.println("Dial 1 Up clicked");
    // TODO: Implement dial rotation logic
  }

  @FXML
  private void onDial1Down(ActionEvent event) {
    System.out.println("Dial 1 Down clicked");
    // TODO: Implement dial rotation logic
  }

  @FXML
  private void onDial2Up(ActionEvent event) {
    System.out.println("Dial 2 Up clicked");
    // TODO: Implement dial rotation logic
  }

  @FXML
  private void onDial2Down(ActionEvent event) {
    System.out.println("Dial 2 Down clicked");
    // TODO: Implement dial rotation logic
  }

  @FXML
  private void onDial3Up(ActionEvent event) {
    System.out.println("Dial 3 Up clicked");
    // TODO: Implement dial rotation logic
  }

  @FXML
  private void onDial3Down(ActionEvent event) {
    System.out.println("Dial 3 Down clicked");
    // TODO: Implement dial rotation logic
  }

  @FXML
  private void onDIal4Up(ActionEvent event) {
    System.out.println("Dial 4 Up clicked");
    // TODO: Implement dial rotation logic
  }

  @FXML
  private void onDial4Down(ActionEvent event) {
    System.out.println("Dial 4 Down clicked");
    // TODO: Implement dial rotation logic
  }
}
