package controller;

import java.time.LocalDateTime;
import java.util.List;
import command.CancelCommand;
import command.Command;
import command.RegisterCommand;
import model.Event;
import model.EventManager;
import model.Participant;
import model.ParticipantType;
import model.RegistrationResult;
import observer.AuditLogObserver;
import observer.NotificationObserver;
import proxy.IRegistrationService;
import strategy.RegistrationPolicy;
import strategy.StaffPriorityPolicy;
import strategy.StudentPriorityPolicy;

public class EventController {
    private final IRegistrationService service;
    private final EventManager manager;
    private final NotificationObserver notifications = new NotificationObserver();
    private final AuditLogObserver audit = new AuditLogObserver();

    public EventController(IRegistrationService service, EventManager manager) {
        this.service = service;
        this.manager = manager;
    }

    public RegistrationResult register(int eventId, int participantId) {
        Event e = manager.getEvent(eventId);
        Participant p = manager.getParticipant(participantId);
        if (e == null || p == null)
            return RegistrationResult.fail("Unknown event or participant");
        return executeCommand(new RegisterCommand(service, e, p));
    }

    public RegistrationResult cancel(int eventId, int participantId) {
        Event e = manager.getEvent(eventId);
        Participant p = manager.getParticipant(participantId);
        if (e == null || p == null)
            return RegistrationResult.fail("Unknown event or participant");
        return executeCommand(new CancelCommand(service, e, p));
    }

    public RegistrationResult executeCommand(Command command) {
        return command.execute();
    }

    public RegistrationResult createParticipant(int id, String name, String email, ParticipantType type) {
        return attempt("Participant created",
                () -> manager.addParticipant(new Participant(id, name, email, type)));
    }

    public RegistrationResult createEvent(int id, String title, LocalDateTime date, int capacity,
            boolean waiting, boolean studentFirst) {
        return attempt("Event created", () -> {
            Event e = new Event(id, title, date, capacity, waiting, policy(studentFirst));
            manager.addEvent(e);
            e.attach(notifications);
            e.attach(audit);
        });
    }

    public RegistrationResult removeEvent(int id) {
        return attempt("Event removed", () -> manager.removeEvent(id));
    }

    public RegistrationResult updateCapacity(int id, int capacity) {
        Event e = manager.getEvent(id);
        return e == null ? unknown() : e.updateCapacity(capacity);
    }

    public RegistrationResult changePolicy(int id, boolean studentFirst) {
        Event e = manager.getEvent(id);
        if (e == null)
            return unknown();
        e.setPolicy(policy(studentFirst));
        return RegistrationResult.ok("Policy changed");
    }

    public RegistrationResult closeRegistration(int id) {
        Event e = manager.getEvent(id);
        return e == null ? unknown() : e.close();
    }

    public RegistrationResult reopenRegistration(int id) {
        Event e = manager.getEvent(id);
        return e == null ? unknown() : e.reopen();
    }

    public RegistrationResult setWaitingListAllowed(int id, boolean allowed) {
        Event e = manager.getEvent(id);
        if (e == null)
            return unknown();
        e.setWaitingListAllowed(allowed);
        return RegistrationResult.ok("Waiting list setting updated");
    }

    public List<Event> getEvents() {
        return manager.getEvents();
    }

    public Participant getParticipant(int id) {
        return manager.getParticipant(id);
    }

    public List<String> getNotifications(int participantId) {
        return notifications.getNotifications(participantId);
    }

    public List<String> getLogs() {
        return audit.getLogs();
    }

    private RegistrationPolicy policy(boolean studentFirst) {
        return studentFirst ? new StudentPriorityPolicy() : new StaffPriorityPolicy();
    }

    private RegistrationResult unknown() {
        return RegistrationResult.fail("Unknown event");
    }

    private RegistrationResult attempt(String success, Runnable action) {
        try {
            action.run();
            return RegistrationResult.ok(success);
        } catch (IllegalArgumentException ex) {
            return RegistrationResult.fail(ex.getMessage());
        }
    }
}
