package strategy;

import model.ParticipantType;

public final class StaffPriorityPolicy extends PriorityRegistrationPolicy {
    public StaffPriorityPolicy() {
        super(ParticipantType.STAFF);
    }
}
