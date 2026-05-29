package com.femzyk.system;

public class Course {

    // =========================================================================
    // PRIVATE INSTANCE VARIABLES
    // =========================================================================
    // Each Course OBJECT has its own copy of these variables.

    /**
     * The unique course identifier.
     * Example: "CS101", "MATH201", "ENG110"
     *
     * No setter provided — course codes are permanent identifiers
     * that should not change after a course is created. This prevents
     * orphaned enrollment records that still reference the old code.
     */
    private String courseCode;

    /**
     * The descriptive name of the course.
     * Example: "Introduction to Programming", "Calculus I"
     *
     * Has a setter because course names can be corrected or updated.
     */
    private String courseName;

    /**
     * The maximum number of students allowed to enroll in this course.
     * Enforced by isFull() before any enrollment is permitted.
     *
     * Has a setter with validation to prevent reducing below current
     * enrollment count.
     */
    private int maxCapacity;

    /**
     * The number of students currently enrolled in THIS specific course.
     * Incremented by incrementEnrollment().
     * Decremented by decrementEnrollment() (withdrawal support).
     *
     * No setter — this value is managed exclusively through controlled
     * increment/decrement methods to prevent invalid states.
     */
    private int currentEnrollment;

    // =========================================================================
    // PRIVATE STATIC VARIABLE
    // =========================================================================

    /**
     * SYSTEM-WIDE total count of all student enrollments across ALL
     * Course instances in the system.
     *
     * WHY STATIC:
     *   This number belongs to the Course CLASS, not to any single
     *   Course object. When a student enrolls in CS101, this counter
     *   increments. When they also enroll in MATH201, it increments again.
     *   It is the grand total of every enrollment event in the system.
     *
     * WHY PRIVATE:
     *   External classes should not directly modify this counter.
     *   The only way it changes is through incrementEnrollment() and
     *   decrementEnrollment() — controlled, validated operations.
     *
     * Access: Course.getTotalEnrolledStudents() (public static getter)
     */
    private static int totalEnrolledStudents = 0;

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * Constructs a new Course with the given identification and settings.
     *
     * Validation:
     *   - maxCapacity is forced to minimum of 1 if zero or negative
     *     is provided, preventing a course from being created with
     *     no enrollment slots.
     *
     * currentEnrollment always starts at 0 — no students are enrolled
     * when a course is first created.
     *
     * @param courseCode  Unique identifier for the course (e.g., "CS101")
     * @param courseName  Full descriptive name (e.g., "Intro to Programming")
     * @param maxCapacity Maximum number of students permitted (must be > 0)
     */
    public Course(String courseCode, String courseName, int maxCapacity) {
        this.courseCode  = (courseCode != null && !courseCode.trim().isEmpty())
                           ? courseCode.trim().toUpperCase() : "UNKNOWN";
        this.courseName  = (courseName != null && !courseName.trim().isEmpty())
                           ? courseName.trim() : "Unnamed Course";
        this.maxCapacity = (maxCapacity > 0) ? maxCapacity : 1;
        this.currentEnrollment = 0;
    }

    // =========================================================================
    // GETTER METHODS
    // =========================================================================

    /**
     * Returns the unique course code.
     * @return Course code (e.g., "CS101")
     */
    public String getCourseCode() {
        return courseCode;
    }

    /**
     * Returns the full descriptive name of the course.
     * @return Course name string
     */
    public String getCourseName() {
        return courseName;
    }

    /**
     * Returns the maximum number of students allowed in this course.
     * @return Maximum capacity as an integer
     */
    public int getMaxCapacity() {
        return maxCapacity;
    }

    /**
     * Returns the number of students currently enrolled in this course.
     * @return Current enrollment count
     */
    public int getCurrentEnrollment() {
        return currentEnrollment;
    }

    /**
     * Returns the number of available slots remaining in this course.
     * Computed as maxCapacity minus currentEnrollment.
     *
     * @return Available enrollment slots (0 if course is full)
     */
    public int getAvailableSlots() {
        return maxCapacity - currentEnrollment;
    }

    // =========================================================================
    // SETTER METHODS
    // =========================================================================

    /**
     * Updates the course name with validation.
     * Allows correction of typographic errors in course names.
     *
     * @param courseName The new course name (must not be null or empty)
     */
    public void setCourseName(String courseName) {
        if (courseName != null && !courseName.trim().isEmpty()) {
            this.courseName = courseName.trim();
        } else {
            System.out.println(
                "  [ERROR] Course name cannot be null or empty. Name not updated.");
        }
    }

    /**
     * Updates the maximum enrollment capacity with validation.
     *
     * Validation Rule:
     *   New capacity must be >= currentEnrollment. You cannot set the
     *   capacity below the number of students already enrolled — that
     *   would create an invalid over-capacity state.
     *
     * @param maxCapacity The new maximum capacity (must be >= currentEnrollment)
     */
    public void setMaxCapacity(int maxCapacity) {
        if (maxCapacity >= currentEnrollment) {
            this.maxCapacity = maxCapacity;
            System.out.println("  [SUCCESS] Capacity for '" + courseName
                    + "' updated to " + maxCapacity + ".");
        } else {
            System.out.println("  [ERROR] New capacity (" + maxCapacity
                    + ") cannot be less than current enrollment (" + currentEnrollment
                    + "). Capacity not updated.");
        }
    }

    // =========================================================================
    // INSTANCE METHODS — ENROLLMENT MANAGEMENT
    // =========================================================================

    /**
     * Checks whether this course has reached its maximum capacity.
     *
     * This method is called by CourseManagement.enrollStudent() BEFORE
     * attempting any enrollment, serving as the capacity gatekeeper.
     *
     * @return true if currentEnrollment >= maxCapacity, false otherwise
     */
    public boolean isFull() {
        return currentEnrollment >= maxCapacity;
    }

    /**
     * Increments both the course-specific enrollment count and the
     * system-wide static total enrollment counter.
     *
     * WHY TWO COUNTERS?
     *   - currentEnrollment tells us how many students are in THIS course
     *   - totalEnrolledStudents tells us the system-wide total
     *   Both serve different reporting purposes.
     *
     * Called by Student.enrollInCourse() after successful enrollment.
     * Not called directly by external classes — controlled access.
     */
    public void incrementEnrollment() {
        currentEnrollment++;
        totalEnrolledStudents++; // Updates the shared static class-level counter
    }

    /**
     * Decrements both enrollment counters (for withdrawal support).
     *
     * Includes guard: enrollment cannot go below zero. If somehow
     * called when enrollment is already 0, it logs a warning instead
     * of creating a negative enrollment count (invalid state).
     *
     * Called by Student.withdrawFromCourse().
     */
    public void decrementEnrollment() {
        if (currentEnrollment > 0) {
            currentEnrollment--;
            if (totalEnrolledStudents > 0) {
                totalEnrolledStudents--;
            }
        } else {
            System.out.println(
                "  [WARNING] Cannot decrement — enrollment is already 0.");
        }
    }

    // =========================================================================
    // STATIC METHODS
    // =========================================================================

    /**
     * Returns the system-wide total number of student enrollments
     * across ALL Course instances.
     *
     * WHY STATIC:
     *   This method accesses a static variable (totalEnrolledStudents)
     *   and provides system-level information — not information specific
     *   to any one course. Therefore it belongs to the class, not an object.
     *
     * CALLING THIS METHOD:
     *   Correct:   Course.getTotalEnrolledStudents()
     *   Also works: cs101.getTotalEnrolledStudents() (not recommended)
     *
     * @return Total system-wide enrollment count
     */
    public static int getTotalEnrolledStudents() {
        return totalEnrolledStudents;
    }

    /**
     * Resets the static total enrollment counter to zero.
     * Intended ONLY for system reset or testing scenarios.
     * Logs the reset event before resetting.
     */
    public static void resetTotalEnrolledStudents() {
        SystemLogger.logEvent("SYSTEM",
                "Total enrollment counter reset from "
                + totalEnrolledStudents + " to 0.");
        totalEnrolledStudents = 0;
    }

    // =========================================================================
    // DISPLAY / UTILITY
    // =========================================================================

    /**
     * Returns a single-line formatted summary of this course.
     * Used in course catalog displays.
     *
     * @return Formatted course summary string
     */
    @Override
    public String toString() {
        return String.format(
                "Course[%-8s | %-32s | Enrolled: %2d/%2d | Slots: %2d]",
                courseCode, courseName,
                currentEnrollment, maxCapacity, getAvailableSlots());
    }
}
