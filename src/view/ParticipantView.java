package view;

import controller.EventController;
import model.Event;
import model.ParticipantType;
import model.Registration;
import model.RegistrationResult;

public class ParticipantView {
    private final EventController controller;
    private final ConsoleInput in;

    public ParticipantView(EventController controller, ConsoleInput in) {
        this.controller = controller;
        this.in = in;
    }

    public void run() {
        while (true) {
            System.out.println(
                    "\n[Participant] 1 Create record  2 Events  3 Register  4 Cancel  5 My registrations  6 Notifications  0 Back");
            switch (in.number("Choice")) {
                case 1 -> showResult(controller.createParticipant(in.number("ID"), in.text("Name"), in.text("Email"),
                        in.yes("Student? (n = staff)") ? ParticipantType.STUDENT : ParticipantType.STAFF));
                case 2 -> displayEvents();
                case 3 -> {
                    showResult(controller.register(in.number("Event ID"), in.number("Your ID")));
                    displayEvents();
                }
                case 4 -> {
                    showResult(controller.cancel(in.number("Event ID"), in.number("Your ID")));
                    displayEvents();
                }
                case 5 -> displayRegistrations(in.number("Your ID"));
                case 6 -> controller.getNotifications(in.number("Your ID")).forEach(System.out::println);
                case 0 -> {
                    return;
                }
                default -> System.out.println("Unknown choice");
            }
        }
    }

    public void displayEvents() {
        if (controller.getEvents().isEmpty())
            System.out.println("No events.");
        for (Event e : controller.getEvents())
            System.out.printf("#%d %s | %s | free %d/%d | %s | waiting %d%n", e.getId(), e.getTitle(), e.getDate(),
                    e.getAvailableSeats(), e.getCapacity(), e.getState().getClass().getSimpleName(),
                    e.getWaitingList().size());
    }

    public void displayRegistrations(int participantId) {
        if (controller.getParticipant(participantId) == null) {
            System.out.println("Unknown participant");
            return;
        }
        for (Event e : controller.getEvents())
            for (Registration r : e.getRegistrations())
                if (r.getParticipant().getId() == participantId)
                    System.out.println(e.getTitle() + ": " + r.getStatus());
    }

    public void showResult(RegistrationResult r) {
        System.out.println((r.isSuccess() ? "OK: " : "REJECTED: ") + r.getMessage());
    }
}
