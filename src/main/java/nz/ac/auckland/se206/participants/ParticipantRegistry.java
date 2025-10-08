package nz.ac.auckland.se206.participants;

import java.util.HashMap;
import java.util.Map;

/**
 * Registry for managing participant instances.
 * Provides singleton access to all participant types.
 */
public class ParticipantRegistry {
  private static ParticipantRegistry instance;
  private final Map<ParticipantType, Participant> participants;

  private ParticipantRegistry() {
    participants = new HashMap<>();
    initializeParticipants();
  }

  public static ParticipantRegistry getInstance() {
    if (instance == null) {
      instance = new ParticipantRegistry();
    }
    return instance;
  }

  private void initializeParticipants() {
    participants.put(ParticipantType.AI_DEFENDANT, new AiDefendantParticipant());
    participants.put(ParticipantType.AI_WITNESS, new AiWitnessParticipant());
    participants.put(ParticipantType.HUMAN_WITNESS, new HumanWitnessParticipant());
  }

  public Participant getParticipant(ParticipantType type) {
    return participants.get(type);
  }

  public Map<ParticipantType, Participant> getAllParticipants() {
    return new HashMap<>(participants);
  }
}
