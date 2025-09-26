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
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class AiWitnessFlashbackController implements Initializable {

  @FXML private Button sendMessageAiWitness;

  @FXML private Button goBackAiWit;

  @FXML private Button accessDataPacket;

  @FXML private TextField textInputDataPacket;

  @FXML private AnchorPane llog;

  @FXML private Pane aiDefendant;

  @FXML private Label timerAiDefendant;

  @FXML private TextArea chatAreaAiWitness;

  @FXML private TextField chatInputAiWitness;

  @FXML private AnchorPane loading;

  private ChatHelper chatHelper;
  private boolean validatedInput = false;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    // Register the timer label with the global timer manager
    GlobalTimerManager.getInstance().registerTimerLabel(timerAiDefendant);

    // Register loading pane with global loading manager
    GlobalLoadingManager.getInstance().registerLoadingPane(loading);

    // Set up click handler for the main pane to hide popup when clicking outside
    aiDefendant.setOnMouseClicked(this::handleMainPaneClick);

    // Set up click handler for the popup to prevent it from closing when clicked
    llog.setOnMouseClicked(
        event -> {
          event.consume(); // Consume the event so it doesn't bubble up to the main pane
        });

    // Initialize chat functionality
    try {
      // Start tracking this character's flashback for shared knowledge
      SharedKnowledgeManager.getInstance().startFlashback("AI Witness");

      chatHelper = new ChatHelper("aiwitness.txt", "AI Witness", chatAreaAiWitness);

      // Refresh shared knowledge in case other characters have had conversations
      chatHelper.refreshSharedKnowledge();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private void handleMainPaneClick(MouseEvent event) {
    // Check if the click was outside the popup
    if (llog.isVisible() && !llog.contains(event.getX(), event.getY())) {
      llog.setVisible(false);
      System.out.println("Data packet popup hidden");
    }
  }

  /**
   * Handles sending messages to the AI Witness.
   *
   * @param event the action event triggered when the user presses Enter or clicks Send
   */
  @FXML
  private void onSendMessageAiWitness(ActionEvent event) {
    String userMessage = chatInputAiWitness.getText().trim();
    if (userMessage.isEmpty()) {
      return;
    }
    // Clear input field immediately for better UX
    chatInputAiWitness.clear();
    // Send the message via ChatHelper
    if (chatHelper != null) {
      chatHelper.sendMessage(userMessage);
    }
  }

  /**
   * Handles navigating back to the main scene from the AI Witness flashback.
   *
   * @param event the action event triggered when the user clicks the "Go Back" button
   */
  @FXML
  private void onGoBackAiWit(ActionEvent event) {
    System.out.println("Go Back from AI Witness clicked");

    // End the flashback knowledge tracking
    SharedKnowledgeManager.getInstance().endFlashback();

    // Save current chat state before navigating away
    if (chatHelper != null) {
      ChatHistoryManager.getInstance().saveChatDisplay("AI Witness", chatAreaAiWitness.getText());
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
      // Debug message
      System.out.println("Successfully navigated back to main page");
    } catch (IOException e) {
      System.err.println("Failed to load main page: " + e.getMessage());
      e.printStackTrace();
    }
  }

  /**
   * Handles showing the data packet popup when the "Decrypt Data Packet/Access Data Packet" button
   * is clicked.
   *
   * @param event
   */
  @FXML
  private void onAccessDataPacket(ActionEvent event) {
    // Debug message
    System.out.println("Access Data Packet clicked");
    // If the input has not been validated, check it
    if (!validatedInput) {
      isValidDataPacketInput();
    } else {
      // If already validated, just show the popup
      llog.setVisible(true);
      System.out.println("Data packet popup shown");
    }
  }

  /**
   * Handles validating the data packet input when the user submits it by pressing enter in the text
   * box.
   *
   * @param event the action event triggered when the user submits the input by pressing enter
   */
  @FXML
  private void onSendInputDataPacket(ActionEvent event) {
    // Debug message
    System.out.println("Data Packet input submitted");
    // If not yet validated, check the input
    if (!validatedInput) {
      isValidDataPacketInput();
    }
  }

  /** Validates the data packet input against the expected passcode. */
  private void isValidDataPacketInput() {
    // Get and trim the input
    String input = textInputDataPacket.getText().trim();
    String message = "";
    // Check against the expected passcode
    if (input.matches("#A26GB7")) {
      // Debug message
      System.out.println("Valid input");
      // Update state to reflect successful validation
      message = "Valid passcode";
      validatedInput = true;
      textInputDataPacket.setVisible(false);
      accessDataPacket.setText("ACCESS DATA PACKET");
      llog.setVisible(true);
    } else {
      // Debug Message
      System.out.println("Invalid input");
      // Tell LLM the input was invalid
      message = "Invalid passcode";
    }
    // Send the message via ChatHelper
    if (chatHelper != null) {
      chatHelper.sendMessage(message);
    }
  }
}
