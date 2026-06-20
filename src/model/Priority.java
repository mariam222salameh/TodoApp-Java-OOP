package todoapp.model;

/**
 * Enum representing the priority levels of a task.
 * 
 * Using an enum enforces a fixed set of valid priority values,
 * preventing invalid input and making comparisons reliable.
 */
public enum Priority {
    LOW(1),
    MEDIUM(2),
    HIGH(3);

    // Numeric value used for comparing priorities in the queue
    private final int value;

    Priority(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
