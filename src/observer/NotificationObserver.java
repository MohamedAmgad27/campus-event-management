package observer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Event;
import model.Participant;
import model.Registration;

public class NotificationObserver implements EventObserver {
    private final Map<Integer, List<String>> inbox = new HashMap<>();

    @Override
    public void update(Event e, EventChange change) {
        Participant p = change.getParticipant();
        if (p != null) {
            String message = participantMessage(e, change.getAction());
            if (message != null)
                sendNotification(p.getId(), message);
            return;
        }
        String message = eventMessage(e, change.getAction());
        if (message == null)
            return;
        for (Registration r : e.getRegistrations())
            if (r.isActive())
                sendNotification(r.getParticipant().getId(), message);
    }

    public List<String> getNotifications(int participantId) {
        return List.copyOf(inbox.getOrDefault(participantId, List.of()));
    }

    private void sendNotification(int participantId, String message) {
        inbox.computeIfAbsent(participantId, id -> new ArrayList<>()).add(message);
    }

    private String participantMessage(Event e, String action) {
        String title = "\"" + e.getTitle() + "\"";
        return switch (action) {
            case "CONFIRMED" -> "Your registration for " + title + " is confirmed.";
            case "WAITLISTED" -> "You were added to the waiting list for " + title + ".";
            case "PROMOTED" -> "A seat opened up: you moved from the waiting list to confirmed for " + title + ".";
            case "CANCELLED" -> "Your registration for " + title + " was cancelled.";
            default -> null;
        };
    }

    private String eventMessage(Event e, String action) {
        String title = "\"" + e.getTitle() + "\"";
        return switch (action) {
            case "CAPACITY_CHANGED" -> "Capacity of " + title + " changed to " + e.getCapacity()
                    + " (" + e.getAvailableSeats() + " seats free).";
            case "POLICY_CHANGED" -> "Registration priority policy for " + title + " changed.";
            case "CLOSED" -> "Registration for " + title + " has been closed.";
            case "REOPENED" -> "Registration for " + title + " has been reopened.";
            default -> null;
        };
    }
}
