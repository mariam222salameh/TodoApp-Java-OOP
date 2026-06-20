package todoapp.ui;

import todoapp.model.Priority;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Utility class for reading and validating user input from the console.
 *
 * Professional Enhancement: Centralizing input validation here prevents
 * crashes from bad user input and keeps the main UI class clean.
 *
 * OOP Principle: SINGLE RESPONSIBILITY — this class is only responsible
 * for reading validated input. Nothing else.
 */
public class InputValidator {

    private final Scanner scanner;

    public InputValidator(Scanner scanner) {
        this.scanner = scanner;
    }

    // ── String Input ──────────────────────────────────────────────────────────

    /**
     * Reads a non-empty string from the user.
     * Re-prompts until a non-blank value is entered.
     */
    public String readNonEmptyString(String prompt) {
        String input;
        do {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("  ✘ Input cannot be empty. Please try again.");
            }
        } while (input.isEmpty());
        return input;
    }

    // ── Integer Input ─────────────────────────────────────────────────────────

    /**
     * Reads an integer within [min, max] range.
     * Re-prompts until a valid integer is entered.
     */
    public int readInt(String prompt, int min, int max) {
        int value;
        while (true) {
            System.out.print(prompt);
            try {
                value = Integer.parseInt(scanner.nextLine().trim());
                if (value >= min && value <= max) return value;
                System.out.printf("  ✘ Please enter a number between %d and %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("  ✘ Invalid number. Please try again.");
            }
        }
    }

    // ── Date Input ────────────────────────────────────────────────────────────

    /**
     * Reads a future date in yyyy-MM-dd format.
     * Re-prompts if the format is wrong OR if the date is in the past.
     */
    public LocalDate readFutureDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                LocalDate date = LocalDate.parse(input);
                if (date.isBefore(LocalDate.now())) {
                    System.out.println("  ✘ Deadline cannot be in the past.");
                } else {
                    return date;
                }
            } catch (DateTimeParseException e) {
                System.out.println("  ✘ Invalid date format. Use yyyy-MM-dd (e.g., 2025-12-31).");
            }
        }
    }

    /**
     * Same as readFutureDate but also accepts past dates (for overdue testing).
     */
    public LocalDate readAnyDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("  ✘ Invalid date. Use yyyy-MM-dd.");
            }
        }
    }

    // ── Priority Input ────────────────────────────────────────────────────────

    /**
     * Presents the Priority options and reads a valid selection.
     */
    public Priority readPriority() {
        System.out.println("  Priority options: 1=LOW  2=MEDIUM  3=HIGH");
        int choice = readInt("  Enter priority: ", 1, 3);
        return switch (choice) {
            case 1 -> Priority.LOW;
            case 2 -> Priority.MEDIUM;
            default -> Priority.HIGH;
        };
    }

    // ── Task ID Input ─────────────────────────────────────────────────────────

    /**
     * Reads a positive integer task ID.
     */
    public int readTaskId(String prompt) {
        return readInt(prompt, 1, Integer.MAX_VALUE);
    }
}
