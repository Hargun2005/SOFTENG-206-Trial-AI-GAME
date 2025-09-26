package nz.ac.auckland.se206.speech;

import java.io.BufferedInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javafx.concurrent.Task;
import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.Player;
import nz.ac.auckland.apiproxy.config.ApiProxyConfig;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
import nz.ac.auckland.apiproxy.tts.TextToSpeechRequest;
import nz.ac.auckland.apiproxy.tts.TextToSpeechRequest.Provider;
import nz.ac.auckland.apiproxy.tts.TextToSpeechRequest.Voice;
import nz.ac.auckland.apiproxy.tts.TextToSpeechResult;

/** A utility class for converting text to speech using the specified API proxy. */
public class TextToSpeech {

  /**
   * Converts the given text to speech and plays the audio.
   *
   * @param text the text to be converted to speech
   * @throws IllegalArgumentException if the text is null or empty
   */
  public static void speak(String text) {
    if (text == null || text.isEmpty()) {
      throw new IllegalArgumentException("Text should not be null or empty");
    }

    Task<Void> backgroundTask =
        new Task<>() {
          @Override
          protected Void call() {
            try {
              ApiProxyConfig config = ApiProxyConfig.readConfig();
              Provider provider = Provider.GOOGLE;
              Voice voice = Voice.GOOGLE_EN_US_STANDARD_H;

              TextToSpeechRequest ttsRequest = new TextToSpeechRequest(config);
              ttsRequest.setText(text).setProvider(provider).setVoice(voice);

              TextToSpeechResult ttsResult = ttsRequest.execute();
              String audioUrl = ttsResult.getAudioUrl();

              try (InputStream inputStream =
                  new BufferedInputStream(URI.create(audioUrl).toURL().openStream())) {
                Player player = new Player(inputStream);
                player.play();
              } catch (JavaLayerException | IOException e) {
                e.printStackTrace();
              }

            } catch (ApiProxyException e) {
              e.printStackTrace();
            }
            return null;
          }
        };

    Thread backgroundThread = new Thread(backgroundTask);
    backgroundThread.setDaemon(true); // Ensure the thread does not prevent JVM shutdown
    backgroundThread.start();
  }

  /**
   * Converts the given text to speech and downloads the audio file to the sounds folder.
   *
   * @param text the text to be converted to speech
   * @throws IllegalArgumentException if the text is null or empty
   */
  public static void downloadAudio(String text) {
    // Validate input
    if (text == null || text.isEmpty()) {
      throw new IllegalArgumentException("Text should not be null or empty");
    }
    // Run the TTS and download in a background task
    Task<Void> backgroundTask =
        new Task<>() {
          @Override
          protected Void call() {
            try {
              ApiProxyConfig config = ApiProxyConfig.readConfig();
              Provider provider = Provider.GOOGLE;
              Voice voice = Voice.GOOGLE_EN_US_STANDARD_H;
              // Create and execute the TTS request
              TextToSpeechRequest ttsRequest = new TextToSpeechRequest(config);
              ttsRequest.setText(text).setProvider(provider).setVoice(voice);
              // Get the result
              TextToSpeechResult ttsResult = ttsRequest.execute();
              String audioUrl = ttsResult.getAudioUrl();
              // Generate a unique filename and prepare the path
              String filename = generateUniqueFilename();
              Path soundsDir = Paths.get("src/main/resources/sounds");
              Path filePath = soundsDir.resolve(filename);
              // Download and save the audio file
              try (InputStream inputStream =
                      new BufferedInputStream(URI.create(audioUrl).toURL().openStream());
                  FileOutputStream outputStream = new FileOutputStream(filePath.toFile())) {

                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                  outputStream.write(buffer, 0, bytesRead);
                }
              }
              // debug message
              System.out.println("Audio saved as: " + filename);

            } catch (ApiProxyException | IOException e) {
              e.printStackTrace();
            }
            return null;
          }
        };

    Thread backgroundThread = new Thread(backgroundTask);
    backgroundThread.setDaemon(true); // Ensure the thread does not prevent JVM shutdown
    backgroundThread.start();
  }

  /**
   * Generates a unique filename for the audio file by incrementing the number.
   *
   * @return a unique filename in the format "newAudioN.mp3"
   */
  private static String generateUniqueFilename() {
    // set the directory to save the audio files
    Path soundsDir = Paths.get("src/main/resources/sounds");
    int counter = 1;
    String filename;
    // Increment the counter until a unique filename is found
    do {
      StringBuilder sb = new StringBuilder();
      sb.append("newAudio").append(counter).append(".mp3");
      filename = sb.toString();
      counter++;
    } while (Files.exists(soundsDir.resolve(filename)));

    return filename;
  }
}
