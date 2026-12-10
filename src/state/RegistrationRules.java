package state;

import model.Event;
import model.Participant;
import model.RegistrationResult;

/**
 * Shared registration rules used by BOTH the state classes and the proxy, so
 * every rule and every rejection message lives in exactly one place.
 *
 * Each reject... method returns a failed RegistrationResult when the request
 * must be refused, or null when the rule is satisfied.
 */
public final class RegistrationRules {
    public static final String CLOSED = "Registration is closed for this event";
    public static final String FULL_NO_WAITING = "Event is full and its waiting list is disabled";

    private RegistrationRules() {
    }

    /** Null event or participant. */
    public static RegistrationResult rejectInvalidRequest(Event e, Participant p) {
        if (e == null || p == null)
            return RegistrationResult.fail("Unknown event or participant");
        return null;
    }

    /**
     * Participant already has a confirmed or waiting record (cancelled history does
     * not count).
     */
    public static RegistrationResult rejectDuplicate(Event e, Participant p) {
        if (e.isRegistered(p))
            return RegistrationResult.fail(p.getName() + " is already registered for \"" + e.getTitle() + "\"");
        if (e.isWaitlisted(p))
            return RegistrationResult
                    .fail(p.getName() + " is already on the waiting list for \"" + e.getTitle() + "\"");
        return null;
    }

    /** Eligibility is owned by the selected Strategy (RegistrationPolicy). */
    public static RegistrationResult rejectIneligible(Event e, Participant p) {
        if (!e.getPolicy().isEligible(p))
            return RegistrationResult.fail(p.getName() + " is not eligible under "
                    + e.getPolicy().getClass().getSimpleName());
        return null;
    }

    /** Participant-level checks: valid request, not a duplicate, eligible. */
    public static RegistrationResult rejectParticipant(Event e, Participant p) {
        RegistrationResult r = rejectInvalidRequest(e, p);
        if (r == null)
            r = rejectDuplicate(e, p);
        if (r == null)
            r = rejectIneligible(e, p);
        return r;
    }

    /**
     * Everything the proxy checks before a registration is forwarded to the real
     * service.
     */
    public static RegistrationResult rejectRegistration(Event e, Participant p) {
        RegistrationResult r = rejectParticipant(e, p);
        if (r != null)
            return r;
        if (e.getState() instanceof ClosedState)
            return RegistrationResult.fail(CLOSED);
        if (e.getState() instanceof FullState && !e.isWaitingListAllowed())
            return RegistrationResult.fail(FULL_NO_WAITING);
        return null;
    }

    /** Cancellation needs an active (confirmed or waiting) record. */
    public static RegistrationResult rejectCancellation(Event e, Participant p) {
        RegistrationResult r = rejectInvalidRequest(e, p);
        if (r == null && !e.isRegistered(p) && !e.isWaitlisted(p))
            r = RegistrationResult.fail(p.getName() + " has no active registration for \"" + e.getTitle() + "\"");
        return r;
    }

    /**
     * Cancels the participant's active record. A freed confirmed seat is given to
     * the next waiting participant (chosen by the event's policy) unless
     * promotion is disabled for the calling state.
     */
    static RegistrationResult cancel(Event e, Participant p, boolean promote) {
        RegistrationResult rejected = rejectCancellation(e, p);
        if (rejected != null)
            return rejected;
        boolean hadSeat = e.isRegistered(p);
        e.removeRegistration(p);
        if (!hadSeat)
            return RegistrationResult.ok("Waiting-list entry cancelled");
        if (!promote)
            return RegistrationResult.ok("Registration cancelled (event is closed, no promotion until reopened)");
        if (e.promoteWaitingParticipant())
            return RegistrationResult.ok("Registration cancelled; next waiting participant promoted");
        return RegistrationResult.ok("Registration cancelled");
    }
}
