package model;

import java.time.*;
 import java.util.*;
 import observer.*;
import state.*;
 import strategy.*;
public class Event {
    private final int id;
    private final String title;
    private final LocalDateTime date;
    private int capacity, nextRegistrationId = 1;
    private boolean waitingListAllowed;
    private final List<EventChange> pending = new ArrayList<>();
    private final List<Registration> registrations = new ArrayList<>();
    private final List<EventObserver> observers = new ArrayList<>();
    private EventState state = new OpenState();
    private RegistrationPolicy policy;

    public Event(int id, String title, LocalDateTime date, int capacity,
                 boolean waitingListAllowed, RegistrationPolicy policy) {
        if (id <= 0 || capacity < 1) throw new IllegalArgumentException("ID and capacity must be positive");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title is required");
        this.id = id; this.title = title.trim(); this.date = Objects.requireNonNull(date);
        this.capacity = capacity; this.waitingListAllowed = waitingListAllowed;
        this.policy = Objects.requireNonNull(policy);
    }

    // Queries
    public int getId() { return id; }
    public String getTitle() { return title; }
    public LocalDateTime getDate() { return date; }
    public int getCapacity() { return capacity; }
    public boolean isWaitingListAllowed() { return waitingListAllowed; }
    public EventState getState() { return state; }
    public RegistrationPolicy getPolicy() { return policy; }
    public List<Registration> getRegistrations() { return Collections.unmodifiableList(registrations); }
    public List<Registration> getWaitingList() { return byStatus(RegistrationStatus.WAITLISTED); }
    public int getConfirmedCount() { return byStatus(RegistrationStatus.CONFIRMED).size(); }
    public int getAvailableSeats() { return capacity - getConfirmedCount(); }
    public boolean isRegistered(Participant p) { return has(p, RegistrationStatus.CONFIRMED); }
    public boolean isWaitlisted(Participant p) { return has(p, RegistrationStatus.WAITLISTED); }
    public boolean hasActiveRegistrations() { return registrations.stream().anyMatch(Registration::isActive); }

    private List<Registration> byStatus(RegistrationStatus s) {
        return registrations.stream().filter(r -> r.getStatus() == s).toList();
    }
    private Optional<Registration> active(Participant p) {
        return registrations.stream()
            .filter(r -> r.isActive() && r.getParticipant().getId() == p.getId()).findFirst();
    }
    private boolean has(Participant p, RegistrationStatus s) {
        return active(p).map(r -> r.getStatus() == s).orElse(false);
    }

    // Entry points used by RegistrationService
    public RegistrationResult register(Participant p) { return finish(state.register(this, p)); }
    public RegistrationResult cancel(Participant p) { return finish(state.cancel(this, p)); }

    // Helpers used by the State classes
    public void addRegistration(Participant p) {
        if (getAvailableSeats() <= 0) throw new IllegalStateException("No free seat");
        add(p, RegistrationStatus.CONFIRMED, "CONFIRMED");
    }
    public void addToWaitingList(Participant p) { add(p, RegistrationStatus.WAITLISTED, "WAITLISTED"); }

    private void add(Participant p, RegistrationStatus status, String action) {
        if (active(p).isPresent()) throw new IllegalStateException("Already has an active record");
        registrations.add(new Registration(nextRegistrationId++, p, status));
        queue(action, p);
    }
    /** Marks the active record CANCELLED; history is kept. */
    public void removeRegistration(Participant p) {
        active(p).ifPresent(r -> { r.setStatus(RegistrationStatus.CANCELLED); queue("CANCELLED", p); });
    }
    /** Promotes one waiting participant. Returns false if nobody could be promoted. */
    public boolean promoteWaitingParticipant() {
        if (state instanceof ClosedState || getAvailableSeats() <= 0) return false;
        Participant next = policy.selectNext(getWaitingList());
        if (next == null || !policy.isEligible(next) || !isWaitlisted(next)) return false;
        active(next).get().setStatus(RegistrationStatus.CONFIRMED);
        queue("PROMOTED", next);
        return true;
    }

    // Administration
    public RegistrationResult updateCapacity(int newCapacity) {
        if (newCapacity < 0 || newCapacity < getConfirmedCount())
            return RegistrationResult.fail("Capacity cannot be negative or below the confirmed count");
        capacity = newCapacity;
        queue("CAPACITY_CHANGED", null);
        fillSeats();
        return finish(RegistrationResult.ok("Capacity updated"));
    }
    public RegistrationResult close() {
        if (state instanceof ClosedState) return RegistrationResult.fail("Already closed");
        state = new ClosedState();
        queue("CLOSED", null);
        return finish(RegistrationResult.ok("Registration closed"));
    }
    public RegistrationResult reopen() {
        if (!(state instanceof ClosedState)) return RegistrationResult.fail("Event is not closed");
        state = new OpenState();
        queue("REOPENED", null);
        fillSeats();
        return finish(RegistrationResult.ok("Registration reopened"));
    }
    public void setState(EventState state) { this.state = state; }
    public void setPolicy(RegistrationPolicy policy) { this.policy = Objects.requireNonNull(policy); }
    public void setWaitingListAllowed(boolean allowed) { waitingListAllowed = allowed; }

    private void fillSeats() { while (promoteWaitingParticipant()) { } }

    // Observer subject
    public void attach(EventObserver o) { }
    public void detach(EventObserver o) { }
    public void notifyObservers(EventChange change) {
    }
    private void queue(String action, Participant p) { 
        }

    /** Recomputes the state first, then publishes, so observers see a consistent event. */
    private RegistrationResult finish(RegistrationResult result) {
        if (result.isSuccess() && !(state instanceof ClosedState))
            state = getAvailableSeats() > 0 ? new OpenState() : new FullState();
        List<EventChange> changes = new ArrayList<>(pending);
        // pending.clear();
        if (result.isSuccess()) changes.forEach(this::notifyObservers);
        return result;
    }
}
