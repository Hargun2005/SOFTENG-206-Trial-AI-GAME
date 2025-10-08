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
import javafx.stage.Stage;

/** Controller for the main page scene. Handles navigation to different character interactions. */
public class MainController implements Initializable {
  public static boolean hasShownHumanWitnessSlideshow = false;
  public static boolean hasShownAiDefendantSlideshow = false;
  public static boolean hasShownAiWitnessSlideshow = false;

  /**
   * Static method to update verdict button state when returning from character interactions. This
   * can be called from other controllers without needing a reference to MainController.
   */
  public static void updateVerdictButtonState() {
    // This method can be called from other controllers to trigger a check
    // The actual implementation will be handled by the MainController instance
    System.out.println("Verdict button state update requested");
  }

  @FXML private Button verdictButton;
  @FXML private Button soundButton;
  @FXML private javafx.scene.image.ImageView soundOn;
  @FXML private javafx.scene.image.ImageView soundOff;

  private boolean isSoundOn = true;
  private javafx.scene.media.MediaPlayer mediaPlayer;

  @FXML private Button aiDefendantFlashback;
  @FXML private Button aiWitnessFlashback;
  @FXML private Button humanWitnessFlashback;
  @FXML private Label timer;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    // Register the timer label with the global timer manager
    GlobalTimerManager.getInstance().registerTimerLabel(timer);

    // Start the timer if it's not already running
    if (!GlobalTimerManager.getInstance().isRunning()) {
      GlobalTimerManager.getInstance().startTimer();
      soundOn.setVisible(true);
      soundOff.setVisible(false);
      playIntroductionAudio();
    }

    // Disable the verdict button initially
    verdictButton.setDisable(true);

    // Check if verdict button should be enabled (in case returning from character interactions)
    checkAndEnableVerdictButton();
  }

  /** Plays the introduction audio if sound is enabled. */
  private void playIntroductionAudio() {
    if (isSoundOn) {
      String audioPath = getClass().getResource("/sounds/newIntroduction.mp3").toExternalForm();
      javafx.scene.media.Media media = new javafx.scene.media.Media(audioPath);
      mediaPlayer = new javafx.scene.media.MediaPlayer(media);
      mediaPlayer.play();
    }
  }

  /**
   * Checks if all three characters have been interacted with and enables the verdict button if so.
   * This method should be called whenever returning from a character interaction.
   */
  /**
   * Checks if user has completed full conversations with all characters and enables verdict button
   * accordingly. A complete conversation means sending a typed message AND receiving a response.
   */
  public void checkAndEnableVerdictButton() {
    // Check that the user has completed full conversations with all three characters
    boolean aiDefendantMessaged =
        ChatHistoryManager.getInstance().hasUserTypedMessage("AI Defendant");
    boolean aiWitnessMessaged = ChatHistoryManager.getInstance().hasUserTypedMessage("AI Witness");
    boolean humanWitnessMessaged =
        ChatHistoryManager.getInstance().hasUserTypedMessage("Human Witness");

    // Enable the verdict button only if user has completed conversations with all three characters
    if (aiDefendantMessaged && aiWitnessMessaged && humanWitnessMessaged) {
      verdictButton.setDisable(false);
      System.out.println(
          "User has completed conversations with all characters - Verdict button enabled!");
    } else {
      // Disable the verdict button if user hasn't completed conversations with all characters
      verdictButton.setDisable(true);
      System.out.println(
          "User hasn't completed conversations with all characters - Verdict button disabled");
      System.out.println(
          "Full conversations completed - AI Defendant: "
              + aiDefendantMessaged
              + ", AI Witness: "
              + aiWitnessMessaged
              + ", Human Witness: "
              + humanWitnessMessaged);
    }
  }

  /**
   * Handles the sound button click to toggle background music on and off.
   *
   * @param event the action event triggered by clicking the sound button
   */
  @FXML
  private void onSoundButton(ActionEvent event) {
    // Only toggle if mediaPlayer is initialized
    if (mediaPlayer == null) {
      return;
    }
    // Toggle sound state
    if (mediaPlayer.getStatus() == javafx.scene.media.MediaPlayer.Status.PLAYING) {
      mediaPlayer.pause();
      soundOn.setVisible(false);
      soundOff.setVisible(true);
    } else {
      mediaPlayer.play();
      soundOn.setVisible(true);
      soundOff.setVisible(false);
    }
  }

  /**
   * Generic method to handle flashback button clicks for all character types. Determines whether to
   * show the character's slideshow (first time) or directly navigate to the chat interface
   * (subsequent times).
   *
   * @param event the ActionEvent triggered by clicking a flashback button
   * @param hasShownSlideshow boolean flag indicating if the slideshow has been shown before
   * @param slideshowFxml the FXML file path for the character's slideshow scene
   * @param chatFxml the FXML file path for the character's chat interface
   * @param setHasShownSlideshow Consumer function to update the slideshow shown flag
   */
  private void handleFlashbackButton(
      ActionEvent event,
      boolean hasShownSlideshow,
      String slideshowFxml,
      String chatFxml,
      java.util.function.Consumer<Boolean> setHasShownSlideshow) {
    // Debug message to indicate which button was clicked
    System.out.println(chatFxml + " flashback button clicked!");
    // Get the current stage from the event source
    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    // If slideshow hasn't been shown yet, load and show it
    if (!hasShownSlideshow) {
      setHasShownSlideshow.accept(true);
      try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(slideshowFxml));
        Parent root = loader.load();
        // Register timer with slideshow controller
        Object controller = loader.getController();
        // Start the correct slideshow and navigate to memory scene on completion
        if (controller instanceof AiDefendantSlideshowController) {
          ((AiDefendantSlideshowController) controller).registerWithGlobalTimer();
          ((AiDefendantSlideshowController) controller)
              .startSlideshow(() -> showChatScene(stage, chatFxml));
        } else if (controller instanceof AiWitnessSlideshowController) {
          ((AiWitnessSlideshowController) controller).registerWithGlobalTimer();
          ((AiWitnessSlideshowController) controller)
              .startSlideshow(() -> showChatScene(stage, chatFxml));
        } else if (controller instanceof HumanWitnessSlideshowController) {
          ((HumanWitnessSlideshowController) controller).registerWithGlobalTimer();
          ((HumanWitnessSlideshowController) controller)
              .startSlideshow(() -> showChatScene(stage, chatFxml));
        }
        // Set the slideshow scene on the stage
        stage.setScene(new Scene(root));
        stage.show();
      } catch (IOException e) {
        System.err.println("Failed to load the slideshow FXML file: " + slideshowFxml);
        e.printStackTrace();
      }
      // If slideshow has already been shown, directly navigate to chat interface
    } else {
      showChatScene(stage, chatFxml);
    }
  }

  /** Loads the given chat FXML and sets it on the provided stage. */
  private void showChatScene(Stage stage, String chatFxml) {
    // Load the chat interface FXML
    try {
      Parent chatRoot = FXMLLoader.load(getClass().getResource(chatFxml));
      stage.setScene(new Scene(chatRoot));
    } catch (IOException e) {
      // debug message for exceptions
      System.err.println("Failed to load the chat FXML file: " + chatFxml);
      e.printStackTrace();
    }
  }

  /**
   * Handles the AI Defendant flashback button click. On first click, shows the AI Defendant
   * slideshow introduction before navigating to chat. On subsequent clicks, directly navigates to
   * the AI Defendant chat interface.
   *
   * @param event the ActionEvent triggered by clicking the AI Defendant flashback button
   */
  @FXML
  private void onAiDefendantFlashbackPressed(ActionEvent event) {
    // Use the generic handler for flashback buttons
    handleFlashbackButton(
        event,
        hasShownAiDefendantSlideshow,
        "/fxml/aiDefendantSlideshow.fxml",
        "/fxml/aiDefendantFlashback.fxml",
        value -> hasShownAiDefendantSlideshow = value);
  }

  /**
   * Handles the AI Witness flashback button click. On first click, shows the AI Witness slideshow
   * introduction before navigating to chat. On subsequent clicks, directly navigates to the AI
   * Witness chat interface.
   *
   * @param event the ActionEvent triggered by clicking the AI Witness flashback button
   */
  @FXML
  private void onAiWitnessFlashback(ActionEvent event) {
    // Use the generic handler for flashback buttons
    handleFlashbackButton(
        event,
        hasShownAiWitnessSlideshow,
        "/fxml/aiWitnessSlideshow.fxml",
        "/fxml/aiWitnessFlashback.fxml",
        value -> hasShownAiWitnessSlideshow = value);
  }

  /**
   * Handles the Human Witness flashback button click. On first click, shows the Human Witness
   * slideshow introduction before navigating to chat. On subsequent clicks, directly navigates to
   * the Human Witness chat interface.
   *
   * @param event the ActionEvent triggered by clicking the Human Witness flashback button
   */
  @FXML
  private void onHumanWitnessFlashback(ActionEvent event) {
    // Use the generic handler for flashback buttons
    handleFlashbackButton(
        event,
        hasShownHumanWitnessSlideshow,
        "/fxml/humanWitnessSlideshow.fxml",
        "/fxml/humanWitnessFlashback.fxml",
        value -> hasShownHumanWitnessSlideshow = value);
  }

  /**
   * Handles the verdict button click to navigate to the verdict scene. The button is only enabled
   * when all three characters have been interacted with.
   *
   * @param event the action event triggered by clicking the verdict button
   */
  @FXML
  private void onVerdictButtonPressed(ActionEvent event) {
    System.out.println("Verdict button clicked!");

    try {
      // Load the FXML file for the verdict scene
      Parent root = FXMLLoader.load(getClass().getResource("/fxml/verdict.fxml"));

      // Get the current stage (window) from the event source
      Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

      // Create a new scene with the loaded FXML content
      Scene scene = new Scene(root);

      // Set the new scene on the stage
      stage.setScene(scene);
      stage.show();

      System.out.println("Successfully navigated to Verdict page!");

    } catch (IOException e) {
      System.err.println("Failed to load the verdict.fxml file.");
      e.printStackTrace();
    }
  }
}
