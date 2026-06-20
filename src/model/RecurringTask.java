package todoapp.model;

import java.time.LocalDate;

/**
 * Concrete subclass representing a recurring task (e.g., daily, weekly).
 *
 * OOP Principle: INHERITANCE & POLYMORPHISM — RecurringTask extends Task
 * and adds recurrence-specific logic. It overrides getDisplaySummary()
 * to include recurrence information.
 *
 * Professional Enhancement: Supporting recurring tasks makes the app
 * more realistic. When a recurring task is marked complete, it can
 * automatically reset with the next deadline.
 */
public class RecurringTask extends Task {

    // Additional field specific to recurring tasks
    private final int intervalDays; // How many days until it repeats

    // ── Constructor ──────────────────────────────────────────────────────────
    public RecurringTask(String title, String description,
                         Priority priority, LocalDate deadline, int intervalDays) {
        super(title, description, priority, deadline);
        this.intervalDays = intervalDays;
    }

    // ── Recurrence Logic ─────────────────────────────────────────────────────

    /**
     * Overrides markAsCompleted to reset the deadline for next occurrence.
     * The task becomes "pending" again with the updated deadline.
     *
     * OOP Principle: POLYMORPHISM — same method name, different behavior.
     */
    @Override
    public void markAsCompleted() {
        // Advance deadline by the interval rather than permanently completing
        setDeadline(LocalDate.now().plusDays(intervalDays));
        // We intentionally do NOT call super.markAsCompleted() so it stays active
        System.out.println("↻ Recurring task reset. Next deadline: " + getDeadline());
    }

    public int getIntervalDays() { return intervalDays; }

    // ── TaskBehavior ─────────────────────────────────────────────────────────

    @Override
    public String getDisplaySummary() {
        return String.format(
            "🔁 [Recurring Task #%d — every %d days]\n" +
            "   Title      : %s\n" +
            "   Description: %s\n" +
            "   Priority   : %s\n" +
            "   Next Due   : %s\n" +
            "   Status     : %s\n",
            getId(),
            intervalDays,
            getTitle(),
            getDescription(),
            getPriority(),
            getDeadline().format(DATE_FORMAT),
            isPastDeadline() ? "⚠ OVERDUE" : "⏳ Pending"
        );
    }

    // ── File Storage Serialization ────────────────────────────────────────────

    public String toFileString() {
        return String.join(",",
                "RECURRING",
                String.valueOf(getId()),
                getTitle(),
                getDescription(),
                getPriority().name(),
                getDeadline().format(DATE_FORMAT),
                String.valueOf(isCompleted()),
                String.valueOf(intervalDays)
        );
    }

    public static RecurringTask fromFileString(String line) {
        String[] parts = line.split(",", 8);
        String title       = parts[2];
        String description = parts[3];
        Priority priority  = Priority.valueOf(parts[4]);
        LocalDate deadline = LocalDate.parse(parts[5], DATE_FORMAT);
        int interval       = Integer.parseInt(parts[7]);
        return new RecurringTask(title, description, priority, deadline, interval);
    }
}
