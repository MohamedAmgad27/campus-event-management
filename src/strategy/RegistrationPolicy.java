package strategy;

import java.util.List;
import model.Participant;
import model.Registration;

public interface RegistrationPolicy {
    boolean isEligible(Participant participant);

    /**
     * Returns the next eligible waiting participant, or null if none can be
     * promoted.
     */
    Participant selectNext(List<Registration> waitingList);
}
