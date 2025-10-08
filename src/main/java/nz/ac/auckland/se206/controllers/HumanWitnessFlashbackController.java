package nz.ac.auckland.se206.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import nz.ac.auckland.se206.participants.HumanWitnessParticipant;
import nz.ac.auckland.se206.puzzles.PuzzleComponent;
import nz.ac.auckland.se206.ui.animations.GoldenGlowAnimator;

public class HumanWitnessFlashbackController extends BaseFlashbackController {

  // Human Witness specific FXML elements
  @FXML private Button letter;
  @FXML private AnchorPane dialpuzzzle;
  @FXML private AnchorPane openletter;
  @FXML private AnchorPane readLetter;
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

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    // Add pulsing golden glow effect to the button
    setupGoldenGlowAnimation();

    // Initialize common functionality
    initializeCommon(new HumanWitnessParticipant());

    // Initialize dial displays to show the starting images
    initializeDials();
  }

  @Override
  protected void setupPuzzleElements() {
    if (dial1Up != null && dial2Up != null && dial3Up != null && dial4Up != null) {
      // Create dial buttons array
      Button[][] dialButtons = {
        {dial1Up, dial1Down},
        {dial2Up, dial2Down},
        {dial3Up, dial3Down},
        {dial4Up, dial4Down}
      };

      // Create dial images array
      ImageView[][] dialImages = {
        {organic, money, house},
        {drone, chemical, robot},
        {wind, fence, night},
        {brokenheart, deadleaf, loss}
      };

      // Target positions: organic(0), drone(0), wind(0), brokenheart(0) OR deadleaf(1)
      int[] targetPositions = {0, 0, 0, 0};

      // Correct and wrong indicators
      ImageView[] correctIndicators = {correctDial1, correctDial2, correctDial3, correctDial4};
      ImageView[] wrongIndicators = {wrongDial1, wrongDial2, wrongDial3, wrongDial4};

      puzzleComponent =
          currentParticipant.createPuzzleComponent(
              dialButtons,
              dialImages,
              targetPositions,
              correctIndicators,
              wrongIndicators,
              orderFeedback,
              chatHelper);
      if (puzzleComponent != null) {
        puzzleComponent.initialize();
        puzzleComponent.onPuzzleSolved(this::onPuzzleSolved);
      }
    }
  }

  @Override
  protected PuzzleComponent getPuzzleComponent() {
    return puzzleComponent;
  }

  /** Handles puzzle solved event. */
  private void onPuzzleSolved() {
    // Mark puzzle as solved in global session state
    GameSession session = GameSession.getInstance();
    session.setHumanMemoryPuzzleSolved();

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
              // Hides the feedback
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

  /** Initialize all dials to their starting positions. */
  private void initializeDials() {
    updateDial1Display();
    updateDial2Display();
    updateDial3Display();
    updateDial4Display();
  }

  /** Sets up a flickering golden glow animation for the letter button. */
  private void setupGoldenGlowAnimation() {
    glowAnimator = new GoldenGlowAnimator(letter);
    glowAnimator.startAnimation();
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

    // Validate the puzzle pattern using puzzle component
    if (puzzleComponent != null) {
      ((nz.ac.auckland.se206.puzzles.DialPuzzleComponent) puzzleComponent).validatePuzzlePattern();
    }
  }

  @FXML
  private void onReadLetter(ActionEvent event) {
    System.out.println("Read Letter button clicked");

    // Record this interaction for AI awareness using ChatHelper
    if (chatHelper != null) {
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

  // Dial control methods - now handled by puzzle component
  @FXML
  private void onDial1Up(ActionEvent event) {
    if (puzzleComponent != null) {
      ((nz.ac.auckland.se206.puzzles.DialPuzzleComponent) puzzleComponent).onDialUp(0);
    }
  }

  @FXML
  private void onDial1Down(ActionEvent event) {
    if (puzzleComponent != null) {
      ((nz.ac.auckland.se206.puzzles.DialPuzzleComponent) puzzleComponent).onDialDown(0);
    }
  }

  @FXML
  private void onDial2Up(ActionEvent event) {
    if (puzzleComponent != null) {
      ((nz.ac.auckland.se206.puzzles.DialPuzzleComponent) puzzleComponent).onDialUp(1);
    }
  }

  @FXML
  private void onDial2Down(ActionEvent event) {
    if (puzzleComponent != null) {
      ((nz.ac.auckland.se206.puzzles.DialPuzzleComponent) puzzleComponent).onDialDown(1);
    }
  }

  @FXML
  private void onDial3Up(ActionEvent event) {
    if (puzzleComponent != null) {
      ((nz.ac.auckland.se206.puzzles.DialPuzzleComponent) puzzleComponent).onDialUp(2);
    }
  }

  @FXML
  private void onDial3Down(ActionEvent event) {
    if (puzzleComponent != null) {
      ((nz.ac.auckland.se206.puzzles.DialPuzzleComponent) puzzleComponent).onDialDown(2);
    }
  }

  @FXML
  private void onDial4Up(ActionEvent event) {
    if (puzzleComponent != null) {
      ((nz.ac.auckland.se206.puzzles.DialPuzzleComponent) puzzleComponent).onDialUp(3);
    }
  }

  @FXML
  private void onDial4Down(ActionEvent event) {
    if (puzzleComponent != null) {
      ((nz.ac.auckland.se206.puzzles.DialPuzzleComponent) puzzleComponent).onDialDown(3);
    }
  }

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
}
