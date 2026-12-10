package proxy;

import java.util.Objects;
import model.Event;
import model.Participant;
import model.RegistrationResult;
import state.RegistrationRules;

/**
 * Protection proxy: rejects invalid requests (unknown objects, duplicates,
 * ineligible participants, closed or full-without-waiting events, cancellations
 * with no active record) BEFORE they reach the real service, so a rejected
 * request never touches the model. Valid requests are forwarded unchanged.
 *
 * It reuses the shared RegistrationRules and asks the event's policy for
 * eligibility, so no rule is duplicated here.
 */
public class RegistrationProxy implements IRegistrationService {
    private final RegistrationService realService;

    public RegistrationProxy() {
        this(new RegistrationService());
    }

    public RegistrationProxy(RegistrationService realService) {
        this.realService = Objects.requireNonNull(realService, "realService");
    }

    @Override
    public RegistrationResult register(Event e, Participant p) {
        RegistrationResult check = validateRegistration(e, p);
        return check.isSuccess() ? realService.register(e, p) : check;
    }

    @Override
    public RegistrationResult cancel(Event e, Participant p) {
        RegistrationResult check = validateCancellation(e, p);
        return check.isSuccess() ? realService.cancel(e, p) : check;
    }

    private RegistrationResult validateRegistration(Event e, Participant p) {
        RegistrationResult rejected = RegistrationRules.rejectRegistration(e, p);
        return rejected != null ? rejected : RegistrationResult.ok("Valid registration request");
    }

    private RegistrationResult validateCancellation(Event e, Participant p) {
        RegistrationResult rejected = RegistrationRules.rejectCancellation(e, p);
        return rejected != null ? rejected : RegistrationResult.ok("Valid cancellation request");
    }
}
