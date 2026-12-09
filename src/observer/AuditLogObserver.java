package observer;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import model.Event;
import model.Participant;

/**
 * Independent observer that records every committed change as a line in an
 * audit log.
 */
public class AuditLogObserver implements EventObserver {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final List<String> logs = new ArrayList<>();

    @Override
    public void update(Event e, EventChange change) {
        Participant p = change.getParticipant();
        String who = p == null ? "-" : "#" + p.getId() + " " + p.getName() + " (" + p.getType() + ")";
        logs.add(String.format("[%s] Event #%d \"%s\" | %s | %s | state=%s free=%d/%d waiting=%d",
                change.getTimestamp().format(TIME), e.getId(), e.getTitle(), change.getAction(), who,
                e.getState().getClass().getSimpleName(), e.getAvailableSeats(), e.getCapacity(),
                e.getWaitingList().size()));
    }

    public List<String> getLogs() {
        return List.copyOf(logs);
    }
}
