package observer;

import java.time.LocalDateTime;
import model.Participant;

/**
 * Immutable description of one change on an event.
 * Actions used by Event: CONFIRMED, WAITLISTED, CANCELLED, PROMOTED,
 * CAPACITY_CHANGED, POLICY_CHANGED, CLOSED, REOPENED, REMOVED. The participant
 * is null for event-level changes.
 */
public class EventChange {
    private final String action;
    private final Participant participant;
    private final LocalDateTime timestamp = LocalDateTime.now();

    public EventChange(String action, Participant participant) {
        this.action = action;
        this.participant = participant;
    }

    public String getAction() {
        return action;
    }

    public Participant getParticipant() {
        return participant;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
