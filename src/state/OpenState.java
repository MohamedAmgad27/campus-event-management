package state;

import model.Event;
import model.Participant;
import model.RegistrationResult;

/** Seats are free: eligible participants are confirmed immediately. */
public class OpenState implements EventState {

    @Override
    public RegistrationResult register(Event e, Participant p) {
        RegistrationResult rejected = RegistrationRules.rejectParticipant(e, p);
        if (rejected != null)
            return rejected;
        if (e.getAvailableSeats() <= 0)
            return RegistrationResult.fail("No free seat");
        e.addRegistration(p);
        String tail = e.getAvailableSeats() == 0 ? "event is now full" : e.getAvailableSeats() + " seat(s) left";
        return RegistrationResult.ok(p.getName() + " registered for \"" + e.getTitle() + "\" (" + tail + ")");
    }

    @Override
    public RegistrationResult cancel(Event e, Participant p) {
        return RegistrationRules.cancel(e, p, true);
    }
}
