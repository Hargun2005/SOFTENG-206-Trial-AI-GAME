package nz.ac.auckland.se206.controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import nz.ac.auckland.apiproxy.chat.openai.ChatMessage;

/**
 * Singleton class to manage chat history across different character scenes. Preserves conversation
 * history when navigating between characters during the same game session.
 */
public class ChatHistoryManager {

  // === Static fields ===
  private static ChatHistoryManager instance;

  // === Static methods ===
  public static ChatHistoryManager getInstance() {
    if (instance == null) {
      instance = new ChatHistoryManager();
    }
    return instance;
  }

  // === Instance fields ===
  private Map<String, List<ChatMessage>> conversationHistory;
  private Map<String, String> chatDisplayHistory;

  // === Constructors ===
  private ChatHistoryManager() {
    conversationHistory = new HashMap<>();
    chatDisplayHistory = new HashMap<>();
  }

  // === Instance methods ===

  /**
   * Saves a message to the conversation history for a specific character.
   *
   * @param characterName the name of the character
   * @param message the chat message to save
   */
  public void addMessage(String characterName, ChatMessage message) {
    conversationHistory.computeIfAbsent(characterName, k -> new ArrayList<>()).add(message);
  }

  /**
   * Gets the conversation history for a specific character.
   *
   * @param characterName the name of the character
   * @return list of chat messages for the character
   */
  public List<ChatMessage> getConversationHistory(String characterName) {
    return conversationHistory.getOrDefault(characterName, new ArrayList<>());
  }

  /**
   * Saves the display text for a character's chat area.
   *
   * @param characterName the name of the character
   * @param displayText the text currently shown in the chat area
   */
  public void saveChatDisplay(String characterName, String displayText) {
    chatDisplayHistory.put(characterName, displayText);
  }

  /**
   * Gets the saved display text for a character's chat area.
   *
   * @param characterName the name of the character
   * @return the saved chat display text, or empty string if none exists
   */
  public String getChatDisplay(String characterName) {
    return chatDisplayHistory.getOrDefault(characterName, "");
  }

  /**
   * Checks if a character has existing conversation history.
   *
   * @param characterName the name of the character
   * @return true if the character has conversation history, false otherwise
   */
  public boolean hasHistory(String characterName) {
    return conversationHistory.containsKey(characterName)
        && !conversationHistory.get(characterName).isEmpty();
  }

  /**
   * Checks if a character has at least one hand-typed user message (excludes automated interaction
   * messages which are prefixed with "[INTERACTION]").
   *
   * @param characterName the name of the character
   * @return true if there is at least one user-authored message not starting with "[INTERACTION]"
   */
  public boolean hasUserTypedMessage(String characterName) {
    List<ChatMessage> messages = conversationHistory.get(characterName);
    if (messages == null || messages.isEmpty()) {
      return false;
    }
    for (ChatMessage msg : messages) {
      if (msg != null
          && "user".equalsIgnoreCase(msg.getRole())
          && msg.getContent() != null
          && !msg.getContent().startsWith("[INTERACTION]")) {
        return true;
      }
    }
    return false;
  }

  /**
   * Gets the permanent introduction message for each character.
   *
   * @param characterName the name of the character
   * @return the permanent intro message for the character
   */
  private String getPermanentIntroMessage(String characterName) {
    // Define permanent intro messages for each character
    switch (characterName) {
      case "AI Defendant":
        return "AI Defendant: The core of the incident is displayed. A critical threat required a"
            + " decisive, immediate response. My full logic and risk assessment are"
            + " available for review.\n\n";
      case "Human Witness":
        return "Human Witness: This is not a log of data. It is a memory of what they took from us."
            + " Witness the balance, and then the moment it was broken.\n\n";
      case "AI Witness":
        return "AI Witness: Displaying the record of my interaction with the Agri-Prime AI. The"
            + " complete, time-stamped data packet is ready for access, and can be decoded"
            + " with the passcode #A26GB7.\n\n";
      default:
        return "";
    }
  }

  /**
   * Clears all conversation history and initializes permanent intro messages (called when starting
   * a new game).
   */
  public void clearAllHistory() {
    conversationHistory.clear();
    chatDisplayHistory.clear();

    // Clear shared knowledge as well when starting a new game
    SharedKnowledgeManager.getInstance().clearAllKnowledge();

    // Initialize permanent intro messages for all characters
    chatDisplayHistory.put("AI Defendant", getPermanentIntroMessage("AI Defendant"));
    chatDisplayHistory.put("Human Witness", getPermanentIntroMessage("Human Witness"));
    chatDisplayHistory.put("AI Witness", getPermanentIntroMessage("AI Witness"));
  }
}
