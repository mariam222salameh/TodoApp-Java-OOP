package todoapp;

import todoapp.ui.ConsoleUI;

/**
 * ═══════════════════════════════════════════════════════════
 *   To-Do List Application — Main Entry Point
 *   
 *   Group  : Shahd Omari, Mariam Salameh, Ruaa Alobaidia
 *   Course : Object-Oriented Programming (OOP) — Java
 * ═══════════════════════════════════════════════════════════
 *
 * This class simply launches the application.
 * All logic is contained in the appropriate packages below:
 *
 *   todoapp.model        → Task, RegularTask, RecurringTask, Priority, TaskBehavior
 *   todoapp.queue        → TaskPriorityQueue (manual implementation)
 *   todoapp.storage      → FileStorage (file persistence)
 *   todoapp.notification → NotificationService (bonus feature)
 *   todoapp.ui           → ConsoleUI, InputValidator
 */
public class Main {

    public static void main(String[] args) {
        ConsoleUI app = new ConsoleUI();
        app.start();
    }
}
