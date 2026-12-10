package proxy;

import model.Event;
import model.Participant;
import model.RegistrationResult;

/** Common interface of the real service and its protection proxy. */
public interface IRegistrationService {

    RegistrationResult register(Event e, Participant p);

    RegistrationResult cancel(Event e, Participant p);
}
