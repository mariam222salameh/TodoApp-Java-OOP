package todoapp.ui;

import todoapp.model.*;
import todoapp.notification.NotificationService;
import todoapp.queue.TaskPriorityQueue;
import todoapp.storage.FileStorage;

import java.util.List;
import java.util.Scanner;

/**
 * Console-based User Interface for the To-Do List Application.
 *
 * This class is the "Controller" in a simple MVC-style architecture:
 * - Model: Task, TaskPriorityQueue
 * - View:  Console output in this class
 * - Controller: The menu loop in this class
 *
 * OOP Principle: SEPARATION OF CONCERNS -- this class handles only
 * user interaction. Business logic stays in the model/queue classes.
 */
public class ConsoleUI {

    // -- Dependencies ----------------------------------------------------------
    private final TaskPriorityQueue queue;
    private final FileStorage storage;
    private final NotificationService notifier;
    private final InputValidator input;
    private final Scanner scanner;

    // -- Constructor (Dependency Injection) -----------------------------------
    public ConsoleUI() {
        this.scanner  = new Scanner(System.in);
        this.queue    = new TaskPriorityQueue();
        this.storage  = new FileStorage();
        this.notifier = new NotificationService(3); // warn 3 days ahead
        this.input    = new InputValidator(scanner);
    }

    // -- Application Entry Point -----------------------------------------------

    /**
     * Starts the application: loads saved tasks, checks notifications,
     * then enters the main menu loop.
     */
    public void start() {
        printBanner();
        storage.loadTasks(queue);          // Load from file on startup
        notifier.checkAndNotify(queue);    // Show overdue/upcoming alerts

        boolean running = true;
        while (running) {
            printMenu();
            int choice = input.readInt("Enter your choice: ", 1, 9);
            System.out.println();

            switch (choice) {
                case 1 -> addRegularTask();
                case 2 -> addRecurringTask();
                case 3 -> markTaskCompleted();
                case 4 -> viewAllTasksSorted();
                case 5 -> viewPendingTasks();
                case 6 -> viewCompletedTasks();
                case 7 -> viewOverdueTasks();
                case 8 -> deleteTask();
                case 9 -> running = exitApp();
            }
        }
    }

    // -- Menu Actions ----------------------------------------------------------

    /** Prompts the user for details and adds a new RegularTask. */
    private void addRegularTask() {
        System.out.println("-- Add Regular Task --------------------------");
        String title = input.readNonEmptyString("  Title      : ");
        String desc  = input.readNonEmptyString("  Description: ");
        Priority pri = input.readPriority();
        var deadline = input.readAnyDate("  Deadline (yyyy-MM-dd): ");

        RegularTask task = new RegularTask(title, desc, pri, deadline);
        queue.enqueue(task);
        storage.saveTasks(queue);
        System.out.println("\n* Task added successfully!\n");
        System.out.println(task.getDisplaySummary());
    }

    /** Prompts the user for details and adds a new RecurringTask. */
    private void addRecurringTask() {
        System.out.println("-- Add Recurring Task ------------------------");
        String title    = input.readNonEmptyString("  Title      : ");
        String desc     = input.readNonEmptyString("  Description: ");
        Priority pri    = input.readPriority();
        var deadline    = input.readAnyDate("  First deadline (yyyy-MM-dd): ");
        int interval    = input.readInt("  Repeat every N days: ", 1, 365);

        RecurringTask task = new RecurringTask(title, desc, pri, deadline, interval);
        queue.enqueue(task);
        storage.saveTasks(queue);
        System.out.println("\n* Recurring task added!\n");
        System.out.println(task.getDisplaySummary());
    }

    /** Marks a task as completed by ID. */
    private void markTaskCompleted() {
        if (queue.isEmpty()) { printEmptyMessage(); return; }

        System.out.println("-- Mark Task as Completed --------------------");
        viewAllTasksSorted();
        int id = input.readTaskId("  Enter Task ID to complete: ");

        Task task = queue.findById(id);
        if (task == null) {
            System.out.println("  ! Task #" + id + " not found.");
            return;
        }
        task.markAsCompleted();
        storage.saveTasks(queue);
        System.out.println("  * Task #" + id + " marked as completed.");
    }

    /** Shows all tasks sorted by priority then deadline. */
    private void viewAllTasksSorted() {
        List<Task> sorted = queue.getSortedTasks();
        System.out.println("-- All Tasks (sorted by Priority -> Deadline) -");
        if (sorted.isEmpty()) { printEmptyMessage(); return; }
        sorted.forEach(t -> System.out.println("  " + t));
        System.out.println();
    }

    /** Shows only pending tasks. */
    private void viewPendingTasks() {
        List<Task> pending = queue.getPendingTasksSorted();
        System.out.println("-- Pending Tasks -----------------------------");
        if (pending.isEmpty()) {
            System.out.println("  * No pending tasks. Great job!\n");
            return;
        }
        pending.forEach(t -> System.out.println("  " + t));
        System.out.println();
    }

    /** Shows only completed tasks. */
    private void viewCompletedTasks() {
        List<Task> done = queue.getCompletedTasks();
        System.out.println("-- Completed Tasks ---------------------------");
        if (done.isEmpty()) {
            System.out.println("  - No completed tasks yet.\n");
            return;
        }
        done.forEach(t -> System.out.println("  " + t));
        System.out.println();
    }

    /** Shows tasks whose deadline has passed and are still pending. */
    private void viewOverdueTasks() {
        List<Task> overdue = queue.getOverdueTasks();
        System.out.println("-- Overdue Tasks -----------------------------");
        if (overdue.isEmpty()) {
            System.out.println("  * No overdue tasks!\n");
            return;
        }
        overdue.forEach(t -> System.out.println("  ! " + t));
        System.out.println();
    }

    /** Deletes a task by ID after confirmation. */
    private void deleteTask() {
        if (queue.isEmpty()) { printEmptyMessage(); return; }

        System.out.println("-- Delete Task -------------------------------");
        viewAllTasksSorted();
        int id = input.readTaskId("  Enter Task ID to delete: ");

        Task task = queue.findById(id);
        if (task == null) {
            System.out.println("  ! Task #" + id + " not found.");
            return;
        }

        System.out.printf("  Are you sure you want to delete [#%d] %s? (y/n): ",
                id, task.getTitle());
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (confirm.equals("y")) {
            queue.removeById(id);
            storage.saveTasks(queue);
            System.out.println("  * Task deleted.");
        } else {
            System.out.println("  Cancelled.");
        }
    }

    /** Saves tasks and exits. */
    private boolean exitApp() {
        storage.saveTasks(queue);
        System.out.println("\nGoodbye! Your tasks have been saved. \n");
        scanner.close();
        return false; // stops the loop
    }

    // -- UI Helpers ------------------------------------------------------------

    private void printBanner() {
        System.out.println("*********************************************");
        System.out.println("* To-Do List Application            *");
        System.out.println("* Task Management with Priority Queue    *");
        System.out.println("*********************************************");
    }

    private void printMenu() {
        System.out.println("+-------------------------------------------+");
        System.out.println("|               MAIN MENU                   |");
        System.out.println("+-------------------------------------------+");
        System.out.println("|  1. Add Regular Task                      |");
        System.out.println("|  2. Add Recurring Task                    |");
        System.out.println("|  3. Mark Task as Completed                |");
        System.out.println("|  4. View All Tasks (sorted)               |");
        System.out.println("|  5. View Pending Tasks                    |");
        System.out.println("|  6. View Completed Tasks                  |");
        System.out.println("|  7. View Overdue Tasks                    |");
        System.out.println("|  8. Delete a Task                         |");
        System.out.println("|  9. Save & Exit                           |");
        System.out.println("+-------------------------------------------+");
    }

    private void printEmptyMessage() {
        System.out.println("  - Task list is empty. Add a task first.\n");
    }
}