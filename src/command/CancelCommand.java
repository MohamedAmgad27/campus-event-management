package command;

import java.util.Objects;
import model.Event;
import model.Participant;
import model.RegistrationResult;
import proxy.IRegistrationService;

/**
 * Concrete command: cancel a participant's confirmed or waitlisted registration
 * through the service (proxy) interface.
 */
public class CancelCommand implements Command {
    private final IRegistrationService service;
    private final Event event;
    private final Participant participant;

    public CancelCommand(IRegistrationService service, Event event, Participant participant) {
        this.service = Objects.requireNonNull(service, "service");
        this.event = Objects.requireNonNull(event, "event");
        this.participant = Objects.requireNonNull(participant, "participant");
    }

    @Override
    public RegistrationResult execute() {
        return service.cancel(event, participant);
    }
}
