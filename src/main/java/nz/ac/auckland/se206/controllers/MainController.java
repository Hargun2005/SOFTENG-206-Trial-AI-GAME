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
  public static boolean hasShownHumanWitnessSlideshow = false;
  public static boolean hasShownAiDefendantSlideshow = false;
  public static boolean hasShownAiWitnessSlideshow = false;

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
  public void checkAndEnableVerdictButton() {
    // Check that all three characters have been interacted with
    boolean aiDefendantInteracted = ChatHistoryManager.getInstance().hasHistory("AI Defendant");
    boolean aiWitnessInteracted = ChatHistoryManager.getInstance().hasHistory("AI Witness");
    boolean humanWitnessInteracted = ChatHistoryManager.getInstance().hasHistory("Human Witness");
    // Enable the verdict button if all three have been interacted with
    if (aiDefendantInteracted && aiWitnessInteracted && humanWitnessInteracted) {
      verdictButton.setDisable(false);
      System.out.println("All characters interacted with - Verdict button enabled!");
    } else {
      // Disable the verdict button if not all have been interacted with
      verdictButton.setDisable(true);
      System.out.println("Not all characters interacted with - Verdict button disabled");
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
   * Handles the AI defendant flashback button click.
   *
   * @param event the action event triggered by clicking the AI defendant button
   */
  @FXML
  private void onAiDefendantFlashbackPressed(ActionEvent event) {
    System.out.println("AI Defendant flashback button clicked!");
    if (!hasShownAiDefendantSlideshow) {
      hasShownAiDefendantSlideshow = true;
      try {
        // Load the FXML for the slideshow
        FXMLLoader loader =
            new FXMLLoader(getClass().getResource("/fxml/aiDefendantSlideshow.fxml"));
        Parent root = loader.load();
        nz.ac.auckland.se206.controllers.AiDefendantSlideshowController slideshowController =
            loader.getController();
        slideshowController.registerWithGlobalTimer();
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
        // Start slideshow and go to chat after
        slideshowController.startSlideshow(
            () -> {
              try {
                Parent chatRoot =
                    FXMLLoader.load(getClass().getResource("/fxml/aiDefendantFlashback.fxml"));
                stage.setScene(new Scene(chatRoot));
              } catch (IOException e) {
                e.printStackTrace();
              }
            });
      } catch (IOException e) {
        System.err.println("Failed to load the aiDefendantSlideshow.fxml file.");
        e.printStackTrace();
      }
    } else {
      // Directly show chat if slideshow already shown
      try {
        Parent chatRoot =
            FXMLLoader.load(getClass().getResource("/fxml/aiDefendantFlashback.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(chatRoot));
      } catch (IOException e) {
        System.err.println("Failed to load the aiDefendantFlashback.fxml file.");
        e.printStackTrace();
      }
    }
  }

  /**
   * Handles the AI witness flashback button click.
   *
   * @param event the action event triggered by clicking the AI witness button
   */
  @FXML
  private void onAiWitnessFlashback(ActionEvent event) {
    System.out.println("AI Witness flashback button clicked!");
    if (!hasShownAiWitnessSlideshow) {
      hasShownAiWitnessSlideshow = true;
      try {
        // Load the FXML for the slideshow
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/aiWitnessSlideshow.fxml"));
        Parent root = loader.load();
        nz.ac.auckland.se206.controllers.AiWitnessSlideshowController slideshowController =
            loader.getController();
        slideshowController.registerWithGlobalTimer();
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
        // Start slideshow and go to chat after
        slideshowController.startSlideshow(
            () -> {
              try {
                Parent chatRoot =
                    FXMLLoader.load(getClass().getResource("/fxml/aiWitnessFlashback.fxml"));
                stage.setScene(new Scene(chatRoot));
              } catch (IOException e) {
                e.printStackTrace();
              }
            });
      } catch (IOException e) {
        System.err.println("Failed to load the aiWitnessSlideshow.fxml file.");
        e.printStackTrace();
      }
    } else {
      // Directly show chat if slideshow already shown
      try {
        Parent chatRoot = FXMLLoader.load(getClass().getResource("/fxml/aiWitnessFlashback.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(chatRoot));
      } catch (IOException e) {
        System.err.println("Failed to load the humanWitnessFlashback.fxml file.");
        e.printStackTrace();
      }
    }
  }

  /**
   * Handles the human witness flashback button click.
   *
   * @param event the action event triggered by clicking the human witness button
   */
  @FXML
  private void onHumanWitnessFlashback(ActionEvent event) {
    System.out.println("Human Witness flashback button clicked!");
    if (!hasShownHumanWitnessSlideshow) {
      hasShownHumanWitnessSlideshow = true;
      try {
        // Load the FXML for the slideshow
        FXMLLoader loader =
            new FXMLLoader(getClass().getResource("/fxml/humanWitnessSlideshow.fxml"));
        Parent root = loader.load();
        nz.ac.auckland.se206.controllers.HumanWitnessSlideshowController slideshowController =
            loader.getController();
        slideshowController.registerWithGlobalTimer();
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
        // Start slideshow and go to chat after
        slideshowController.startSlideshow(
            () -> {
              try {
                Parent chatRoot =
                    FXMLLoader.load(getClass().getResource("/fxml/humanWitnessFlashback.fxml"));
                stage.setScene(new Scene(chatRoot));
              } catch (IOException e) {
                e.printStackTrace();
              }
            });
      } catch (IOException e) {
        System.err.println("Failed to load the humanWitnessSlideshow.fxml file.");
        e.printStackTrace();
      }
    } else {
      // Directly show chat if slideshow already shown
      try {
        Parent chatRoot =
            FXMLLoader.load(getClass().getResource("/fxml/humanWitnessFlashback.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(chatRoot));
      } catch (IOException e) {
        System.err.println("Failed to load the humanWitnessFlashback.fxml file.");
        e.printStackTrace();
      }
    }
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
