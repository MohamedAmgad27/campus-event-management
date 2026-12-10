package state;

import model.Event;
import model.Participant;
import model.RegistrationResult;

/**
 * Administrator closed registration: no new requests are accepted. Existing
 * records may still be cancelled, but nobody is promoted until the event is
 * reopened.
 */
public class ClosedState implements EventState {

    @Override
    public RegistrationResult register(Event e, Participant p) {
        RegistrationResult rejected = RegistrationRules.rejectParticipant(e, p);
        if (rejected != null)
            return rejected;
        return RegistrationResult.fail(RegistrationRules.CLOSED);
    }

    @Override
    public RegistrationResult cancel(Event e, Participant p) {
        return RegistrationRules.cancel(e, p, false);
    }
}
