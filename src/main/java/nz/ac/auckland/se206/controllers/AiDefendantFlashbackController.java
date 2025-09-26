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

  @FXML private Button sendMessageAiDefendant;

  @FXML private Button goBackAidDef;

  @FXML private Button viewRiskAssesment;

  @FXML private AnchorPane riskAssessmentPopup;

  @FXML private Pane aiDefendant;

  @FXML private Label timerAiDefendant;

  @FXML private TextArea chatAreaAiDefendant;

  @FXML private TextField chatInputAiDefendant;

  @FXML private AnchorPane loading;

  @FXML private Slider protocol_slider;

  @FXML private Slider risk_slider;

  @FXML private Slider threat_slider;

  @FXML private ImageView decision_matrix;

  private ChatHelper chatHelper;

  private static final double CORRECT_THREAT_VALUE = 90.0;
  private static final double CORRECT_RISK_VALUE = 10.0;
  private static final double CORRECT_PROTOCOL_VALUE = 0.0;
  private static final String DEFAULT_ACCENT = "";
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

    if (protocol_slider != null && risk_slider != null && threat_slider != null) {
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

  private void initializeSliders() {
    protocol_slider.setMin(0);
    protocol_slider.setMax(100);
    protocol_slider.setValue(50);
    protocol_slider.setBlockIncrement(10);
    protocol_slider.setSnapToTicks(true);
    protocol_slider.setMajorTickUnit(10);
    protocol_slider.setMinorTickCount(0);

    risk_slider.setMin(0);
    risk_slider.setMax(100);
    risk_slider.setValue(50);
    risk_slider.setBlockIncrement(10);
    risk_slider.setSnapToTicks(true);
    risk_slider.setMajorTickUnit(10);
    risk_slider.setMinorTickCount(0);

    threat_slider.setMin(0);
    threat_slider.setMax(100);
    threat_slider.setValue(50);
    threat_slider.setBlockIncrement(10);
    threat_slider.setSnapToTicks(true);
    threat_slider.setMajorTickUnit(10);
    threat_slider.setMinorTickCount(0);

    ChangeListener<Number> listener = new SliderChangeListener();
    protocol_slider.valueProperty().addListener(listener);
    risk_slider.valueProperty().addListener(listener);
    threat_slider.valueProperty().addListener(listener);

    protocol_slider
        .valueChangingProperty()
        .addListener(
            (obs, wasChanging, changing) -> {
              if (!changing) {
                protocol_slider.setValue(Math.round(protocol_slider.getValue() / 10.0) * 10.0);
              }
            });
    risk_slider
        .valueChangingProperty()
        .addListener(
            (obs, wasChanging, changing) -> {
              if (!changing) {
                risk_slider.setValue(Math.round(risk_slider.getValue() / 10.0) * 10.0);
              }
            });
    threat_slider
        .valueChangingProperty()
        .addListener(
            (obs, wasChanging, changing) -> {
              if (!changing) {
                threat_slider.setValue(Math.round(threat_slider.getValue() / 10.0) * 10.0);
              }
            });

    updateSliderColours();
  }

  private class SliderChangeListener implements ChangeListener<Number> {
    @Override
    public void changed(ObservableValue<? extends Number> obs, Number o, Number n) {
      recordSliderInteraction();
      updateSliderColours();
      validateSliderValues();
    }
  }

  private void recordSliderInteraction() {
    if (!hasInteractedWithSliders && chatHelper != null) {
      hasInteractedWithSliders = true;
      chatHelper.sendInteractionMessage(
          "Started adjusting the AI decision matrix sliders to understand the defendant's"
              + " reasoning");
    }
  }

  private boolean isAtTarget(double value, double target) {
    return Math.abs(value - target) < 0.1;
  }

  private void updateSliderColours() {
    applyVisual(protocol_slider, isNearTarget(protocol_slider.getValue(), CORRECT_PROTOCOL_VALUE));
    applyVisual(risk_slider, isNearTarget(risk_slider.getValue(), CORRECT_RISK_VALUE));
    applyVisual(threat_slider, isNearTarget(threat_slider.getValue(), CORRECT_THREAT_VALUE));
  }

  private void applyVisual(Slider slider, boolean correct) {
    if (slider == null) {
      return;
    }
    slider.setStyle(DEFAULT_ACCENT);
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

  private boolean isNearTarget(double value, double target) {
    return Math.abs(value - target) <= 1.0;
  }

  private void validateSliderValues() {
    boolean ok =
        isAtTarget(threat_slider.getValue(), CORRECT_THREAT_VALUE)
            && isAtTarget(risk_slider.getValue(), CORRECT_RISK_VALUE)
            && isAtTarget(protocol_slider.getValue(), CORRECT_PROTOCOL_VALUE);
    if (ok && !puzzleSolvedAnnounced) {
      puzzleSolvedAnnounced = true;
      onPuzzleSolved();
    }
  }

  private void onPuzzleSolved() {
    if (decision_matrix != null) {
      decision_matrix.setVisible(false);
      decision_matrix.setDisable(true);
    }
    if (protocol_slider != null) {
      protocol_slider.setVisible(false);
      protocol_slider.setDisable(true);
    }
    if (risk_slider != null) {
      risk_slider.setVisible(false);
      risk_slider.setDisable(true);
    }
    if (threat_slider != null) {
      threat_slider.setVisible(false);
      threat_slider.setDisable(true);
    }
    showRiskAssessmentPopup();
    if (chatHelper != null) {
      chatHelper.postUserNote(
          "Successfully matched the AI's decision-making parameters, revealing the risk"
              + " assessment");
      if (!announcedAssessmentOnce) {
        announcedAssessmentOnce = true;
        chatHelper.postAiHint(
            "Emergency override authorised. Parameters matched. Revealing assessment: The decision"
                + " was optimal, neutralising a catastrophic threat with calculated, minimal"
                + " collateral loss.");
      }
    }
  }

  private void showRiskAssessmentPopup() {
    if (riskAssessmentPopup == null) {
      return;
    }
    riskAssessmentPopup.setDisable(false);
    riskAssessmentPopup.setManaged(true);
    riskAssessmentPopup.setMouseTransparent(false);
    riskAssessmentPopup.setOpacity(1.0);
    riskAssessmentPopup.setVisible(true);
    Platform.runLater(() -> riskAssessmentPopup.toFront());
  }

  private void handleMainPaneClick(MouseEvent event) {
    if (!riskAssessmentPopup.isVisible()) {
      return;
    }
    javafx.geometry.Point2D localPoint =
        riskAssessmentPopup.sceneToLocal(event.getSceneX(), event.getSceneY());
    boolean clickInside = riskAssessmentPopup.getBoundsInLocal().contains(localPoint);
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
