package todoapp.model;

import java.time.LocalDate;

/**
 * Concrete subclass representing a one-time, regular task.
 *
 * OOP Principle: INHERITANCE — RegularTask inherits all fields
 * and methods from Task, and only adds/overrides what is specific to it.
 */
public class RegularTask extends Task {

    // ── Constructor ──────────────────────────────────────────────────────────
    public RegularTask(String title, String description,
                       Priority priority, LocalDate deadline) {
        super(title, description, priority, deadline);
    }

    // ── TaskBehavior ─────────────────────────────────────────────────────────

    /**
     * Provides a display summary specific to regular tasks.
     *
     * OOP Principle: POLYMORPHISM — this overrides the abstract method
     * declared in TaskBehavior, providing a RegularTask-specific format.
     */
    @Override
    public String getDisplaySummary() {
        return String.format(
            "📌 [Regular Task #%d]\n" +
            "   Title      : %s\n" +
            "   Description: %s\n" +
            "   Priority   : %s\n" +
            "   Deadline   : %s\n" +
            "   Status     : %s\n",
            getId(),
            getTitle(),
            getDescription(),
            getPriority(),
            getDeadline().format(DATE_FORMAT),
            isCompleted() ? "✔ Completed"
                : (isPastDeadline() ? "⚠ OVERDUE" : "⏳ Pending")
        );
    }

    // ── File Storage Serialization ────────────────────────────────────────────

    /**
     * Serializes this task to a single CSV-like line for file storage.
     * Format: TYPE,id,title,description,priority,deadline,completed
     */
    public String toFileString() {
        return String.join(",",
                "REGULAR",
                String.valueOf(getId()),
                getTitle(),
                getDescription(),
                getPriority().name(),
                getDeadline().format(DATE_FORMAT),
                String.valueOf(isCompleted())
        );
    }

    /**
     * Deserializes a RegularTask from a CSV-like line previously saved to file.
     */
    public static RegularTask fromFileString(String line) {
        String[] parts = line.split(",", 7);
        // parts[0] = "REGULAR", parts[1] = id (ignored; auto-assigned), ...
        String title       = parts[2];
        String description = parts[3];
        Priority priority  = Priority.valueOf(parts[4]);
        LocalDate deadline = LocalDate.parse(parts[5], DATE_FORMAT);
        boolean completed  = Boolean.parseBoolean(parts[6]);

        RegularTask task = new RegularTask(title, description, priority, deadline);
        if (completed) task.markAsCompleted();
        return task;
    }
}
