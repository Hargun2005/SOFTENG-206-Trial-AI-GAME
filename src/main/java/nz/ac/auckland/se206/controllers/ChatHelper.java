package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.control.TextArea;
import nz.ac.auckland.apiproxy.chat.openai.ChatCompletionRequest;
import nz.ac.auckland.apiproxy.chat.openai.ChatCompletionRequest.Model;
import nz.ac.auckland.apiproxy.chat.openai.ChatCompletionResult;
import nz.ac.auckland.apiproxy.chat.openai.ChatMessage;
import nz.ac.auckland.apiproxy.config.ApiProxyConfig;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;

public class ChatHelper {
  private ChatCompletionRequest chatCompletionRequest;
  private String characterPrompt;
  private String characterName;
  private TextArea chatArea;
  private StringBuilder interactionNotes = new StringBuilder();
  private boolean systemPromptNeedsRefresh = false;

  public ChatHelper(String promptFile, String characterName, TextArea chatArea) {
    this.characterName = characterName;
    this.chatArea = chatArea;

    // Configure chat area for better text display
    configureChatArea();

    try {
      loadCharacterPrompt(promptFile);

      // Debug: Test that the prompt file contains the placeholder
      if (characterPrompt.contains("{SHARED_KNOWLEDGE_PLACEHOLDER}")) {
        System.out.println("✓ Placeholder found in " + characterName + " prompt file");
      } else {
        System.out.println("✗ WARNING: No placeholder found in " + characterName + " prompt file");
      }

      initializeChat();
      restoreChatHistory();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /** Configures the chat area for optimal text display with word wrapping and proper spacing. */
  private void configureChatArea() {
    // Enable text wrapping to prevent horizontal scrolling
    chatArea.setWrapText(true);

    // Configure styling for better text display (without changing background colors)
    String currentStyle = chatArea.getStyle();
    String newStyle = currentStyle + "-fx-line-spacing: 3px; " + "-fx-padding: 5px;";

    chatArea.setStyle(newStyle);

    // Make the TextArea non-editable for display purposes
    chatArea.setEditable(false);
  }

  /** Scrolls the chat area to the bottom to show the latest message. */
  private void scrollToBottom() {
    Platform.runLater(
        () -> {
          // Use a more reliable method to scroll to bottom
          chatArea.positionCaret(chatArea.getText().length());
          // Force a layout pass to ensure the text is rendered
          chatArea.requestLayout();
          // Use a slight delay to ensure the layout is complete
          Platform.runLater(
              () -> {
                chatArea.setScrollTop(0);
              });
        });
  }

  /** Public method to scroll to bottom when flashback is opened. */
  public void scrollToBottomOnOpen() {
    scrollToBottom();
  }

  private void loadCharacterPrompt(String promptFile) throws IOException {
    InputStream is = getClass().getResourceAsStream("/prompts/" + promptFile);
    characterPrompt = new String(is.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
  }

  private void initializeChat() throws ApiProxyException {
    ApiProxyConfig config = ApiProxyConfig.readConfig();

    // Build the complete system prompt with character prompt + shared knowledge
    String fullSystemPrompt = buildSystemPrompt();

    chatCompletionRequest =
        new ChatCompletionRequest(config)
            .setN(1)
            .setTemperature(0.2)
            .setTopP(0.5)
            .setModel(Model.GPT_4_1_MINI)
            .setMaxTokens(200)
            .addMessage("system", fullSystemPrompt);

    // Restore previous conversation history if it exists
    ChatHistoryManager historyManager = ChatHistoryManager.getInstance();
    List<ChatMessage> history = historyManager.getConversationHistory(characterName);
    for (ChatMessage message : history) {
      chatCompletionRequest.addMessage(message);
    }
  }

  /** Builds the complete system prompt including character prompt and shared knowledge. */
  private String buildSystemPrompt() {
    String prompt = characterPrompt;

    // Replace the shared knowledge placeholder with actual shared knowledge
    SharedKnowledgeManager sharedKnowledge = SharedKnowledgeManager.getInstance();
    String knowledgeContent;

    if (sharedKnowledge.hasSharedKnowledge(characterName)) {
      knowledgeContent = sharedKnowledge.getSharedKnowledgeContent(characterName);
      System.out.println("=== SHARED KNOWLEDGE FOUND FOR " + characterName + " ===");
      System.out.println(knowledgeContent);
      System.out.println("=== END SHARED KNOWLEDGE ===");
    } else {
      knowledgeContent = "No additional information from other conversations at this time.";
      System.out.println("=== NO SHARED KNOWLEDGE FOR " + characterName + " ===");
    }

    prompt = prompt.replace("{SHARED_KNOWLEDGE_PLACEHOLDER}", knowledgeContent);

    String notesContent = interactionNotes.length() > 0 ? interactionNotes.toString() : "";
    prompt = prompt.replace("{INTERACTION_NOTES_PLACEHOLDER}", notesContent);

    // Debug: Print the final prompt to verify replacement worked
    System.out.println("=== FINAL PROMPT FOR " + characterName + " ===");
    System.out.println(prompt);
    System.out.println("=== END FINAL PROMPT ===");

    return prompt;
  }

  /**
   * Gets the permanent introduction message for each character.
   *
   * @param characterName the name of the character
   * @return the permanent intro message for the character
   */
  private String getPermanentIntroMessage(String characterName) {
    switch (characterName) {
      // Return the specific intro message for each character
      case "AI Defendant":
        return "AI Defendant: I'm AgriPrime. I monitor and manage the AI farm.\n\n";
      case "Human Witness":
        return "Human Witness: We trusted the system-and it failed us."
            + " AgriPrime's decision wiped out years of organic farming.\n\n";
      case "AI Witness":
        return "AI Witness: Displaying the record of my interaction with the Agri-Prime AI. The"
            + " complete, time-stamped data packet is ready for access.\n\n";

      default:
        return "";
    }
  }

  /**
   * Restores the chat display text from previous session, ensuring the permanent intro message is
   * always first.
   */
  private void restoreChatHistory() {
    ChatHistoryManager historyManager = ChatHistoryManager.getInstance();
    String savedDisplay = historyManager.getChatDisplay(characterName);

    // Always start with the permanent intro message
    String introMessage = getPermanentIntroMessage(characterName);

    if (!savedDisplay.isEmpty()) {
      // Check if the saved display already contains the intro message
      if (savedDisplay.startsWith(introMessage.trim())) {
        // If it already has the intro, use the saved display as-is
        chatArea.setText(savedDisplay);
      } else {
        // If it doesn't have the intro, prepend it to the saved display
        chatArea.setText(introMessage + savedDisplay);
      }
    } else {
      // If no saved display, just show the intro message
      chatArea.setText(introMessage);
    }
  }

  /** Saves the current chat state when leaving the scene. */
  public void saveChatState() {
    ChatHistoryManager historyManager = ChatHistoryManager.getInstance();
    historyManager.saveChatDisplay(characterName, chatArea.getText());
  }

  public void sendMessage(String userMessage) {
    if (systemPromptNeedsRefresh) {
      try {
        initializeChat();
        systemPromptNeedsRefresh = false;
      } catch (Exception e) {
        e.printStackTrace();
      }
    }
    chatArea.appendText("Player: " + userMessage + "\n\n");
    scrollToBottom();

    // Record user message in shared knowledge system
    SharedKnowledgeManager.getInstance()
        .recordFlashbackExchange("You", userMessage, "User question/statement");

    // Record that the user has typed and sent a message to this character
    ChatHistoryManager.getInstance().recordUserTypedMessage(characterName);

    // Save the updated chat display immediately
    ChatHistoryManager.getInstance().saveChatDisplay(characterName, chatArea.getText());

    // Start tracking the request for global loading animation
    GlobalLoadingManager.getInstance().startRequest();

    sendMessageAsync(userMessage);
  }

  /** Appends a user note without sending it to the model. */
  public void postUserNote(String note) {
    if (interactionNotes.length() > 0) {
      interactionNotes.append("\n");
    }
    interactionNotes.append(note);
    systemPromptNeedsRefresh = true;
  }

  private void sendMessageAsync(String userMessage) {
    Task<String> task =
        new Task<String>() {
          @Override
          protected String call() throws Exception {
            ChatMessage userMsg = new ChatMessage("user", userMessage);
            chatCompletionRequest.addMessage(userMsg);

            // Save user message to history
            ChatHistoryManager.getInstance().addMessage(characterName, userMsg);

            ChatCompletionResult result = chatCompletionRequest.execute();
            ChatMessage response = result.getChoices().iterator().next().getChatMessage();
            chatCompletionRequest.addMessage(response);

            // Save AI response to history
            ChatHistoryManager.getInstance().addMessage(characterName, response);

            return response.getContent();
          }

          @Override
          protected void succeeded() {
            String response = getValue();
            chatArea.appendText(characterName + ": " + response + "\n\n");
            scrollToBottom();
            // TextToSpeech.speak(response); // Disabled for now

            // Record AI response in shared knowledge system
            SharedKnowledgeManager.getInstance()
                .recordFlashbackExchange(characterName, response, "Character response");

            // Record that the user received a response from this character
            ChatHistoryManager.getInstance().recordResponseReceived(characterName);

            // Save the updated chat display
            ChatHistoryManager.getInstance().saveChatDisplay(characterName, chatArea.getText());

            // Complete the request to hide loading animation if visible
            GlobalLoadingManager.getInstance().completeRequest();
          }

          @Override
          protected void failed() {
            chatArea.appendText("Error: Failed to get response\n\n");
            scrollToBottom();
            getException().printStackTrace();

            // Save the updated chat display even with error
            ChatHistoryManager.getInstance().saveChatDisplay(characterName, chatArea.getText());

            // Complete the request to hide loading animation if visible
            GlobalLoadingManager.getInstance().completeRequest();
          }
        };

    Thread thread = new Thread(task);
    thread.setDaemon(true);
    thread.start();
  }

  /**
   * Refreshes the system prompt with updated shared knowledge. This should be called when returning
   * to a character after other flashbacks have occurred.
   */
  public void refreshSharedKnowledge() {
    try {
      // Re-initialize the chat with updated shared knowledge
      initializeChat();
      System.out.println("Refreshed shared knowledge for " + characterName);
    } catch (Exception e) {
      System.err.println("Failed to refresh shared knowledge: " + e.getMessage());
      e.printStackTrace();
    }
  }

  /**
   * Sends a contextual message about player interactions (like solving puzzles or reading items)
   * This makes the AI aware of what the player is doing beyond just chat.
   *
   * @param interactionMessage The message describing what the player just did
   */
  public void sendInteractionMessage(String interactionMessage) {

    // Record the interaction in shared knowledge system
    SharedKnowledgeManager.getInstance()
        .recordFlashbackExchange("Player", interactionMessage, "Player interaction");

    // Add to interaction notes
    if (interactionNotes.length() > 0) {
      interactionNotes.append("\n");
    }
    interactionNotes.append(interactionMessage);
    systemPromptNeedsRefresh = true;
  }
}
