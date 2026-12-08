import controller.*; import model.*; import service.*; import view.*;

public class Main {
    public static void main(String[] args) {
        // TODO (Proxy owner): give the proxy its RegistrationService if the constructor needs it
        IRegistrationService service = new RegistrationProxy();
        EventController controller = new EventController(service, new EventManager());
        ConsoleInput in = new ConsoleInput();
        ParticipantView participant = new ParticipantView(controller, in);
        AdminView admin = new AdminView(controller, in);
        while (true) {
            System.out.println("\n1 Participant  2 Admin  0 Exit");
            switch (in.number("Choice")) {
                case 1 -> participant.run();
                case 2 -> admin.manageEvents();
                case 0 -> { return; }
                default -> System.out.println("Unknown choice");
            }
        }
    }
}
