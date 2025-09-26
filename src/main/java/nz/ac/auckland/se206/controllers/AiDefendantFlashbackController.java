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

public class AiDefendantFlashbackController implements Initializable {

  @FXML private Button sendMessageAiDefendant;

  @FXML private Button goBackAidDef;

  @FXML private Button viewRiskAssesment;

  @FXML private AnchorPane riskAssessmentPopup;

  @FXML private Pane aiDefendant;

  @FXML private Label timerAiDefendant;

  @FXML private TextArea chatAreaAiDefendant;

  @FXML private TextField chatInputAiDefendant;

  @FXML private AnchorPane loading;

  private ChatHelper chatHelper;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    // Register the timer label with the global timer manager
    GlobalTimerManager.getInstance().registerTimerLabel(timerAiDefendant);

    // Register loading pane with global loading manager
    GlobalLoadingManager.getInstance().registerLoadingPane(loading);

    // Set up click handler for the main pane to hide popup when clicking outside
    aiDefendant.setOnMouseClicked(this::handleMainPaneClick);

    // Set up click handler for the popup to prevent it from closing when clicked
    riskAssessmentPopup.setOnMouseClicked(
        event -> {
          event.consume(); // Consume the event so it doesn't bubble up to the main pane
        });

    // Initialize chat functionality
    try {

      // Start tracking this character's flashback for shared knowledge
      SharedKnowledgeManager.getInstance().startFlashback("AI Defendant");

      chatHelper = new ChatHelper("aidefendant.txt", "AI Defendant", chatAreaAiDefendant);

      // Refresh shared knowledge in case other characters have had conversations
      chatHelper.refreshSharedKnowledge();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private void handleMainPaneClick(MouseEvent event) {
    // Check if the click was outside the popup
    if (riskAssessmentPopup.isVisible()
        && !riskAssessmentPopup.contains(event.getX(), event.getY())) {
      riskAssessmentPopup.setVisible(false);
      System.out.println("Risk assessment popup hidden");
    }
  }

  /**
   * Handles sending messages to the AI Defendant.
   *
   * @param event the action event triggered when the user presses Enter or clicks Send
   */
  @FXML
  private void onSendMessageAiDefendant(ActionEvent event) {
    // Get the user's message and trim whitespace
    String userMessage = chatInputAiDefendant.getText().trim();
    if (userMessage.isEmpty()) {
      return;
    }
    // Clear the input field immediately for better UX
    chatInputAiDefendant.clear();
    // Send the message via ChatHelper
    if (chatHelper != null) {
      chatHelper.sendMessage(userMessage);
    }
  }

  @FXML
  private void onGoBackAiDef(ActionEvent event) {
    System.out.println("Go Back from AI Defendant clicked");

    // End the flashback knowledge tracking
    SharedKnowledgeManager.getInstance().endFlashback();

    // Save current chat state before navigating away
    if (chatHelper != null) {
      ChatHistoryManager.getInstance()
          .saveChatDisplay("AI Defendant", chatAreaAiDefendant.getText());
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
  private void onViewRiskAssesment(ActionEvent event) {
    System.out.println("View Risk Assessment clicked");
    // Show the risk assessment popup
    riskAssessmentPopup.setVisible(true);
    if (chatHelper != null) {
      chatHelper.sendMessage("**ACCESSING RISK ASSESSMENT**");
    }
  }
}
