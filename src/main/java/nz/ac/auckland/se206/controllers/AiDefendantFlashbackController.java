package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class AiDefendantFlashbackController implements Initializable {

  /** Listener that reacts to slider value changes and triggers validation and visuals. */
  private class SliderChangeListener implements ChangeListener<Number> {
    @Override
    public void changed(ObservableValue<? extends Number> obs, Number o, Number n) {
      recordSliderInteraction();
      updateSliderColours();
      validateSliderValues();
    }
  }

  private static final double CORRECT_THREAT_VALUE = 90.0;
  private static final double CORRECT_RISK_VALUE = 10.0;
  private static final double CORRECT_PROTOCOL_VALUE = 0.0;
  private static final String DEFAULT_ACCENT = "";

  @FXML private Button sendMessageAiDefendant;
  @FXML private Button goBackAidDef;
  @FXML private Button viewRiskAssesment;
  @FXML private AnchorPane riskAssessmentPopup;
  @FXML private Pane aiDefendant;
  @FXML private Label timerAiDefendant;
  @FXML private TextArea chatAreaAiDefendant;
  @FXML private TextField chatInputAiDefendant;
  @FXML private AnchorPane loading;
  @FXML private Slider protocolSlider;
  @FXML private Slider riskSlider;
  @FXML private Slider threatSlider;
  @FXML private ImageView decisionMatrix;

  private ChatHelper chatHelper;
  private boolean hasInteractedWithSliders = false;
  private boolean announcedAssessmentOnce = false;
  private boolean puzzleSolvedAnnounced = false;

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

    if (protocolSlider != null && riskSlider != null && threatSlider != null) {
      initializeSliders();
    }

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

  /**
   * Initialises the three sliders with bounds, tick configuration, listeners and colour feedback.
   * Ensures values snap to tens and triggers validation on change.
   */
  private void initializeSliders() {
    // Configure protocol slider
    protocolSlider.setMin(0);
    protocolSlider.setMax(100);
    protocolSlider.setValue(50);
    protocolSlider.setBlockIncrement(10);
    protocolSlider.setSnapToTicks(true);
    protocolSlider.setMajorTickUnit(10);
    protocolSlider.setMinorTickCount(0);
    // Configure risk slider
    riskSlider.setMin(0);
    riskSlider.setMax(100);
    riskSlider.setValue(50);
    riskSlider.setBlockIncrement(10);
    riskSlider.setSnapToTicks(true);
    riskSlider.setMajorTickUnit(10);
    riskSlider.setMinorTickCount(0);
    // Configure threat slider
    threatSlider.setMin(0);
    threatSlider.setMax(100);
    threatSlider.setValue(50);
    threatSlider.setBlockIncrement(10);
    threatSlider.setSnapToTicks(true);
    threatSlider.setMajorTickUnit(10);
    threatSlider.setMinorTickCount(0);
    // Add listener to handle changes
    ChangeListener<Number> listener = new SliderChangeListener();
    protocolSlider.valueProperty().addListener(listener);
    riskSlider.valueProperty().addListener(listener);
    threatSlider.valueProperty().addListener(listener);
    // Add listener to snap values to nearest 10 when user stops dragging
    protocolSlider
        .valueChangingProperty()
        .addListener(
            (obs, wasChanging, changing) -> {
              if (!changing) {
                protocolSlider.setValue(Math.round(protocolSlider.getValue() / 10.0) * 10.0);
              }
            });
    // Add listener to snap values to nearest 10 when user stops dragging
    riskSlider
        .valueChangingProperty()
        .addListener(
            (obs, wasChanging, changing) -> {
              if (!changing) {
                riskSlider.setValue(Math.round(riskSlider.getValue() / 10.0) * 10.0);
              }
            });
    // Add listener to snap values to nearest 10 when user stops dragging
    threatSlider
        .valueChangingProperty()
        .addListener(
            (obs, wasChanging, changing) -> {
              if (!changing) {
                threatSlider.setValue(Math.round(threatSlider.getValue() / 10.0) * 10.0);
              }
            });
    // Initial colour update
    updateSliderColours();
  }

  /** Records the first interaction with sliders and informs the chat helper once. */
  private void recordSliderInteraction() {
    // Sends a hint message the first time the user interacts with any slider
    if (!hasInteractedWithSliders && chatHelper != null) {
      hasInteractedWithSliders = true;
      chatHelper.sendInteractionMessage(
          "Started adjusting the AI decision matrix sliders to understand the defendant's"
              + " reasoning");
    }
  }

  /** Returns true if a value matches a target within a small tolerance. */
  private boolean isAtTarget(double value, double target) {
    return Math.abs(value - target) < 0.1;
  }

  /** Updates slider thumb colours to give immediate correctness feedback. */
  private void updateSliderColours() {
    // apply visual styles based on proximity to correct values
    applyVisual(protocolSlider, isNearTarget(protocolSlider.getValue(), CORRECT_PROTOCOL_VALUE));
    applyVisual(riskSlider, isNearTarget(riskSlider.getValue(), CORRECT_RISK_VALUE));
    applyVisual(threatSlider, isNearTarget(threatSlider.getValue(), CORRECT_THREAT_VALUE));
  }

  /** Applies visual style to the slider thumb indicating correctness state. */
  private void applyVisual(Slider slider, boolean correct) {
    // Safety check
    if (slider == null) {
      return;
    }
    // Set the default style
    slider.setStyle(DEFAULT_ACCENT);
    // Update the thumb and track styles on the JavaFX Application Thread
    Platform.runLater(
        () -> {
          Node track = slider.lookup(".track");
          Node thumb = slider.lookup(".thumb");
          String green = "-fx-background-color: #00ff00;";
          String reset = "";
          if (track != null) {
            track.setStyle(reset);
          }
          if (thumb != null) {
            thumb.setStyle(correct ? green : reset);
          }
        });
  }

  /** Returns true if value is within one unit of the target. */
  private boolean isNearTarget(double value, double target) {
    // Checks if the value is within 1 unit of the target
    return Math.abs(value - target) <= 1.0;
  }

  /** Validates all three sliders against target values and announces success once. */
  private void validateSliderValues() {
    // Check if all sliders are at their correct target values
    boolean ok =
        isAtTarget(threatSlider.getValue(), CORRECT_THREAT_VALUE)
            && isAtTarget(riskSlider.getValue(), CORRECT_RISK_VALUE)
            && isAtTarget(protocolSlider.getValue(), CORRECT_PROTOCOL_VALUE);
    // If all correct and not yet announced, show the result
    if (ok && !puzzleSolvedAnnounced) {
      puzzleSolvedAnnounced = true;
      onPuzzleSolved();
    }
  }

  /** Handles UI state and messaging when the slider puzzle is solved. */
  private void onPuzzleSolved() {
    // Disable sliders and decision matrix to prevent further interaction
    if (decisionMatrix != null) {
      decisionMatrix.setVisible(false);
      decisionMatrix.setDisable(true);
    }
    if (protocolSlider != null) {
      protocolSlider.setVisible(false);
      protocolSlider.setDisable(true);
    }
    if (riskSlider != null) {
      riskSlider.setVisible(false);
      riskSlider.setDisable(true);
    }
    if (threatSlider != null) {
      threatSlider.setVisible(false);
      threatSlider.setDisable(true);
    }
    // Show the risk assessment popup
    showRiskAssessmentPopup();
    if (chatHelper != null) {
      chatHelper.postUserNote(
          "Successfully matched the AI's decision-making parameters, revealing the risk"
              + " assessment");
      // Give the hint only once
      if (!announcedAssessmentOnce) {
        announcedAssessmentOnce = true;
        chatHelper.postAiHint(
            "Emergency override authorised. Parameters matched. Revealing assessment: The decision"
                + " was optimal, neutralising a catastrophic threat with calculated, minimal"
                + " collateral loss.");
      }
    }
  }

  /** Shows the risk assessment popup pane and brings it to front. */
  private void showRiskAssessmentPopup() {
    // Safety check in case called before initialization
    if (riskAssessmentPopup == null) {
      return;
    }
    // Make the popup visible and interactive
    riskAssessmentPopup.setDisable(false);
    riskAssessmentPopup.setManaged(true);
    riskAssessmentPopup.setMouseTransparent(false);
    riskAssessmentPopup.setOpacity(1.0);
    riskAssessmentPopup.setVisible(true);
    // Bring to front on the JavaFX Application Thread
    Platform.runLater(() -> riskAssessmentPopup.toFront());
  }

  /** Hides the popup when clicking outside of it on the main pane. */
  private void handleMainPaneClick(MouseEvent event) {
    // Only hide if the popup is currently visible
    if (!riskAssessmentPopup.isVisible()) {
      return;
    }
    // Check if the click was outside the popup bounds
    javafx.geometry.Point2D localPoint =
        riskAssessmentPopup.sceneToLocal(event.getSceneX(), event.getSceneY());
    boolean clickInside = riskAssessmentPopup.getBoundsInLocal().contains(localPoint);
    // If the click was outside, hide the popup
    if (!clickInside) {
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
    showRiskAssessmentPopup();
    // Do not trigger the model here to avoid extra assessment messages
  }
}
