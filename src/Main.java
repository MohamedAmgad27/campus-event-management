import controller.EventController;
import model.EventManager;
import proxy.IRegistrationService;
import proxy.RegistrationProxy;
import view.AdminView;
import view.ConsoleInput;
import view.ParticipantView;

public class Main {
    public static void main(String[] args) {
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
                case 0 -> {
                    return;
                }
                default -> System.out.println("Unknown choice");
            }
        }
    }
}
