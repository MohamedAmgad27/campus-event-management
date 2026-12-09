package strategy;

import model.ParticipantType;

public final class StudentPriorityPolicy extends PriorityRegistrationPolicy {
    public StudentPriorityPolicy() {
        super(ParticipantType.STUDENT);
    }
}
