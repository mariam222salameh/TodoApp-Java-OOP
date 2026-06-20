package todoapp.storage;

import todoapp.model.*;
import todoapp.queue.TaskPriorityQueue;

import java.io.*;
import java.util.List;

/**
 * Handles reading and writing tasks to a plain-text file.
 *
 * Technical Requirement: "File storage"
 *
 * Format: Each task is stored on one line in CSV format.
 * Example line: REGULAR,1,Buy groceries,At the store,HIGH,2025-06-01,false
 *
 * OOP Principle: ENCAPSULATION — file I/O is fully isolated here.
 * The rest of the application doesn't know HOW tasks are stored.
 * If we switched to a database later, only this class would change.
 */
public class FileStorage {

    // ── Constants ─────────────────────────────────────────────────────────────
    private static final String DEFAULT_FILE = "tasks.txt";
    private final String filePath;

    // ── Constructor ──────────────────────────────────────────────────────────
    public FileStorage() {
        this(DEFAULT_FILE);
    }

    public FileStorage(String filePath) {
        this.filePath = filePath;
    }

    // ── Save ─────────────────────────────────────────────────────────────────

    /**
     * Saves all tasks from the queue to the file.
     * Overwrites any existing file content.
     *
     * @param queue The TaskPriorityQueue whose tasks will be persisted.
     */
    public void saveTasks(TaskPriorityQueue queue) {
        List<Task> allTasks = queue.getAllTasks();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Task task : allTasks) {
                // Use polymorphism: call the appropriate toFileString()
                if (task instanceof RegularTask) {
                    writer.write(((RegularTask) task).toFileString());
                } else if (task instanceof RecurringTask) {
                    writer.write(((RecurringTask) task).toFileString());
                }
                writer.newLine();
            }
            System.out.println("✔ Tasks saved to " + filePath);
        } catch (IOException e) {
            System.err.println("✘ Error saving tasks: " + e.getMessage());
        }
    }

    // ── Load ─────────────────────────────────────────────────────────────────

    /**
     * Loads tasks from the file and inserts them into the given queue.
     * Skips blank lines and unknown task types gracefully.
     *
     * @param queue The TaskPriorityQueue to populate.
     */
    public void loadTasks(TaskPriorityQueue queue) {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("ℹ No saved task file found. Starting fresh.");
            return;
        }

        int loaded = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // Determine task type from the first field
                if (line.startsWith("REGULAR")) {
                    queue.enqueue(RegularTask.fromFileString(line));
                    loaded++;
                } else if (line.startsWith("RECURRING")) {
                    queue.enqueue(RecurringTask.fromFileString(line));
                    loaded++;
                } else {
                    System.err.println("⚠ Unknown task type, skipping: " + line);
                }
            }
            System.out.println("✔ Loaded " + loaded + " task(s) from " + filePath);
        } catch (IOException e) {
            System.err.println("✘ Error loading tasks: " + e.getMessage());
        }
    }

    public String getFilePath() { return filePath; }
}
