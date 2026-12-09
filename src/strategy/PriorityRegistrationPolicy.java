package strategy;

import java.util.Comparator;
import java.util.List;
import model.Participant;
import model.ParticipantType;
import model.Registration;
import model.RegistrationStatus;

abstract class PriorityRegistrationPolicy implements RegistrationPolicy {
    private final Comparator<Registration> promotionOrder;

    PriorityRegistrationPolicy(ParticipantType preferredType) {
        promotionOrder = Comparator
                .comparing((Registration registration) -> registration.getParticipant().getType() != preferredType)
                .thenComparing(Registration::getRegistrationDate)
                .thenComparingInt(Registration::getId);
    }

    @Override
    public boolean isEligible(Participant participant) {
        return participant != null && (participant.getType() == ParticipantType.STUDENT
                || participant.getType() == ParticipantType.STAFF);
    }

    @Override
    public Participant selectNext(List<Registration> waitingList) {
        return waitingList.stream()
                .filter(registration -> registration.getStatus() == RegistrationStatus.WAITLISTED)
                .filter(registration -> isEligible(registration.getParticipant()))
                .min(promotionOrder)
                .map(Registration::getParticipant)
                .orElse(null);
    }
}
