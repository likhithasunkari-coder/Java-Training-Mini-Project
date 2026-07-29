package util;

import java.util.Scanner;

/**
 * Small helper around Scanner that adds basic input validation so the
 * console app doesn't crash on bad input (bonus: input validation).
 */
public class Menu {

    private final Scanner scanner;

    public Menu(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public String readNonEmpty(String prompt) {
        String value;
        do {
            value = readLine(prompt);
            if (value.isEmpty()) {
                System.out.println("This field cannot be empty. Please try again.");
            }
        } while (value.isEmpty());
        return value;
    }

    public int readInt(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    public double readDouble(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                double d = Double.parseDouble(value);
                if (d < 0) {
                    System.out.println("Value cannot be negative.");
                    continue;
                }
                return d;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    public void printHeader(String title) {
        String bar = "=".repeat(Math.max(40, title.length() + 8));
        System.out.println("\n" + bar);
        System.out.println("   " + title);
        System.out.println(bar);
    }

    public void pause() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
}
