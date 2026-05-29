package com.femzyk.system;

import java.util.ArrayList;

public class SystemLogger {

    // =========================================================================
    // PRIVATE STATIC VARIABLES
    // =========================================================================

    /**
     * The master event log storing all system events as formatted strings.
     *
     * WHY STATIC: There is one log for the entire system. It persists
     * across all method calls and is not tied to any object instance.
     *
     * WHY PRIVATE: External classes should only add to the log through
     * the logEvent() method, which formats entries consistently.
     */
    private static ArrayList<String> eventLog = new ArrayList<>();

    /**
     * Sequential counter used to number each log entry.
     * Makes it easy to reference specific events in discussion.
     */
    private static int eventCounter = 0;

    // =========================================================================
    // PRIVATE CONSTRUCTOR
    // =========================================================================

    /**
     * Private constructor prevents instantiation of this utility class.
     * SystemLogger is designed to be used statically only.
     * This is a best practice for utility/helper classes in enterprise Java.
     */
    private SystemLogger() {
        // Utility class — do not instantiate
    }

    // =========================================================================
    // PUBLIC STATIC METHODS
    // =========================================================================

    /**
     * Records a new event in the system log with a sequential entry number.
     *
     * This method is the ONLY way to add entries to the log, ensuring
     * all entries follow a consistent format. This is the "controlled
     * access" principle applied to a static collection.
     *
     * @param eventType Short category label (e.g., "ENROLL", "GRADE",
     *                  "ADD_COURSE", "WITHDRAW", "UPDATE")
     * @param message   Descriptive message of what occurred
     */
    public static void logEvent(String eventType, String message) {
        eventCounter++;
        String entry = String.format("[LOG #%03d] [%-12s] %s",
                eventCounter, eventType, message);
        eventLog.add(entry);
    }

    /**
     * Displays the complete system event log to the console.
     * Shows all recorded events in chronological order.
     *
     * If no events have been logged, displays an appropriate message.
     */
    public static void displayLog() {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║              SYSTEM EVENT LOG                    ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        if (eventLog.isEmpty()) {
            System.out.println("  No events have been logged yet.");
        } else {
            for (String entry : eventLog) {
                System.out.println("  " + entry);
            }
        }
        System.out.println("══════════════════════════════════════════════════");
        System.out.printf("  Total events recorded: %d%n%n", eventCounter);
    }

    /**
     * Returns the total number of events recorded in the system log.
     *
     * @return Total event count
     */
    public static int getTotalEvents() {
        return eventCounter;
    }

    /**
     * Returns a copy of the event log as an ArrayList.
     * Returns a copy (defensive copy) to prevent external modification
     * of the internal log — a key enterprise data integrity practice.
     *
     * @return New ArrayList containing all logged events
     */
    public static ArrayList<String> getEventLog() {
        return new ArrayList<>(eventLog); // Defensive copy
    }

    /**
     * Clears all events from the log and resets the counter.
     * Intended for testing or full system resets only.
     * Logs a reset event before clearing for traceability.
     */
    public static void clearLog() {
        int previousCount = eventCounter;
        eventLog.clear();
        eventCounter = 0;
        logEvent("SYSTEM", "Log cleared. Previous entry count: " + previousCount);
        System.out.println("System log cleared.");
    }
}
