package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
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
import javafx.util.Duration;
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

  @FXML private AnchorPane loading;

  @FXML private Button openLetter;

  @FXML private Button readLetterButton;

  // Dial buttons
  @FXML private Button dial1Up;
  @FXML private Button dial1Down;
  @FXML private Button dial2Up;
  @FXML private Button dial2Down;
  @FXML private Button dial3Up;
  @FXML private Button dial3Down;
  @FXML private Button dial4Up;
  @FXML private Button dial4Down;

  // Dial 1 images
  @FXML private javafx.scene.image.ImageView organic;
  @FXML private javafx.scene.image.ImageView money;
  @FXML private javafx.scene.image.ImageView house;

  // Dial 2 images
  @FXML private javafx.scene.image.ImageView drone;
  @FXML private javafx.scene.image.ImageView chemical;
  @FXML private javafx.scene.image.ImageView robot;

  // Dial 3 images
  @FXML private javafx.scene.image.ImageView wind;
  @FXML private javafx.scene.image.ImageView fence;
  @FXML private javafx.scene.image.ImageView night;

  // Dial 4 images
  @FXML private javafx.scene.image.ImageView brokenheart;
  @FXML private javafx.scene.image.ImageView deadleaf;
  @FXML private javafx.scene.image.ImageView loss;

  // Feedback indicators
  @FXML private javafx.scene.image.ImageView correctDial1;
  @FXML private javafx.scene.image.ImageView wrongDial1;
  @FXML private javafx.scene.image.ImageView correctDial2;
  @FXML private javafx.scene.image.ImageView wrongDial2;
  @FXML private javafx.scene.image.ImageView correctDial3;
  @FXML private javafx.scene.image.ImageView wrongDial3;
  @FXML private javafx.scene.image.ImageView correctDial4;
  @FXML private javafx.scene.image.ImageView wrongDial4;

  @FXML private Label orderFeedback;

  // Current dial positions (0, 1, or 2 for each dial)
  private int dial1Position = 1; // Starting with money visible
  private int dial2Position = 2; // Starting with robot visible
  private int dial3Position = 2; // Starting with night visible
  private int dial4Position = 2; // Starting with loss visible

  private ChatHelper chatHelper;
  private GoldenGlowAnimator glowAnimator;

  // Track if player has interacted with puzzle (to record it only once)
  private boolean hasInteractedWithPuzzle = false;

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

    // Initialize dial displays to show the starting images
    initializeDials();
  }

  /** Initialize all dials to their starting positions. */
  private void initializeDials() {
    updateDial1Display();
    updateDial2Display();
    updateDial3Display();
    updateDial4Display();
  }

  /** Records player interaction with puzzle (called only once per session). */
  private void recordPuzzleInteraction() {
    if (!hasInteractedWithPuzzle) {
      hasInteractedWithPuzzle = true;
      if (chatHelper != null) {
        showLoadingAnimation();
        chatHelper.sendInteractionMessage(
            "Started examining and manipulating the memory dial puzzle");
      }
      System.out.println("Recorded puzzle interaction for AI awareness");
    }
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

    // Show loading animation during API response
    showLoadingAnimation();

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

    // Check if puzzle has been solved in this session using global state
    GameSession session = GameSession.getInstance();
    if (!session.isHumanMemoryPuzzleSolved()) {
      System.out.println("Puzzle not yet solved - showing dial puzzle");
      // Hide other panes first
      if (openletter != null) {
        openletter.setVisible(false);
      }
      if (readLetter != null) {
        readLetter.setVisible(false);
      }
      // Show the dialog puzzle for first time
      dialpuzzzle.setVisible(true);
      dialpuzzzle.toFront(); // Bring to front to ensure it's visible
      System.out.println("Dialog puzzle displayed");
    } else {
      System.out.println("Puzzle already solved - skipping to read letter");
      // Hide all other panes first
      if (openletter != null) {
        openletter.setVisible(false);
      }
      if (dialpuzzzle != null) {
        dialpuzzzle.setVisible(false);
      }
      // Skip puzzle and go directly to read letter pane
      if (readLetter != null) {
        readLetter.setVisible(true);
        readLetter.toFront();
        System.out.println("Read letter displayed directly");
      }
    }
  }

  @FXML
  private void onOpenLetter(ActionEvent event) {
    System.out.println("Open Letter button clicked");

    // Validate the puzzle pattern
    validatePuzzlePattern();
  }

  @FXML
  private void onReadLetter(ActionEvent event) {
    System.out.println("Read Letter button clicked");

    // Record this interaction for AI awareness using ChatHelper
    if (chatHelper != null) {
      showLoadingAnimation();
      chatHelper.sendInteractionMessage(
          "Opened and is reading the letter that was hidden behind the puzzle");
    }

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

  /**
   * Provides visual feedback for button clicks by briefly reducing the opacity of the button's
   * arrow image.
   */
  private void animateButtonClick(Button button) {
    javafx.scene.image.ImageView imageView = (javafx.scene.image.ImageView) button.getGraphic();
    if (imageView != null) {
      // Create a brief opacity animation
      javafx.animation.Timeline timeline = new javafx.animation.Timeline();
      javafx.animation.KeyFrame keyFrame1 =
          new javafx.animation.KeyFrame(
              javafx.util.Duration.millis(0),
              new javafx.animation.KeyValue(imageView.opacityProperty(), 1.0));
      javafx.animation.KeyFrame keyFrame2 =
          new javafx.animation.KeyFrame(
              javafx.util.Duration.millis(100),
              new javafx.animation.KeyValue(imageView.opacityProperty(), 0.3));
      javafx.animation.KeyFrame keyFrame3 =
          new javafx.animation.KeyFrame(
              javafx.util.Duration.millis(200),
              new javafx.animation.KeyValue(imageView.opacityProperty(), 1.0));
      timeline.getKeyFrames().addAll(keyFrame1, keyFrame2, keyFrame3);
      timeline.play();
    }
  }

  // Dial control methods with image cycling functionality
  @FXML
  private void onDial1Up(ActionEvent event) {
    System.out.println("Dial 1 Up clicked");
    recordPuzzleInteraction(); // Record that player is interacting with puzzle
    animateButtonClick(dial1Up);

    // Move up only if not at the top (position 2)
    if (dial1Position < 2) {
      dial1Position++;
      updateDial1Display();
    } else {
      System.out.println("Dial 1 already at top position (house)");
    }
  }

  @FXML
  private void onDial1Down(ActionEvent event) {
    System.out.println("Dial 1 Down clicked");
    recordPuzzleInteraction(); // Record that player is interacting with puzzle
    animateButtonClick(dial1Down);

    // Move down only if not at the bottom (position 0)
    if (dial1Position > 0) {
      dial1Position--;
      updateDial1Display();
    } else {
      System.out.println("Dial 1 already at bottom position (organic)");
    }
  }

  @FXML
  private void onDial2Up(ActionEvent event) {
    System.out.println("Dial 2 Up clicked");
    recordPuzzleInteraction(); // Record that player is interacting with puzzle
    animateButtonClick(dial2Up);

    // Move up only if not at the top (position 2)
    if (dial2Position < 2) {
      dial2Position++;
      updateDial2Display();
    } else {
      System.out.println("Dial 2 already at top position (robot)");
    }
  }

  @FXML
  private void onDial2Down(ActionEvent event) {
    System.out.println("Dial 2 Down clicked");
    recordPuzzleInteraction(); // Record that player is interacting with puzzle
    animateButtonClick(dial2Down);

    // Move down only if not at the bottom (position 0)
    if (dial2Position > 0) {
      dial2Position--;
      updateDial2Display();
    } else {
      System.out.println("Dial 2 already at bottom position (drone)");
    }
  }

  @FXML
  private void onDial3Up(ActionEvent event) {
    System.out.println("Dial 3 Up clicked");
    recordPuzzleInteraction(); // Record that player is interacting with puzzle
    animateButtonClick(dial3Up);

    // Move up only if not at the top (position 2)
    if (dial3Position < 2) {
      dial3Position++;
      updateDial3Display();
    } else {
      System.out.println("Dial 3 already at top position (night)");
    }
  }

  @FXML
  private void onDial3Down(ActionEvent event) {
    System.out.println("Dial 3 Down clicked");
    recordPuzzleInteraction(); // Record that player is interacting with puzzle
    animateButtonClick(dial3Down);

    // Move down only if not at the bottom (position 0)
    if (dial3Position > 0) {
      dial3Position--;
      updateDial3Display();
    } else {
      System.out.println("Dial 3 already at bottom position (wind)");
    }
  }

  @FXML
  private void onDIal4Up(ActionEvent event) {
    System.out.println("Dial 4 Up clicked");
    recordPuzzleInteraction(); // Record that player is interacting with puzzle
    animateButtonClick(dial4Up);

    // Move up only if not at the top (position 2)
    if (dial4Position < 2) {
      dial4Position++;
      updateDial4Display();
    } else {
      System.out.println("Dial 4 already at top position (loss)");
    }
  }

  @FXML
  private void onDial4Down(ActionEvent event) {
    System.out.println("Dial 4 Down clicked");
    recordPuzzleInteraction(); // Record that player is interacting with puzzle
    animateButtonClick(dial4Down);

    // Move down only if not at the bottom (position 0)
    if (dial4Position > 0) {
      dial4Position--;
      updateDial4Display();
    } else {
      System.out.println("Dial 4 already at bottom position (brokenheart)");
    }
  } // Helper methods to update dial displays

  private void updateDial1Display() {
    // Hide all dial 1 images
    organic.setVisible(false);
    money.setVisible(false);
    house.setVisible(false);

    // Show the current image based on position
    switch (dial1Position) {
      case 0:
        organic.setVisible(true);
        System.out.println("Dial 1 showing: organic");
        break;
      case 1:
        money.setVisible(true);
        System.out.println("Dial 1 showing: money");
        break;
      case 2:
        house.setVisible(true);
        System.out.println("Dial 1 showing: house");
        break;
    }
  }

  private void updateDial2Display() {
    // Hide all dial 2 images
    drone.setVisible(false);
    chemical.setVisible(false);
    robot.setVisible(false);

    // Show the current image based on position
    switch (dial2Position) {
      case 0:
        drone.setVisible(true);
        System.out.println("Dial 2 showing: drone");
        break;
      case 1:
        chemical.setVisible(true);
        System.out.println("Dial 2 showing: chemical");
        break;
      case 2:
        robot.setVisible(true);
        System.out.println("Dial 2 showing: robot");
        break;
    }
  }

  private void updateDial3Display() {
    // Hide all dial 3 images
    wind.setVisible(false);
    fence.setVisible(false);
    night.setVisible(false);

    // Show the current image based on position
    switch (dial3Position) {
      case 0:
        wind.setVisible(true);
        System.out.println("Dial 3 showing: wind");
        break;
      case 1:
        fence.setVisible(true);
        System.out.println("Dial 3 showing: fence");
        break;
      case 2:
        night.setVisible(true);
        System.out.println("Dial 3 showing: night");
        break;
    }
  }

  private void updateDial4Display() {
    // Hide all dial 4 images
    brokenheart.setVisible(false);
    deadleaf.setVisible(false);
    loss.setVisible(false);

    // Show the current image based on position
    switch (dial4Position) {
      case 0:
        brokenheart.setVisible(true);
        System.out.println("Dial 4 showing: brokenheart");
        break;
      case 1:
        deadleaf.setVisible(true);
        System.out.println("Dial 4 showing: deadleaf");
        break;
      case 2:
        loss.setVisible(true);
        System.out.println("Dial 4 showing: loss");
        break;
    }
  }

  /**
   * Validates the current puzzle pattern and provides feedback. Correct pattern: organic(0),
   * drone(0), wind(0), brokenheart(0) OR deadleaf(1)
   */
  private void validatePuzzlePattern() {
    // Define the correct pattern: organic, drone, wind, and (brokenheart OR deadleaf)
    boolean dial1Correct = (dial1Position == 0); // organic
    boolean dial2Correct = (dial2Position == 0); // drone
    boolean dial3Correct = (dial3Position == 0); // wind
    boolean dial4Correct = (dial4Position == 0 || dial4Position == 1); // brokenheart OR deadleaf

    boolean puzzleSolved = dial1Correct && dial2Correct && dial3Correct && dial4Correct;

    if (puzzleSolved) {
      // Show success feedback and proceed to next stage
      showSuccessFeedback();
    } else {
      // Show failure feedback with specific indicators
      showFailureFeedback(dial1Correct, dial2Correct, dial3Correct, dial4Correct);
    }
  }

  /** Shows success feedback with checkmarks and proceeds to open the letter. */
  private void showSuccessFeedback() {
    System.out.println("Puzzle solved correctly!");

    // Mark puzzle as solved in global session state
    GameSession session = GameSession.getInstance();
    session.setHumanMemoryPuzzleSolved();

    // Record this interaction for AI awareness using ChatHelper
    if (chatHelper != null) {
      showLoadingAnimation();
      chatHelper.sendInteractionMessage(
          "Successfully solved the memory dial puzzle, revealing the hidden letter");
    }

    // Show checkmarks on all dials
    correctDial1.setVisible(true);
    correctDial2.setVisible(true);
    correctDial3.setVisible(true);
    correctDial4.setVisible(true);

    // Show "SOLVED" message in green with larger font
    orderFeedback.setText("SOLVED");
    orderFeedback.setStyle("-fx-text-fill: green; -fx-font-size: 30px; -fx-font-weight: bold;");
    orderFeedback.setVisible(true);

    // Create a timeline to delay the transition
    javafx.animation.Timeline successTimeline = new javafx.animation.Timeline();
    javafx.animation.KeyFrame delayFrame =
        new javafx.animation.KeyFrame(
            javafx.util.Duration.seconds(1.5), // 1.5 second delay
            e -> {
              // Hide feedback
              hideAllFeedback();

              // Permanently hide dial puzzle for this session since it's solved
              if (dialpuzzzle != null) {
                dialpuzzzle.setVisible(false);
                dialpuzzzle.setDisable(true); // Also disable it to prevent any interaction
                System.out.println("Dial puzzle permanently hidden for this session");
              }

              // Proceed to open letter
              if (openletter != null) {
                openletter.setVisible(true);
                openletter.toFront();
                System.out.println("Letter opened successfully!");
              }
            });
    successTimeline.getKeyFrames().add(delayFrame);
    successTimeline.play();
  }

  /** Shows failure feedback with wrong/correct indicators and try again message. */
  private void showFailureFeedback(
      boolean dial1Correct, boolean dial2Correct, boolean dial3Correct, boolean dial4Correct) {
    System.out.println("Puzzle pattern incorrect!");

    // Record this failed attempt for AI awareness using ChatHelper
    if (chatHelper != null) {
      showLoadingAnimation();
      chatHelper.sendInteractionMessage(
          "Attempted to solve the memory dial puzzle but the combination was incorrect");
    }

    // Show appropriate feedback for each dial
    if (dial1Correct) {
      correctDial1.setVisible(true);
    } else {
      wrongDial1.setVisible(true);
    }

    if (dial2Correct) {
      correctDial2.setVisible(true);
    } else {
      wrongDial2.setVisible(true);
    }

    if (dial3Correct) {
      correctDial3.setVisible(true);
    } else {
      wrongDial3.setVisible(true);
    }

    if (dial4Correct) {
      correctDial4.setVisible(true);
    } else {
      wrongDial4.setVisible(true);
    }

    // Show "TRY AGAIN" message
    orderFeedback.setText("TRY AGAIN");
    orderFeedback.setStyle("-fx-text-fill: red; -fx-font-size: 30px; -fx-font-weight: bold;");
    orderFeedback.setVisible(true);

    // Create a timeline to hide feedback after delay
    javafx.animation.Timeline failureTimeline = new javafx.animation.Timeline();
    javafx.animation.KeyFrame delayFrame =
        new javafx.animation.KeyFrame(
            javafx.util.Duration.seconds(2.0), // 2 second delay
            e -> {
              hideAllFeedback();
              System.out.println("Feedback cleared - try again!");
            });
    failureTimeline.getKeyFrames().add(delayFrame);
    failureTimeline.play();
  }

  /** Hides all feedback indicators and messages. */
  private void hideAllFeedback() {
    // Hide all correct indicators
    correctDial1.setVisible(false);
    correctDial2.setVisible(false);
    correctDial3.setVisible(false);
    correctDial4.setVisible(false);

    // Hide all wrong indicators
    wrongDial1.setVisible(false);
    wrongDial2.setVisible(false);
    wrongDial3.setVisible(false);
    wrongDial4.setVisible(false);

    // Hide feedback message
    orderFeedback.setVisible(false);
    orderFeedback.setText("");
  }

  /**
   * Shows the loading animation for 4 seconds to indicate AI is processing a response. Call this
   * method whenever sending an interaction message to the AI.
   */
  private void showLoadingAnimation() {
    // Show loading animation
    loading.setVisible(true);

    // Hide loading animation after 1.5 seconds
    Timeline hideLoadingTimeline =
        new Timeline(
            new KeyFrame(
                Duration.seconds(1.5),
                e -> {
                  loading.setVisible(false);
                }));
    hideLoadingTimeline.play();
  }
}
