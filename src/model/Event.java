package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import observer.EventChange;
import observer.EventObserver;
import state.ClosedState;
import state.EventState;
import state.FullState;
import state.OpenState;
import strategy.RegistrationPolicy;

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
        if (id <= 0 || capacity < 1)
            throw new IllegalArgumentException("ID and capacity must be positive");
        if (title == null || title.isBlank())
            throw new IllegalArgumentException("Title is required");
        this.id = id;
        this.title = title.trim();
        this.date = Objects.requireNonNull(date);
        this.capacity = capacity;
        this.waitingListAllowed = waitingListAllowed;
        this.policy = Objects.requireNonNull(policy);
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean isWaitingListAllowed() {
        return waitingListAllowed;
    }

    public EventState getState() {
        return state;
    }

    public RegistrationPolicy getPolicy() {
        return policy;
    }

    public List<Registration> getRegistrations() {
        return Collections.unmodifiableList(registrations);
    }

    public List<Registration> getWaitingList() {
        return byStatus(RegistrationStatus.WAITLISTED);
    }

    public int getConfirmedCount() {
        return byStatus(RegistrationStatus.CONFIRMED).size();
    }

    public int getAvailableSeats() {
        return capacity - getConfirmedCount();
    }

    public boolean isRegistered(Participant p) {
        return has(p, RegistrationStatus.CONFIRMED);
    }

    public boolean isWaitlisted(Participant p) {
        return has(p, RegistrationStatus.WAITLISTED);
    }

    public boolean hasActiveRegistrations() {
        return registrations.stream().anyMatch(Registration::isActive);
    }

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

    public RegistrationResult register(Participant p) {
        return finish(state.register(this, p));
    }

    public RegistrationResult cancel(Participant p) {
        return finish(state.cancel(this, p));
    }

    public void addRegistration(Participant p) {
        if (getAvailableSeats() <= 0)
            throw new IllegalStateException("No free seat");
        add(p, RegistrationStatus.CONFIRMED, "CONFIRMED");
    }

    public void addToWaitingList(Participant p) {
        add(p, RegistrationStatus.WAITLISTED, "WAITLISTED");
    }

    private void add(Participant p, RegistrationStatus status, String action) {
        if (active(p).isPresent())
            throw new IllegalStateException("Already has an active record");
        registrations.add(new Registration(nextRegistrationId++, p, status));
        queue(action, p);
    }

    public void removeRegistration(Participant p) {
        active(p).ifPresent(r -> {
            r.setStatus(RegistrationStatus.CANCELLED);
            queue("CANCELLED", p);
        });
    }

    public boolean promoteWaitingParticipant() {
        if (state instanceof ClosedState || getAvailableSeats() <= 0)
            return false;
        Participant next = policy.selectNext(getWaitingList());
        if (next == null || !policy.isEligible(next) || !isWaitlisted(next))
            return false;
        active(next).get().setStatus(RegistrationStatus.CONFIRMED);
        queue("PROMOTED", next);
        return true;
    }

    public RegistrationResult updateCapacity(int newCapacity) {
        if (newCapacity < 0 || newCapacity < getConfirmedCount())
            return RegistrationResult.fail("Capacity cannot be negative or below the confirmed count");
        capacity = newCapacity;
        queue("CAPACITY_CHANGED", null);
        fillSeats();
        return finish(RegistrationResult.ok("Capacity updated"));
    }

    public RegistrationResult close() {
        if (state instanceof ClosedState)
            return RegistrationResult.fail("Already closed");
        state = new ClosedState();
        queue("CLOSED", null);
        return finish(RegistrationResult.ok("Registration closed"));
    }

    public RegistrationResult reopen() {
        if (!(state instanceof ClosedState))
            return RegistrationResult.fail("Event is not closed");
        state = new OpenState();
        queue("REOPENED", null);
        fillSeats();
        return finish(RegistrationResult.ok("Registration reopened"));
    }

    public void setState(EventState state) {
        this.state = state;
    }

    public void setPolicy(RegistrationPolicy policy) {
        RegistrationPolicy nextPolicy = Objects.requireNonNull(policy);
        if (this.policy.getClass() != nextPolicy.getClass()) {
            this.policy = nextPolicy;
            recordEventChange("POLICY_CHANGED");
        }
    }

    public void recordEventChange(String action) {
        queue(action, null);
        List<EventChange> changes = new ArrayList<>(pending);
        pending.clear();
        changes.forEach(this::notifyObservers);
    }

    public void setWaitingListAllowed(boolean allowed) {
        waitingListAllowed = allowed;
    }

    private void fillSeats() {
        while (promoteWaitingParticipant()) {
        }
    }

    public void attach(EventObserver o) {
        if (o != null && !observers.contains(o))
            observers.add(o);
    }

    public void detach(EventObserver o) {
        observers.remove(o);
    }

    public void notifyObservers(EventChange change) {
        for (EventObserver o : List.copyOf(observers))
            o.update(this, change);
    }

    private void queue(String action, Participant p) {
        pending.add(new EventChange(action, p));
    }

    private RegistrationResult finish(RegistrationResult result) {
        if (result.isSuccess() && !(state instanceof ClosedState))
            state = getAvailableSeats() > 0 ? new OpenState() : new FullState();
        List<EventChange> changes = new ArrayList<>(pending);
        pending.clear();
        if (result.isSuccess())
            changes.forEach(this::notifyObservers);
        return result;
    }
}
