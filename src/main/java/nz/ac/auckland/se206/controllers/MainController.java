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
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import nz.ac.auckland.se206.participants.Participant;
import nz.ac.auckland.se206.participants.ParticipantRegistry;
import nz.ac.auckland.se206.participants.ParticipantType;
import nz.ac.auckland.se206.ui.ButtonUtils;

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
  private static boolean soundButtonDisabled = false;
  private static javafx.scene.media.MediaPlayer globalMediaPlayer;
  private javafx.scene.media.MediaPlayer mediaPlayer;

  @FXML private Button aiDefendantFlashback;
  @FXML private Button aiWitnessFlashback;
  @FXML private Button humanWitnessFlashback;
  @FXML private Label timer;

  @FXML private ImageView aiWitGlow;
  @FXML private ImageView aiDefGlow;
  @FXML private ImageView humWitGlow;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    GlobalTimerManager.getInstance().registerTimerLabel(timer);

    if (!GlobalTimerManager.getInstance().isRunning()) {
      GlobalTimerManager.getInstance().startTimer();
      soundOn.setVisible(true);
      soundOff.setVisible(false);
      playIntroductionAudio();
    } else {
      // If returning from flashback, check if sound button should be disabled
      if (soundButtonDisabled) {
        disableSoundButton();
      } else {
        // Check if audio has finished playing while away
        checkAudioStatusAndDisableIfNeeded();
      }
    }

    verdictButton.setDisable(true);

    checkAndEnableVerdictButton();

    javafx.application.Platform.runLater(
        () -> {
          if (verdictButton != null) {
            ButtonUtils.applyHoverGlow(verdictButton);
          }
          if (soundButton != null) {
            ButtonUtils.applyHoverGlow(soundButton);
            // Apply hover glow to sound icons when hovering over sound button
            applyHoverGlowToSoundIcons();
          }
          applyHoverGlowToImageView(aiWitnessFlashback, aiWitGlow);
          applyHoverGlowToImageView(aiDefendantFlashback, aiDefGlow);
          applyHoverGlowToImageView(humanWitnessFlashback, humWitGlow);

          // Force hover check for character buttons to handle cursor already being on them
          checkAndApplyHoverEffects();
        });
  }

  /** Applies a glowing effect to an ImageView when hovering over its associated Button. */
  private void applyHoverGlowToImageView(Button button, ImageView imageView) {
    // Return early if either component is null
    if (button == null || imageView == null) {
      return;
    }

    // Create and configure the glow effect with a warm yellow color
    javafx.scene.effect.DropShadow glow = new javafx.scene.effect.DropShadow();
    glow.setHeight(50.0);
    glow.setWidth(50.0);
    glow.setRadius(24.5);
    glow.setSpread(0.5);
    glow.setColor(javafx.scene.paint.Color.rgb(255, 212, 94));

    // Add hover listeners to apply/remove the glow effect
    button.setOnMouseEntered(e -> imageView.setEffect(glow));
    button.setOnMouseExited(e -> imageView.setEffect(null));
  }

  private void applyHoverGlowToSoundIcons() {
    if (soundButton == null) {
      return;
    }

    javafx.scene.effect.DropShadow glow = new javafx.scene.effect.DropShadow();
    glow.setHeight(50.0);
    glow.setWidth(50.0);
    glow.setRadius(24.5);
    glow.setSpread(0.5);
    glow.setColor(javafx.scene.paint.Color.rgb(255, 212, 94));

    // Unified hover detection with proper bounds checking
    soundButton.setOnMouseMoved(
        e -> {
          if (!soundButton.isDisabled()) {
            // Check if mouse is within the button's bounds
            javafx.geometry.Bounds buttonBounds = soundButton.getBoundsInLocal();
            double mouseX = e.getX();
            double mouseY = e.getY();

            if (mouseX >= 0
                && mouseX <= buttonBounds.getWidth()
                && mouseY >= 0
                && mouseY <= buttonBounds.getHeight()) {
              soundButton.setEffect(glow);
            } else {
              soundButton.setEffect(null);
            }
          } else {
            soundButton.setEffect(null);
          }
        });

    // Clear glow when mouse exits the button area
    soundButton.setOnMouseExited(e -> soundButton.setEffect(null));

    // Disable mouse events on the sound icons to prevent interference
    if (soundOn != null) {
      soundOn.setMouseTransparent(true);
    }

    if (soundOff != null) {
      soundOff.setMouseTransparent(true);
    }
  }

  private void checkAndApplyHoverEffects() {
    // Force a small delay then re-trigger hover effects to handle cursor already being on buttons
    javafx.animation.PauseTransition pause =
        new javafx.animation.PauseTransition(javafx.util.Duration.millis(100));
    pause.setOnFinished(
        e -> {
          // Re-apply hover effects to ensure they work if cursor is already over buttons
          applyHoverGlowToImageView(aiWitnessFlashback, aiWitGlow);
          applyHoverGlowToImageView(aiDefendantFlashback, aiDefGlow);
          applyHoverGlowToImageView(humanWitnessFlashback, humWitGlow);
        });
    pause.play();
  }

  /** Plays the introduction audio if sound is enabled. */
  private void playIntroductionAudio() {
    if (isSoundOn) {
      String audioPath = getClass().getResource("/sounds/newAudio.mp3").toExternalForm();
      javafx.scene.media.Media media = new javafx.scene.media.Media(audioPath);
      mediaPlayer = new javafx.scene.media.MediaPlayer(media);
      globalMediaPlayer = mediaPlayer; // Store reference globally

      // Disable sound button when audio finishes
      mediaPlayer.setOnEndOfMedia(
          () -> {
            System.out.println("Audio finished - disabling sound button");
            disableSoundButton();
          });

      // Add error handling
      mediaPlayer.setOnError(
          () -> {
            System.out.println("Audio error: " + mediaPlayer.getError());
            // Disable button even if audio fails
            disableSoundButton();
          });

      // Fallback: disable button after 30 seconds regardless
      javafx.animation.PauseTransition fallbackTimer =
          new javafx.animation.PauseTransition(javafx.util.Duration.seconds(30));
      fallbackTimer.setOnFinished(
          e -> {
            if (soundButton != null && !soundButton.isDisabled()) {
              System.out.println("Fallback timer triggered - disabling sound button");
              disableSoundButton();
            }
          });
      fallbackTimer.play();

      mediaPlayer.play();
      System.out.println("Audio started playing");
    }
  }

  private void disableSoundButton() {
    if (soundButton != null) {
      soundButton.setDisable(true);
      MainController.soundButtonDisabled = true; // Mark as permanently disabled
      // Make sound icons semi-transparent when button is disabled
      if (soundOn != null) {
        soundOn.setOpacity(0.5);
      }
      if (soundOff != null) {
        soundOff.setOpacity(0.5);
      }
      System.out.println("Sound button disabled and icons made semi-transparent");
    }
  }

  private void checkAudioStatusAndDisableIfNeeded() {
    // Check if there's a global media player that has finished playing
    if (globalMediaPlayer != null) {
      javafx.scene.media.MediaPlayer.Status status = globalMediaPlayer.getStatus();
      if (status == javafx.scene.media.MediaPlayer.Status.STOPPED) {
        System.out.println("Audio finished while away - disabling sound button");
        disableSoundButton();
      }
    }
  }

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
   * @param participant the participant whose flashback is being accessed
   * @param hasShownSlideshow boolean flag indicating if the slideshow has been shown before
   * @param setHasShownSlideshow Consumer function to update the slideshow shown flag
   */
  private void handleFlashbackButton(
      ActionEvent event,
      Participant participant,
      boolean hasShownSlideshow,
      java.util.function.Consumer<Boolean> setHasShownSlideshow) {
    // Debug message to indicate which button was clicked
    System.out.println(participant.getDisplayName() + " flashback button clicked!");
    // Get the current stage from the event source
    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    // If slideshow hasn't been shown yet, load and show it
    if (!hasShownSlideshow) {
      setHasShownSlideshow.accept(true);
      try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/slideshow.fxml"));
        Parent root = loader.load();

        BaseSlideshowController controller = loader.getController();
        controller.setParticipant(participant);
        controller.registerWithGlobalTimer();
        // Start the correct slideshow and navigate to memory chat scene on completion
        controller.startSlideshow(() -> showChatScene(stage, participant.getPuzzleFxmlPath()));
        // Set the slideshow scene on the stage
        stage.setScene(new Scene(root));
        stage.show();
      } catch (IOException e) {
        System.err.println("Failed to load the slideshow FXML file");
        e.printStackTrace();
      }
      // If slideshow has already been shown, directly navigate to chat interface
    } else {
      showChatScene(stage, participant.getPuzzleFxmlPath());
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
    Participant participant =
        ParticipantRegistry.getInstance().getParticipant(ParticipantType.AI_DEFENDANT);
    // Use the generic handler for flashback buttons
    handleFlashbackButton(
        event,
        participant,
        hasShownAiDefendantSlideshow,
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
    Participant participant =
        ParticipantRegistry.getInstance().getParticipant(ParticipantType.AI_WITNESS);
    // Use the generic handler for flashback buttons
    handleFlashbackButton(
        event,
        participant,
        hasShownAiWitnessSlideshow,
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
    Participant participant =
        ParticipantRegistry.getInstance().getParticipant(ParticipantType.HUMAN_WITNESS);
    // Use the generic handler for flashback buttons
    handleFlashbackButton(
        event,
        participant,
        hasShownHumanWitnessSlideshow,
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
