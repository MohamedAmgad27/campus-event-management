package state;

import model.Event;
import model.Participant;
import model.RegistrationResult;

/**
 * State pattern: the event delegates register/cancel to its current state, so
 * the same request behaves differently when the event is Open, Full or Closed.
 */
public interface EventState {

    RegistrationResult register(Event e, Participant p);

    RegistrationResult cancel(Event e, Participant p);
}
