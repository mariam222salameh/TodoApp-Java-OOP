package todoapp.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Abstract base class representing a generic Task.
 *
 * OOP Principles demonstrated here:
 *  - ENCAPSULATION: All fields are private; accessed only via getters/setters.
 *  - ABSTRACTION: This class is abstract — it cannot be instantiated directly.
 *    Subclasses must implement getDisplaySummary() from TaskBehavior.
 *  - INHERITANCE: Subclasses (e.g., RegularTask, RecurringTask) inherit
 *    all fields and common methods from this class.
 */
public abstract class Task implements TaskBehavior, Comparable<Task> {

    // ── Fields ───────────────────────────────────────────────────────────────
    private static int idCounter = 1;          // Auto-increments for each new task

    private final int    id;                   // Unique identifier (set at creation)
    private       String title;
    private       String description;
    private       Priority priority;
    private       LocalDate deadline;
    private       boolean completed;
    private final LocalDate createdDate;

    // Date formatter used throughout the application
    protected static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // ── Constructor ──────────────────────────────────────────────────────────
    public Task(String title, String description, Priority priority, LocalDate deadline) {
        this.id          = idCounter++;
        this.title       = title;
        this.description = description;
        this.priority    = priority;
        this.deadline    = deadline;
        this.completed   = false;
        this.createdDate = LocalDate.now();
    }

    // ── TaskBehavior implementations ─────────────────────────────────────────

    /**
     * Marks the task as completed.
     * Concrete logic is shared across all subclasses via this base class.
     */
    @Override
    public void markAsCompleted() {
        this.completed = true;
    }

    /**
     * Returns true if the task's deadline has already passed today.
     */
    @Override
    public boolean isPastDeadline() {
        return LocalDate.now().isAfter(this.deadline);
    }

    // getDisplaySummary() is left abstract — each subclass provides its own format.

    // ── Comparable ───────────────────────────────────────────────────────────

    /**
     * Natural ordering: higher priority first; for equal priority, earlier deadline first.
     * This is used by the priority queue to determine ordering.
     *
     * OOP Principle: POLYMORPHISM — compareTo() is called generically on any Task,
     * and the correct behavior is determined at runtime.
     */
    @Override
    public int compareTo(Task other) {
        // Compare by priority descending (HIGH > MEDIUM > LOW)
        int priorityCmp = Integer.compare(
                other.priority.getValue(), this.priority.getValue());
        if (priorityCmp != 0) return priorityCmp;

        // Tie-break by deadline ascending (sooner deadline = higher urgency)
        return this.deadline.compareTo(other.deadline);
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getId()                  { return id; }
    public String getTitle()            { return title; }
    public String getDescription()      { return description; }
    public Priority getPriority()       { return priority; }
    public LocalDate getDeadline()      { return deadline; }
    public boolean isCompleted()        { return completed; }
    public LocalDate getCreatedDate()   { return createdDate; }

    public void setTitle(String title)            { this.title = title; }
    public void setDescription(String desc)       { this.description = desc; }
    public void setPriority(Priority priority)    { this.priority = priority; }
    public void setDeadline(LocalDate deadline)   { this.deadline = deadline; }

    // ── toString ─────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return String.format("[%d] %-30s | %-6s | Deadline: %s | %s",
                id,
                title,
                priority,
                deadline.format(DATE_FORMAT),
                completed ? "✔ DONE" : (isPastDeadline() ? "⚠ OVERDUE" : "Pending"));
    }

    // ── Static reset (for testing) ────────────────────────────────────────────
    public static void resetIdCounter() { idCounter = 1; }
}
