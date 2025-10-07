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
  // Track characters that have received user-typed messages (not just interactables)
  private Map<String, Boolean> userTypedMessageSent;
  // Track characters that have sent responses back to user-typed messages
  private Map<String, Boolean> responseReceivedFromCharacter;

  // === Constructors ===
  private ChatHistoryManager() {
    conversationHistory = new HashMap<>();
    chatDisplayHistory = new HashMap<>();
    userTypedMessageSent = new HashMap<>();
    responseReceivedFromCharacter = new HashMap<>();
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
   * Records that a user has typed and sent a message to a character. This is different from
   * interactable messages and is required for verdict eligibility.
   *
   * @param characterName the name of the character that received the user-typed message
   */
  public void recordUserTypedMessage(String characterName) {
    userTypedMessageSent.put(characterName, true);
    System.out.println("Recorded user-typed message for: " + characterName);
  }

  /**
   * Records that a character has sent a response to a user-typed message. This is called when the
   * AI responds to a user's typed message.
   *
   * @param characterName the name of the character that sent the response
   */
  public void recordResponseReceived(String characterName) {
    responseReceivedFromCharacter.put(characterName, true);
    System.out.println("Recorded response received from: " + characterName);
  }

  /**
   * Checks if the user has completed a full conversation exchange with a character. This means they
   * have both sent a typed message AND received a response back. This is the method that should be
   * used for verdict button eligibility.
   *
   * @param characterName the name of the character
   * @return true if the user has sent a message and received a response from this character
   */
  public boolean hasUserTypedMessage(String characterName) {
    boolean messageSent = userTypedMessageSent.getOrDefault(characterName, false);
    boolean responseReceived = responseReceivedFromCharacter.getOrDefault(characterName, false);
    return messageSent && responseReceived;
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
    userTypedMessageSent.clear(); // Also clear user-typed message tracking
    responseReceivedFromCharacter.clear(); // Also clear response tracking

    // Clear shared knowledge as well when starting a new game
    SharedKnowledgeManager.getInstance().clearAllKnowledge();

    // Initialize permanent intro messages for all characters
    chatDisplayHistory.put("AI Defendant", getPermanentIntroMessage("AI Defendant"));
    chatDisplayHistory.put("Human Witness", getPermanentIntroMessage("Human Witness"));
    chatDisplayHistory.put("AI Witness", getPermanentIntroMessage("AI Witness"));
  }
}
