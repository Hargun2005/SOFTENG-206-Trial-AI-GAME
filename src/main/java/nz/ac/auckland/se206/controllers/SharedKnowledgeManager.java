package nz.ac.auckland.se206.controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Singleton class to manage shared knowledge between characters. Allows characters to become aware
 * of conversations happening in flashbacks and incorporate that knowledge into their responses.
 */
public class SharedKnowledgeManager {

  /** Inner class to represent a piece of shared knowledge. */
  private static class KnowledgeItem {
    private final String speaker;
    private final String message;
    private final String sourceCharacter;

    public KnowledgeItem(String speaker, String message, String sourceCharacter) {
      this.speaker = speaker;
      this.message = message;
      this.sourceCharacter = sourceCharacter;
    }

    public String getSpeaker() {
      return speaker;
    }

    public String getMessage() {
      return message;
    }

    public String getSourceCharacter() {
      return sourceCharacter;
    }
  }

  // === Static fields ===
  private static SharedKnowledgeManager instance;

  // === Static methods ===
  public static SharedKnowledgeManager getInstance() {
    if (instance == null) {
      instance = new SharedKnowledgeManager();
    }
    return instance;
  }

  // === Instance fields ===
  private Map<String, List<KnowledgeItem>> sharedKnowledge;
  private Map<String, List<String>> awarenessMap;
  private String currentFlashbackCharacter;
  private List<KnowledgeItem> pendingKnowledge;

  // === Constructors ===
  private SharedKnowledgeManager() {
    sharedKnowledge = new ConcurrentHashMap<>();
    awarenessMap = new ConcurrentHashMap<>();
    pendingKnowledge = new ArrayList<>();
    currentFlashbackCharacter = null;
  }

  // === Instance methods ===
  /** Records that a flashback conversation has started for a specific character. */
  public void startFlashback(String characterName) {
    currentFlashbackCharacter = characterName;
    System.out.println("SharedKnowledge: Started flashback for " + characterName);
  }

  /** Records that the current flashback has ended. */
  public void endFlashback() {
    if (currentFlashbackCharacter != null) {
      distributeKnowledgeToOtherCharacters();
      System.out.println("SharedKnowledge: Ended flashback for " + currentFlashbackCharacter);
      currentFlashbackCharacter = null;
    }
  }

  /** Records a significant conversation exchange during a flashback. */
  public void recordFlashbackExchange(String speaker, String message, String context) {
    // Only record if we are currently in a flashback
    if (currentFlashbackCharacter != null && !message.trim().isEmpty()) {
      // Create a new knowledge item and add to pending list
      KnowledgeItem knowledge = new KnowledgeItem(speaker, message, currentFlashbackCharacter);
      pendingKnowledge.add(knowledge);
      // Debug output
      System.out.println(
          "SharedKnowledge: Recorded exchange from "
              + speaker
              + " in "
              + currentFlashbackCharacter
              + " conversation");
      System.out.println("  Message: " + message);
      System.out.println("  Total pending knowledge items: " + pendingKnowledge.size());
    }
  }

  /** Gets the shared knowledge context for a character to include in their prompt. */
  public String getSharedKnowledgeContext(String characterName) {
    List<KnowledgeItem> knowledge = sharedKnowledge.get(characterName);
    if (knowledge == null || knowledge.isEmpty()) {
      return "";
    }

    // Format the knowledge into a readable context block
    StringBuilder context = new StringBuilder();
    context.append(
        "\n\n[BACKGROUND KNOWLEDGE - You are aware of the following from other conversations:]");

    Map<String, List<KnowledgeItem>> groupedBySource = new HashMap<>();
    for (KnowledgeItem item : knowledge) {
      groupedBySource.computeIfAbsent(item.getSourceCharacter(), k -> new ArrayList<>()).add(item);
    }

    // Add each source character's knowledge
    for (Map.Entry<String, List<KnowledgeItem>> entry : groupedBySource.entrySet()) {
      context.append(String.format("\n\nFrom %s's conversation:", entry.getKey()));
      for (KnowledgeItem item : entry.getValue()) {
        context.append(String.format("\n- %s: %s", item.getSpeaker(), item.getMessage()));
      }
    }

    // Final note to indicate how to use this knowledge
    context.append(
        "\n\n"
            + "[You can reference this information naturally in your responses, as if you overheard"
            + " or became aware of it]\n");

    return context.toString();
  }

  /** Gets the shared knowledge content formatted for prompt placeholder replacement. */
  public String getSharedKnowledgeContent(String characterName) {
    List<KnowledgeItem> knowledge = sharedKnowledge.get(characterName);
    if (knowledge == null || knowledge.isEmpty()) {
      return "No additional information from other conversations at this time.";
    }

    // Format the knowledge into a readable content block
    StringBuilder content = new StringBuilder();
    Map<String, List<KnowledgeItem>> groupedBySource = new HashMap<>();

    for (KnowledgeItem item : knowledge) {
      groupedBySource.computeIfAbsent(item.getSourceCharacter(), k -> new ArrayList<>()).add(item);
    }

    // Add each source character's knowledge
    for (Map.Entry<String, List<KnowledgeItem>> entry : groupedBySource.entrySet()) {
      if (content.length() > 0) {
        content.append("\n\n");
      }
      content.append(String.format("From %s's recent conversation:", entry.getKey()));

      for (KnowledgeItem item : entry.getValue()) {
        content.append(String.format("\n• %s: \"%s\"", item.getSpeaker(), item.getMessage()));
      }
      // Append context for use
      content.append(
          "\n\n"
              + "You can reference this information naturally in your responses, as you were able"
              + " to overhear or become aware of these exchanges.");
    }

    // Debug output
    System.out.println("=== SHARED KNOWLEDGE DEBUG ===");
    System.out.println("Character: " + characterName);
    System.out.println("Knowledge items: " + (knowledge != null ? knowledge.size() : 0));
    System.out.println(
        "Content preview: "
            + content.toString().substring(0, Math.min(200, content.length()))
            + "...");
    System.out.println("================================");

    return content.toString();
  }

  /** Checks if a character has any shared knowledge. */
  public boolean hasSharedKnowledge(String characterName) {
    List<KnowledgeItem> knowledge = sharedKnowledge.get(characterName);
    return knowledge != null && !knowledge.isEmpty();
  }

  /** Clears all shared knowledge (called when starting a new game). */
  public void clearAllKnowledge() {
    sharedKnowledge.clear();
    awarenessMap.clear();
    pendingKnowledge.clear();
    currentFlashbackCharacter = null;
    System.out.println("SharedKnowledge: Cleared all knowledge");
  }

  /** Gets a summary of what each character knows about others. */
  public Map<String, List<String>> getAwarenessMap() {
    return new HashMap<>(awarenessMap);
  }

  /** Distributes accumulated knowledge to characters who weren't part of the flashback. */
  private void distributeKnowledgeToOtherCharacters() {
    if (pendingKnowledge.isEmpty() || currentFlashbackCharacter == null) {
      System.out.println("SharedKnowledge: No pending knowledge to distribute");
      return;
    }
    // For simplicity, assume we have a fixed list of all characters in the game
    List<String> allCharacters = List.of("AI Defendant", "Human Witness", "AI Witness");

    // Distribute knowledge to all characters except the one whose flashback just ended
    System.out.println(
        "SharedKnowledge: Distributing "
            + pendingKnowledge.size()
            + " knowledge items from "
            + currentFlashbackCharacter);

    for (String characterName : allCharacters) {
      if (!characterName.equals(currentFlashbackCharacter)) {
        sharedKnowledge
            .computeIfAbsent(characterName, k -> new ArrayList<>())
            .addAll(pendingKnowledge);

        awarenessMap
            .computeIfAbsent(characterName, k -> new ArrayList<>())
            .add(currentFlashbackCharacter);
        // Debug output
        System.out.println(
            "SharedKnowledge: Distributed "
                + pendingKnowledge.size()
                + " items to "
                + characterName);
        System.out.println(
            "  "
                + characterName
                + " now has "
                + sharedKnowledge.get(characterName).size()
                + " total knowledge items");
      }
    }

    pendingKnowledge.clear();
  }
}
