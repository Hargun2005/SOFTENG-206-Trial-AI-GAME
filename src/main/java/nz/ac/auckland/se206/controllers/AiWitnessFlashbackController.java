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

    chatInputAiWitness.clear();

    if (chatHelper != null) {
      chatHelper.sendMessage(userMessage);
    }
  }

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

      System.out.println("Successfully navigated back to main page");
    } catch (IOException e) {
      System.err.println("Failed to load main page: " + e.getMessage());
      e.printStackTrace();
    }
  }

  @FXML
  private void onAccessDataPacket(ActionEvent event) {
    System.out.println("Access Data Packet clicked");
    if (!validatedInput) {
      isValidDataPacketInput();
    } else {
      llog.setVisible(true);
      System.out.println("Data packet popup shown");
    }
  }

  @FXML
  private void onSendInputDataPacket(ActionEvent event) {
    System.out.println("Data Packet input submitted");
    if (!validatedInput) {
      isValidDataPacketInput();
    }
  }

  private void isValidDataPacketInput() {
    String input = textInputDataPacket.getText().trim();
    String message = "";
    input.matches("#A26GB7");
    if (input.matches("#A26GB7")) {
      System.out.println("Valid input");
      message = "Valid passcode";
      validatedInput = true;
      textInputDataPacket.setVisible(false);
      accessDataPacket.setText("ACCESS DATA PACKET");
      llog.setVisible(true);
    } else {
      System.out.println("Invalid input");
      message = "Invalid passcode";
    }
    if (chatHelper != null) {
      chatHelper.sendMessage(message);
    }
  }
}
