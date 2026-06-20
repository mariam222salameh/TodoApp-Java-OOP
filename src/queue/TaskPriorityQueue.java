package todoapp.queue;

import todoapp.model.Task;
import java.util.ArrayList;
import java.util.List;

/**
 * A manually implemented Priority Queue for Task objects.
 *
 * Technical Requirement: "Implement priority queue manually"
 * — We do NOT use java.util.PriorityQueue.
 *
 * Internal Structure: An unsorted ArrayList. We insert in O(1)
 * and find/remove the highest-priority element in O(n).
 * This is a min-heap simulation using linear scan — appropriate
 * for a learning-focused project.
 *
 * Ordering is determined by Task.compareTo():
 *   1. Higher Priority enum first (HIGH > MEDIUM > LOW)
 *   2. Earlier deadline first (for equal priorities)
 *
 * OOP Principle: ENCAPSULATION — the internal list is private.
 * All interactions go through well-defined public methods.
 */
public class TaskPriorityQueue {

    // ── Internal Storage ─────────────────────────────────────────────────────
    private final List<Task> tasks;

    // ── Constructor ──────────────────────────────────────────────────────────
    public TaskPriorityQueue() {
        this.tasks = new ArrayList<>();
    }

    // ── Core Queue Operations ─────────────────────────────────────────────────

    /**
     * Adds a task to the queue.
     * Time complexity: O(1)
     */
    public void enqueue(Task task) {
        tasks.add(task);
    }

    /**
     * Removes and returns the highest-priority task.
     * Uses linear scan to find the "smallest" element by compareTo().
     * Time complexity: O(n)
     *
     * @throws IllegalStateException if the queue is empty.
     */
    public Task dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("Cannot dequeue from an empty task queue.");
        }
        int highestIndex = findHighestPriorityIndex();
        return tasks.remove(highestIndex);
    }

    /**
     * Returns (but does not remove) the highest-priority task.
     * Time complexity: O(n)
     */
    public Task peek() {
        if (isEmpty()) return null;
        return tasks.get(findHighestPriorityIndex());
    }

    /**
     * Removes a specific task by its ID.
     * @param taskId The ID of the task to remove.
     * @return true if found and removed; false otherwise.
     */
    public boolean removeById(int taskId) {
        return tasks.removeIf(t -> t.getId() == taskId);
    }

    /**
     * Finds a task by its ID without removing it.
     * @return The Task, or null if not found.
     */
    public Task findById(int taskId) {
        return tasks.stream()
                    .filter(t -> t.getId() == taskId)
                    .findFirst()
                    .orElse(null);
    }

    // ── Sorted Views ──────────────────────────────────────────────────────────

    /**
     * Returns all tasks sorted by priority (highest first), then deadline.
     * Uses insertion sort — clear and educational for an OOP project.
     */
    public List<Task> getSortedTasks() {
        List<Task> sorted = new ArrayList<>(tasks);
        insertionSort(sorted);
        return sorted;
    }

    /**
     * Returns only pending (not completed) tasks, sorted.
     */
    public List<Task> getPendingTasksSorted() {
        List<Task> pending = new ArrayList<>();
        for (Task t : tasks) {
            if (!t.isCompleted()) pending.add(t);
        }
        insertionSort(pending);
        return pending;
    }

    /**
     * Returns only completed tasks.
     */
    public List<Task> getCompletedTasks() {
        List<Task> done = new ArrayList<>();
        for (Task t : tasks) {
            if (t.isCompleted()) done.add(t);
        }
        return done;
    }

    /**
     * Returns tasks whose deadline has passed and are not yet completed.
     */
    public List<Task> getOverdueTasks() {
        List<Task> overdue = new ArrayList<>();
        for (Task t : tasks) {
            if (!t.isCompleted() && t.isPastDeadline()) overdue.add(t);
        }
        return overdue;
    }

    // ── State Queries ─────────────────────────────────────────────────────────

    public boolean isEmpty()  { return tasks.isEmpty(); }
    public int size()         { return tasks.size(); }

    /**
     * Provides a direct reference to the backing list (for file storage).
     */
    public List<Task> getAllTasks() {
        return tasks;
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    /**
     * Finds the index of the task with the highest priority (lowest compareTo value).
     */
    private int findHighestPriorityIndex() {
        int best = 0;
        for (int i = 1; i < tasks.size(); i++) {
            if (tasks.get(i).compareTo(tasks.get(best)) < 0) {
                best = i;
            }
        }
        return best;
    }

    /**
     * Insertion sort — O(n²) but readable and educational.
     * Sorts tasks from highest priority / earliest deadline to lowest.
     */
    private void insertionSort(List<Task> list) {
        for (int i = 1; i < list.size(); i++) {
            Task key = list.get(i);
            int j = i - 1;
            while (j >= 0 && list.get(j).compareTo(key) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }
}
