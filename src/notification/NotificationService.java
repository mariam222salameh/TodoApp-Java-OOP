package todoapp.notification;

import todoapp.model.Task;
import todoapp.queue.TaskPriorityQueue;

import java.time.LocalDate;
import java.util.List;

/**
 * Bonus Feature: Notification system.
 *
 * Checks the task queue and alerts the user about:
 *   1. Tasks that are overdue (past deadline, not completed).
 *   2. Tasks due within the next N days (configurable "warning window").
 *
 * OOP Principle: SINGLE RESPONSIBILITY — this class does one thing:
 * analyze deadlines and produce alerts. It doesn't manage tasks or UI.
 */
public class NotificationService {

    // ── Configuration ─────────────────────────────────────────────────────────
    private final int warningDaysAhead; // Notify this many days before deadline

    // ── Constructor ──────────────────────────────────────────────────────────
    public NotificationService(int warningDaysAhead) {
        this.warningDaysAhead = warningDaysAhead;
    }

    public NotificationService() {
        this(3); // Default: warn 3 days before deadline
    }

    // ── Notification Check ────────────────────────────────────────────────────

    /**
     * Scans all tasks in the queue and prints appropriate notifications.
     * Returns the total number of alerts generated.
     */
    public int checkAndNotify(TaskPriorityQueue queue) {
        List<Task> all = queue.getAllTasks();
        LocalDate today = LocalDate.now();
        LocalDate warnCutoff = today.plusDays(warningDaysAhead);

        int alertCount = 0;

        System.out.println("\n-----------------------------------");
        System.out.println("|          NOTIFICATIONS             |");
        System.out.println(" ------------------------------------");

        for (Task task : all) {
            if (task.isCompleted()) continue;

            // ── Overdue alert ────────────────────────────────────────────────
            if (task.isPastDeadline()) {
                System.out.printf("  ⛔ OVERDUE  — [#%d] %s (was due %s)%n",
                        task.getId(), task.getTitle(), task.getDeadline());
                alertCount++;

            // ── Upcoming deadline warning ────────────────────────────────────
            } else if (!task.getDeadline().isAfter(warnCutoff)) {
                long daysLeft = today.until(task.getDeadline()).getDays();
                System.out.printf("  ⚠ DUE SOON — [#%d] %s (%d day(s) left)%n",
                        task.getId(), task.getTitle(), daysLeft);
                alertCount++;
            }
        }

        if (alertCount == 0) {
            System.out.println("  ✅ No urgent notifications. You're on track!");
        }

        System.out.println();
        return alertCount;
    }
}
