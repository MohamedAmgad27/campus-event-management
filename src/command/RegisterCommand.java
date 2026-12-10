package command;

import java.util.Objects;
import model.Event;
import model.Participant;
import model.RegistrationResult;
import proxy.IRegistrationService;

/**
 * Concrete command: register a participant for an event through the service
 * (proxy) interface.
 */
public class RegisterCommand implements Command {
    private final IRegistrationService service;
    private final Event event;
    private final Participant participant;

    public RegisterCommand(IRegistrationService service, Event event, Participant participant) {
        this.service = Objects.requireNonNull(service, "service");
        this.event = Objects.requireNonNull(event, "event");
        this.participant = Objects.requireNonNull(participant, "participant");
    }

    @Override
    public RegistrationResult execute() {
        return service.register(event, participant);
    }
}
