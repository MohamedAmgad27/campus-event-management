package view;

import controller.EventController;
import model.Event;
import model.Registration;
import model.RegistrationResult;

public class AdminView {
    private final EventController controller;
    private final ConsoleInput in;

    public AdminView(EventController controller, ConsoleInput in) {
        this.controller = controller;
        this.in = in;
    }

    public void manageEvents() {
        while (true) {
            System.out.println(
                    "\n[Admin] 1 Create  2 Dashboard  3 Capacity  4 Policy  5 Close  6 Reopen  7 Waiting list on/off  8 Remove  9 Audit log  0 Back");
            switch (in.number("Choice")) {
                case 1 -> show(controller.createEvent(in.number("Event ID"), in.text("Title"), in.date("Date"),
                        in.number("Capacity"), in.yes("Allow waiting list?"), in.yes("Student priority? (n = staff)")));
                case 2 -> displayDashboard();
                case 3 -> show(controller.updateCapacity(in.number("Event ID"), in.number("New capacity")));
                case 4 -> show(controller.changePolicy(in.number("Event ID"), in.yes("Student priority? (n = staff)")));
                case 5 -> show(controller.closeRegistration(in.number("Event ID")));
                case 6 -> show(controller.reopenRegistration(in.number("Event ID")));
                case 7 -> show(controller.setWaitingListAllowed(in.number("Event ID"), in.yes("Allow waiting list?")));
                case 8 -> show(controller.removeEvent(in.number("Event ID")));
                case 9 -> displayAuditLog();
                case 0 -> {
                    return;
                }
                default -> System.out.println("Unknown choice");
            }
        }
    }

    public void displayDashboard() {
        for (Event e : controller.getEvents()) {
            System.out.printf("%n#%d %s | free %d/%d | %s | %s | waiting list %s%n", e.getId(), e.getTitle(),
                    e.getAvailableSeats(), e.getCapacity(), e.getState().getClass().getSimpleName(),
                    e.getPolicy().getClass().getSimpleName(), e.isWaitingListAllowed() ? "on" : "off");
            for (Registration r : e.getRegistrations())
                System.out.println("  " + r.getId() + ". " + r.getParticipant().getName() + " "
                        + r.getParticipant().getType() + " " + r.getStatus());
        }
    }

    public void displayAuditLog() {
        controller.getLogs().forEach(System.out::println);
    }

    private void show(RegistrationResult r) {
        System.out.println((r.isSuccess() ? "OK: " : "REJECTED: ") + r.getMessage());
        displayDashboard();
    }
}
