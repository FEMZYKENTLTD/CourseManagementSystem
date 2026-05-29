package com.femzyk.system;

import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.Scanner;
import javax.swing.UIManager;

public class Main {

    // =========================================================================
    // CLASS-LEVEL SCANNER
    // =========================================================================

    /**
     * Single shared Scanner for all input operations.
     * Opened once at start, closed on exit to prevent resource leaks.
     *
     * Static: shared across all handler methods in this class.
     * Private: only Main class methods should read input.
     */
    private static final Scanner scanner = new Scanner(System.in);

    // =========================================================================
    // ENTRY POINT
    // =========================================================================

    /**
     * Main entry point of the application.
     *
     * Displays the welcome banner, then enters the main menu loop.
     * The loop continues until the administrator selects option 0 (Exit).
     *
     * @param args Command-line arguments (not used in this implementation)
     */
    public static void main(String[] args) {
        boolean forceCli = false;
        for (String arg : args) {
            if (arg.equalsIgnoreCase("--cli")) {
                forceCli = true;
            }
        }

        if (forceCli || GraphicsEnvironment.isHeadless()) {
            System.out.println("[INFO] Launching System in Console (CLI) Mode...");
            runConsoleCLI();
        } else {
            System.out.println("[INFO] Launching System in Graphical User Interface (GUI) Mode...");
            // Set System Look & Feel to make GUI look matching the native OS
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Fallback to default Swing Look & Feel
            }
            // Launch Swing GUI
            javax.swing.SwingUtilities.invokeLater(() -> {
                MainGUI gui = new MainGUI();
                gui.setVisible(true);
            });
        }
    }

    /**
     * Runs the original interactive Command-Line Interface menu.
     */
    public static void runConsoleCLI() {
        displayWelcomeBanner();
        SystemLogger.logEvent("SYSTEM", "Administrator session started (CLI).");

        boolean running = true;

        while (running) {
            displayMainMenu();
            int choice = getIntInput("  Enter your choice: ");

            switch (choice) {
                case 1:  handleAddCourse();                break;
                case 2:  handleRegisterStudent();          break;
                case 3:  handleEnrollStudent();            break;
                case 4:  handleAssignGrade();              break;
                case 5:  handleCalculateOverallGrade();    break;
                case 6:  CourseManagement.displayAllCourses();   break;
                case 7:  CourseManagement.displayAllStudents();  break;
                case 8:  handleViewTranscript();           break;
                case 9:  handleViewGradeHistory();         break;
                case 10: handleUpdateStudentInfo();        break;
                case 11: handleUpdateCourseInfo();         break;
                case 12: handleWithdrawStudent();          break;
                case 13: handleRemoveCourse();             break;
                case 14: CourseManagement.displaySystemStatistics(); break;
                case 15: SystemLogger.displayLog();        break;
                case 0:
                    SystemLogger.logEvent("SYSTEM",
                            "Administrator session ended (CLI).");
                    System.out.println(
                        "\n  Thank you for using the University Management System.");
                    System.out.println(
                        "  Session ended. Goodbye!\n");
                    running = false;
                    break;
                default:
                    System.out.println(
                        "\n  [WARNING] Invalid option. "
                        + "Please select 0-15 from the menu.");
            }
        }

        scanner.close(); // Release resource on clean exit
    }

    // =========================================================================
    // DISPLAY METHODS
    // =========================================================================

    /**
     * Displays the application welcome banner on startup.
     * Establishes the professional tone of the administrator interface.
     */
    private static void displayWelcomeBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════════════╗");
        System.out.println("  ║     UNIVERSITY COURSE ENROLLMENT & GRADE SYSTEM          ║");
        System.out.println("  ║                 Enterprise Edition v3.0                  ║");
        System.out.println("  ║           Administrator Command-Line Interface           ║");
        System.out.println("  ║                                                          ║");
        System.out.println("  ║  CS 1102-01 Programming 1 | Unit 7 | AY2026-T4           ║");
        System.out.println("  ║  University of the People                                ║");
        System.out.println("  ╚══════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    /**
     * Displays the main administrator menu with all available options.
     */
    private static void displayMainMenu() {
        System.out.println("  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║           ADMINISTRATOR MAIN MENU            ║");
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.println("  ║  COURSE OPERATIONS                           ║");
        System.out.println("  ║   1.  Add New Course                         ║");
        System.out.println("  ║   6.  View All Courses                       ║");
        System.out.println("  ║  11.  Update Course Information              ║");
        System.out.println("  ║  13.  Remove Course from System              ║");
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.println("  ║  STUDENT OPERATIONS                          ║");
        System.out.println("  ║   2.  Register New Student                   ║");
        System.out.println("  ║   7.  View All Students                      ║");
        System.out.println("  ║  10.  Update Student Information             ║");
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.println("  ║  ENROLLMENT OPERATIONS                       ║");
        System.out.println("  ║   3.  Enroll Student in Course               ║");
        System.out.println("  ║  12.  Withdraw Student from Course           ║");
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.println("  ║  GRADE OPERATIONS                            ║");
        System.out.println("  ║   4.  Assign Grade to Student                ║");
        System.out.println("  ║   5.  Calculate Overall Grade & GPA          ║");
        System.out.println("  ║   8.  View Student Transcript                ║");
        System.out.println("  ║   9.  View Grade History (Audit Trail)       ║");
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.println("  ║  SYSTEM                                      ║");
        System.out.println("  ║  14.  System Statistics                      ║");
        System.out.println("  ║  15.  View System Event Log                  ║");
        System.out.println("  ║   0.  Exit                                   ║");
        System.out.println("  ╚══════════════════════════════════════════════╝");
    }

    // =========================================================================
    // HANDLER METHODS — COURSE OPERATIONS
    // =========================================================================

    /**
     * Handles the Add New Course workflow.
     * Prompts for course code, name, and capacity.
     * Delegates to CourseManagement.addCourse().
     */
    private static void handleAddCourse() {
        System.out.println("\n  ── ADD NEW COURSE ──────────────────────────────");
        System.out.print("  Course code (e.g., CS101): ");
        String code = scanner.nextLine().trim();

        if (code.isEmpty()) {
            System.out.println("  [ERROR] Course code cannot be blank.");
            return;
        }

        System.out.print("  Course name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("  [ERROR] Course name cannot be blank.");
            return;
        }

        int capacity = getIntInput("  Maximum capacity (students): ");
        if (capacity <= 0) {
            System.out.println("  [ERROR] Capacity must be a positive integer.");
            return;
        }

        CourseManagement.addCourse(code, name, capacity);
    }

    /**
     * Handles the Update Course Information workflow.
     * Allows updating course name and/or maximum capacity.
     * courseCode is immutable and cannot be changed.
     */
    private static void handleUpdateCourseInfo() {
        System.out.println("\n  ── UPDATE COURSE INFORMATION ───────────────────");

        if (CourseManagement.getCourses().isEmpty()) {
            System.out.println("  [INFO] No courses in the system yet.");
            return;
        }

        CourseManagement.displayAllCourses();
        System.out.print("  Enter course code to update: ");
        String code = scanner.nextLine().trim();

        Course course = CourseManagement.findCourseByCode(code);
        if (course == null) {
            System.out.println("  [ERROR] Course '" + code + "' not found.");
            return;
        }

        System.out.println("  Current name: " + course.getCourseName());
        System.out.print("  New name (Enter to keep current): ");
        String newName = scanner.nextLine().trim();
        if (!newName.isEmpty()) {
            course.setCourseName(newName);
            System.out.println("  [SUCCESS] Course name updated.");
            SystemLogger.logEvent("UPDATE_COURSE",
                    course.getCourseCode() + " name changed to: " + newName);
        }

        System.out.println("  Current capacity: " + course.getMaxCapacity());
        System.out.print("  New capacity (0 to keep current): ");
        int newCap = getIntInput("");
        if (newCap > 0) {
            course.setMaxCapacity(newCap);
            SystemLogger.logEvent("UPDATE_COURSE",
                    course.getCourseCode() + " capacity changed to: " + newCap);
        }
    }

    /**
     * Handles the Remove Course workflow.
     * Enforces the rule that only empty courses can be removed.
     */
    private static void handleRemoveCourse() {
        System.out.println("\n  ── REMOVE COURSE ───────────────────────────────");

        if (CourseManagement.getCourses().isEmpty()) {
            System.out.println("  [INFO] No courses in the system to remove.");
            return;
        }

        CourseManagement.displayAllCourses();
        System.out.print("  Enter course code to remove: ");
        String code = scanner.nextLine().trim();

        System.out.print("  Confirm removal of '" + code
                + "'? This action cannot be undone. (yes/no): ");
        String confirm = scanner.nextLine().trim();

        if (confirm.equalsIgnoreCase("yes")) {
            CourseManagement.removeCourse(code);
        } else {
            System.out.println("  [INFO] Course removal cancelled.");
        }
    }

    // =========================================================================
    // HANDLER METHODS — STUDENT OPERATIONS
    // =========================================================================

    /**
     * Handles the Register New Student workflow.
     * Prompts for name and ID, delegates to CourseManagement.registerStudent().
     */
    private static void handleRegisterStudent() {
        System.out.println("\n  ── REGISTER NEW STUDENT ────────────────────────");
        System.out.print("  Student full name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("  [ERROR] Student name cannot be blank.");
            return;
        }

        System.out.print("  Student ID (e.g., STU001): ");
        String id = scanner.nextLine().trim();

        if (id.isEmpty()) {
            System.out.println("  [ERROR] Student ID cannot be blank.");
            return;
        }

        CourseManagement.registerStudent(name, id);
    }

    /**
     * Handles the Update Student Information workflow.
     * Allows updating student name and/or ID with duplicate ID checking.
     */
    private static void handleUpdateStudentInfo() {
        System.out.println("\n  ── UPDATE STUDENT INFORMATION ──────────────────");

        if (CourseManagement.getStudents().isEmpty()) {
            System.out.println("  [INFO] No students registered yet.");
            return;
        }

        CourseManagement.displayAllStudents();
        System.out.print("  Enter student ID to update: ");
        String id = scanner.nextLine().trim();

        Student student = CourseManagement.findStudentById(id);
        if (student == null) {
            System.out.println("  [ERROR] Student ID '" + id + "' not found.");
            return;
        }

        System.out.println("  Current name: " + student.getName());
        System.out.print("  New name (Enter to keep current): ");
        String newName = scanner.nextLine().trim();
        if (!newName.isEmpty()) {
            student.setName(newName);
            System.out.println("  [SUCCESS] Student name updated to: " + newName);
            SystemLogger.logEvent("UPDATE_STUDENT",
                    id + " name updated to: " + newName);
        }

        System.out.println("  Current ID: " + student.getId());
        System.out.print("  New ID (Enter to keep current): ");
        String newId = scanner.nextLine().trim();
        if (!newId.isEmpty()) {
            if (CourseManagement.findStudentById(newId) != null) {
                System.out.println("  [ERROR] ID '" + newId
                        + "' is already in use. ID not changed.");
            } else {
                SystemLogger.logEvent("UPDATE_STUDENT",
                        "ID changed from " + student.getId() + " to: " + newId);
                student.setId(newId);
                System.out.println("  [SUCCESS] Student ID updated to: " + newId);
            }
        }
    }

    // =========================================================================
    // HANDLER METHODS — ENROLLMENT OPERATIONS
    // =========================================================================

    /**
     * Handles the Enroll Student in Course workflow.
     * Shows student registry and course catalog, prompts for selections.
     */
    private static void handleEnrollStudent() {
        System.out.println("\n  ── ENROLL STUDENT IN COURSE ────────────────────");

        if (CourseManagement.getStudents().isEmpty()) {
            System.out.println("  [INFO] No students registered. Register a student first.");
            return;
        }
        if (CourseManagement.getCourses().isEmpty()) {
            System.out.println("  [INFO] No courses available. Add a course first.");
            return;
        }

        CourseManagement.displayAllStudents();
        System.out.print("  Enter student ID: ");
        String studentId = scanner.nextLine().trim();

        Student student = CourseManagement.findStudentById(studentId);
        if (student == null) {
            System.out.println("  [ERROR] Student ID '" + studentId + "' not found.");
            return;
        }

        CourseManagement.displayAllCourses();
        System.out.print("  Enter course code: ");
        String courseCode = scanner.nextLine().trim();

        Course course = CourseManagement.findCourseByCode(courseCode);
        if (course == null) {
            System.out.println("  [ERROR] Course '" + courseCode + "' not found.");
            return;
        }

        CourseManagement.enrollStudent(student, course);
    }

    /**
     * Handles the Withdraw Student from Course workflow.
     * Shows the student's enrolled courses before prompting for selection.
     */
    private static void handleWithdrawStudent() {
        System.out.println("\n  ── WITHDRAW STUDENT FROM COURSE ────────────────");

        if (CourseManagement.getStudents().isEmpty()) {
            System.out.println("  [INFO] No students registered yet.");
            return;
        }

        CourseManagement.displayAllStudents();
        System.out.print("  Enter student ID: ");
        String studentId = scanner.nextLine().trim();

        Student student = CourseManagement.findStudentById(studentId);
        if (student == null) {
            System.out.println("  [ERROR] Student ID '" + studentId + "' not found.");
            return;
        }

        ArrayList<Course> enrolled = student.getEnrolledCourses();
        if (enrolled.isEmpty()) {
            System.out.println("  [INFO] " + student.getName()
                    + " is not enrolled in any courses.");
            return;
        }

        System.out.println("\n  Courses enrolled by " + student.getName() + ":");
        for (int i = 0; i < enrolled.size(); i++) {
            System.out.printf("    %d. %-8s — %s%n",
                    (i + 1),
                    enrolled.get(i).getCourseCode(),
                    enrolled.get(i).getCourseName());
        }

        System.out.print("  Enter course code to withdraw from: ");
        String courseCode = scanner.nextLine().trim();

        Course course = CourseManagement.findCourseByCode(courseCode);
        if (course == null) {
            System.out.println("  [ERROR] Course '" + courseCode + "' not found.");
            return;
        }

        System.out.print("  Confirm withdrawal of " + student.getName()
                + " from '" + course.getCourseName() + "'? (yes/no): ");
        String confirm = scanner.nextLine().trim();

        if (confirm.equalsIgnoreCase("yes")) {
            CourseManagement.withdrawStudent(student, course);
        } else {
            System.out.println("  [INFO] Withdrawal cancelled.");
        }
    }

    // =========================================================================
    // HANDLER METHODS — GRADE OPERATIONS
    // =========================================================================

    /**
     * Handles the Assign Grade to Student workflow.
     * Shows enrolled courses for the selected student before prompting.
     */
    private static void handleAssignGrade() {
        System.out.println("\n  ── ASSIGN GRADE TO STUDENT ─────────────────────");

        if (CourseManagement.getStudents().isEmpty()) {
            System.out.println("  [INFO] No students registered yet.");
            return;
        }

        CourseManagement.displayAllStudents();
        System.out.print("  Enter student ID: ");
        String studentId = scanner.nextLine().trim();

        Student student = CourseManagement.findStudentById(studentId);
        if (student == null) {
            System.out.println("  [ERROR] Student ID '" + studentId + "' not found.");
            return;
        }

        ArrayList<Course> enrolled = student.getEnrolledCourses();
        if (enrolled.isEmpty()) {
            System.out.println("  [INFO] " + student.getName()
                    + " is not enrolled in any courses.");
            return;
        }

        System.out.println("\n  Enrolled courses for " + student.getName() + ":");
        for (int i = 0; i < enrolled.size(); i++) {
            double existing = student.getGrade(enrolled.get(i));
            String gradeStr = (existing >= 0)
                    ? String.format("(current: %.2f)", existing)
                    : "(not yet graded)";
            System.out.printf("    %d. %-8s — %-25s %s%n",
                    (i + 1),
                    enrolled.get(i).getCourseCode(),
                    enrolled.get(i).getCourseName(),
                    gradeStr);
        }

        System.out.print("  Enter course code: ");
        String courseCode = scanner.nextLine().trim();

        Course course = CourseManagement.findCourseByCode(courseCode);
        if (course == null) {
            System.out.println("  [ERROR] Course '" + courseCode + "' not found.");
            return;
        }

        double grade = getDoubleInput("  Enter grade (0.0 - 100.0): ");
        if (grade < 0.0 || grade > 100.0) {
            System.out.println("  [ERROR] Grade must be between 0.0 and 100.0.");
            return;
        }

        CourseManagement.assignGrade(student, course, grade);
    }

    /**
     * Handles the Calculate Overall Grade & GPA workflow.
     * Displays the full grade report including GPA and academic standing.
     */
    private static void handleCalculateOverallGrade() {
        System.out.println("\n  ── CALCULATE OVERALL GRADE & GPA ───────────────");

        if (CourseManagement.getStudents().isEmpty()) {
            System.out.println("  [INFO] No students registered yet.");
            return;
        }

        CourseManagement.displayAllStudents();
        System.out.print("  Enter student ID: ");
        String studentId = scanner.nextLine().trim();

        Student student = CourseManagement.findStudentById(studentId);
        if (student == null) {
            System.out.println("  [ERROR] Student ID '" + studentId + "' not found.");
            return;
        }

        CourseManagement.calculateOverallGrade(student);
    }

    /**
     * Handles the View Student Transcript workflow.
     * Displays a formatted academic transcript for the selected student.
     */
    private static void handleViewTranscript() {
        System.out.println("\n  ── VIEW STUDENT TRANSCRIPT ─────────────────────");

        if (CourseManagement.getStudents().isEmpty()) {
            System.out.println("  [INFO] No students registered yet.");
            return;
        }

        CourseManagement.displayAllStudents();
        System.out.print("  Enter student ID: ");
        String studentId = scanner.nextLine().trim();

        Student student = CourseManagement.findStudentById(studentId);
        if (student == null) {
            System.out.println("  [ERROR] Student ID '" + studentId + "' not found.");
            return;
        }

        CourseManagement.displayStudentTranscript(student);
    }

    /**
     * Handles the View Grade History (Audit Trail) workflow.
     * Shows every grade ever assigned to the selected student,
     * including updates and timestamps.
     */
    private static void handleViewGradeHistory() {
        System.out.println("\n  ── VIEW GRADE HISTORY (AUDIT TRAIL) ────────────");

        if (CourseManagement.getStudents().isEmpty()) {
            System.out.println("  [INFO] No students registered yet.");
            return;
        }

        CourseManagement.displayAllStudents();
        System.out.print("  Enter student ID: ");
        String studentId = scanner.nextLine().trim();

        Student student = CourseManagement.findStudentById(studentId);
        if (student == null) {
            System.out.println("  [ERROR] Student ID '" + studentId + "' not found.");
            return;
        }

        CourseManagement.displayGradeHistory(student);
    }

    // =========================================================================
    // UTILITY / INPUT HELPER METHODS
    // =========================================================================

    /**
     * Prompts the user for an integer value with full error handling.
     *
     * Behavior:
     *   - Displays the prompt string (if non-empty)
     *   - Reads input and attempts to parse as integer
     *   - If parsing fails (NumberFormatException), displays error
     *     and re-prompts — loop continues until valid integer entered
     *   - The program NEVER crashes due to invalid integer input
     *
     * @param prompt The prompt message to display (can be empty string)
     * @return A valid integer entered by the administrator
     */
    private static int getIntInput(String prompt) {
        while (true) {
            try {
                if (!prompt.isEmpty()) {
                    System.out.print(prompt);
                }
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println(
                    "  [ERROR] Invalid input. Please enter a whole number.");
            }
        }
    }

    /**
     * Prompts the user for a decimal value with full error handling.
     *
     * Behavior:
     *   - Displays the prompt string
     *   - Reads input and attempts to parse as double
     *   - If parsing fails (NumberFormatException), displays error
     *     and re-prompts — loop continues until valid double entered
     *
     * @param prompt The prompt message to display
     * @return A valid double entered by the administrator
     */
    private static double getDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println(
                    "  [ERROR] Invalid input. Please enter a number (e.g., 85.5).");
            }
        }
    }
}
