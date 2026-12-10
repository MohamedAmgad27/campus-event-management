package proxy;

import model.Event;
import model.Participant;
import model.RegistrationResult;

/**
 * Real subject: performs the operation by delegating to the event, which in
 * turn delegates to its current state. It does no request validation; that is
 * the proxy's job.
 */
public class RegistrationService implements IRegistrationService {

    @Override
    public RegistrationResult register(Event e, Participant p) {
        return e.register(p);
    }

    @Override
    public RegistrationResult cancel(Event e, Participant p) {
        return e.cancel(p);
    }
}
