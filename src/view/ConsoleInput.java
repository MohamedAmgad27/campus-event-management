package view;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class ConsoleInput {
    private final Scanner in = new Scanner(System.in);

    public String text(String prompt) {
        System.out.print(prompt + ": ");
        if (!in.hasNextLine())
            System.exit(0);
        return in.nextLine().trim();
    }

    public int number(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(text(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Enter a whole number.");
            }
        }
    }

    public boolean yes(String prompt) {
        while (true) {
            String s = text(prompt + " (y/n)").toLowerCase();
            if (s.equals("y") || s.equals("n"))
                return s.equals("y");
        }
    }

    public LocalDateTime date(String prompt) {
        while (true) {
            try {
                return LocalDateTime.parse(text(prompt + " (yyyy-MM-dd HH:mm)"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date.");
            }
        }
    }
}
