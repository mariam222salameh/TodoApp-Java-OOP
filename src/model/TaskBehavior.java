package todoapp.model;

/**
 * Interface defining the behavior that all tasks must implement.
 * 
 * OOP Principle: ABSTRACTION — We define WHAT a task must do,
 * not HOW it does it. Any class implementing this interface
 * must provide its own implementation of these methods.
 */
public interface TaskBehavior {

    /**
     * Marks the task as completed.
     */
    void markAsCompleted();

    /**
     * Checks whether the task deadline has passed.
     * @return true if the deadline is in the past, false otherwise.
     */
    boolean isPastDeadline();

    /**
     * Returns a formatted summary string for display purposes.
     * @return A human-readable description of the task.
     */
    String getDisplaySummary();
}
