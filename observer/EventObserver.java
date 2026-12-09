package observer;

import model.Event;

public interface EventObserver {
    void update(Event e, EventChange change);
}
