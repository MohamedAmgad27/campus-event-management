package model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EventManager {
    private final Map<Integer, Event> events = new LinkedHashMap<>();
    private final Map<Integer, Participant> participants = new LinkedHashMap<>();

    public void addEvent(Event e) {
        if (events.putIfAbsent(e.getId(), e) != null)
            throw new IllegalArgumentException("Duplicate event ID");
    }

    public void removeEvent(int id) {
        Event e = events.get(id);
        if (e == null)
            throw new IllegalArgumentException("Unknown event");
        if (e.hasActiveRegistrations())
            throw new IllegalArgumentException("Event has active registrations");
        e.recordEventChange("REMOVED");
        events.remove(id);
    }

    public Event getEvent(int id) {
        return events.get(id);
    }

    public List<Event> getEvents() {
        return List.copyOf(events.values());
    }

    public void addParticipant(Participant p) {
        if (participants.putIfAbsent(p.getId(), p) != null)
            throw new IllegalArgumentException("Duplicate participant ID");
    }

    public Participant getParticipant(int id) {
        return participants.get(id);
    }
}
