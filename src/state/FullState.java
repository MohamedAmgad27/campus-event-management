package state;

import model.Event;
import model.Participant;
import model.RegistrationResult;

/**
 * No free seats: new requests join the waiting list (if enabled), otherwise
 * they are rejected.
 */
public class FullState implements EventState {

    @Override
    public RegistrationResult register(Event e, Participant p) {
        RegistrationResult rejected = RegistrationRules.rejectParticipant(e, p);
        if (rejected != null)
            return rejected;
        if (!e.isWaitingListAllowed())
            return RegistrationResult.fail(RegistrationRules.FULL_NO_WAITING);
        e.addToWaitingList(p);
        return RegistrationResult.ok(p.getName() + " added to the waiting list for \"" + e.getTitle()
                + "\" (" + e.getWaitingList().size() + " waiting)");
    }

    @Override
    public RegistrationResult cancel(Event e, Participant p) {
        return RegistrationRules.cancel(e, p, true);
    }
}
