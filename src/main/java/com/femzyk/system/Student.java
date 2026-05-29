package com.femzyk.system;

import java.util.ArrayList;
import java.util.HashMap;

public class Student {

    // =========================================================================
    // PRIVATE INSTANCE VARIABLES
    // =========================================================================
    // All fields are private — core encapsulation principle.
    // External classes CANNOT access these directly.
    // All access is through public getter and setter methods below.

    /**
     * The student's full legal name.
     * Private: prevents direct modification without validation.
     */
    private String name;

    /**
     * The student's unique identification number.
     * Private: prevents tampering with identity data.
     * Example format: "STU001", "U123456"
     */
    private String id;

    /**
     * The list of Course objects this student is currently enrolled in.
     * Uses ArrayList for dynamic resizing as enrollments change.
     * Private: enrollment changes must go through enrollInCourse() method.
     */
    private ArrayList<Course> enrolledCourses;

    /**
     * Maps each Course to the student's CURRENT grade for that course.
     *
     * Key:   Course object reference
     * Value: Numeric grade (0.0 - 100.0)
     *
     * Note: This stores only the most recent grade. Full history
     * is preserved in gradeHistory below.
     */
    private HashMap<Course, Double> grades;

    /**
     * Complete chronological history of every grade ever assigned
     * to this student. Each entry is an immutable GradeRecord.
     *
     * This is the key improvement over standard university systems:
     * grade updates do NOT erase the previous grade — both are kept.
     * Administrators can review when a grade was changed and to what.
     */
    private ArrayList<GradeRecord> gradeHistory;

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * Constructs a fully initialized Student object.
     *
     * All collections are initialized as empty — a student begins with
     * no enrollments and no grades, which accurately represents a new
     * student registration event.
     *
     * Validation: name and id must be non-null and non-empty.
     * If validation fails, a descriptive error is shown and the
     * field retains a safe default value.
     *
     * @param name The student's full name (must not be null or empty)
     * @param id   The student's unique ID (must not be null or empty)
     */
    public Student(String name, String id) {
        // Validate name — use "Unknown" if invalid to prevent null state
        this.name = (name != null && !name.trim().isEmpty())
                ? name.trim() : "Unknown";

        // Validate ID — use "NOID" if invalid to prevent null state
        this.id = (id != null && !id.trim().isEmpty())
                ? id.trim() : "NOID";

        // Initialize empty collections
        this.enrolledCourses = new ArrayList<>();
        this.grades          = new HashMap<>();
        this.gradeHistory    = new ArrayList<>();
    }

    // =========================================================================
    // GETTER METHODS
    // =========================================================================
    // Public read access to private data — controlled and safe.

    /**
     * Returns the student's full name.
     *
     * @return Student's name as a String
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the student's unique ID.
     *
     * @return Student's ID as a String
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the list of courses the student is currently enrolled in.
     *
     * NOTE: Returns the actual list reference. In production enterprise
     * systems, this would return Collections.unmodifiableList(enrolledCourses)
     * to prevent external modification. For clarity in this course context,
     * the direct reference is returned.
     *
     * @return ArrayList of Course objects the student is enrolled in
     */
    public ArrayList<Course> getEnrolledCourses() {
        return enrolledCourses;
    }

    /**
     * Returns the grades map containing the student's most recent
     * grade for each enrolled course.
     *
     * @return HashMap mapping Course to numeric grade
     */
    public HashMap<Course, Double> getGrades() {
        return grades;
    }

    /**
     * Retrieves the most recent grade for a specific course.
     *
     * Returns -1.0 as a sentinel value if no grade has been assigned.
     * The caller should check for -1.0 and display "Not graded" accordingly.
     *
     * @param course The Course object to retrieve the grade for
     * @return The numeric grade (0.0-100.0), or -1.0 if no grade assigned
     */
    public double getGrade(Course course) {
        return grades.getOrDefault(course, -1.0);
    }

    /**
     * Returns the complete, chronological grade history for this student.
     * Each entry is an immutable GradeRecord showing course, grade,
     * letter grade, GPA points, and when it was recorded.
     *
     * @return ArrayList of GradeRecord objects (all historical entries)
     */
    public ArrayList<GradeRecord> getGradeHistory() {
        return gradeHistory;
    }

    // =========================================================================
    // SETTER METHODS
    // =========================================================================
    // Controlled write access — validation prevents invalid data entry.

    /**
     * Updates the student's name after validation.
     *
     * Validation Rules:
     *   - Must not be null
     *   - Must not be empty or whitespace-only
     *   - Leading/trailing whitespace is trimmed automatically
     *
     * If validation fails, the name remains unchanged and an error
     * message is displayed to the administrator.
     *
     * @param name The new name to assign to this student
     */
    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name.trim();
        } else {
            System.out.println(
                "  [ERROR] Name cannot be null or empty. Name not updated.");
        }
    }

    /**
     * Updates the student's ID after validation.
     *
     * Validation Rules:
     *   - Must not be null
     *   - Must not be empty or whitespace-only
     *
     * Note: Duplicate ID checking is done at the CourseManagement level,
     * not here, because this class does not have access to the full
     * student registry. Single Responsibility Principle.
     *
     * @param id The new ID to assign to this student
     */
    public void setId(String id) {
        if (id != null && !id.trim().isEmpty()) {
            this.id = id.trim();
        } else {
            System.out.println(
                "  [ERROR] ID cannot be null or empty. ID not updated.");
        }
    }

    // =========================================================================
    // INSTANCE METHODS — ENROLLMENT BEHAVIOR
    // =========================================================================

    /**
     * Enrolls this student in the specified course.
     *
     * Business Rules Enforced:
     *   1. The course must not already be in the student's enrolled list
     *      (prevents duplicate enrollment)
     *   2. The course object must not be null
     *
     * Side Effects:
     *   - Adds the course to enrolledCourses
     *   - Calls course.incrementEnrollment() to update course counters
     *   - Logs the event to SystemLogger
     *
     * Precondition: Capacity check must be performed by caller
     *               (CourseManagement.enrollStudent) before calling this.
     *
     * @param course The Course object to enroll the student in
     */
    public void enrollInCourse(Course course) {
        if (course == null) {
            System.out.println("  [ERROR] Cannot enroll in a null course.");
            return;
        }
        if (enrolledCourses.contains(course)) {
            System.out.println("  [WARNING] " + name + " is already enrolled in '"
                    + course.getCourseName() + "'. No duplicate enrollment created.");
            return;
        }

        enrolledCourses.add(course);
        course.incrementEnrollment();

        System.out.println("  [SUCCESS] " + name + " enrolled in '"
                + course.getCourseName() + "' (" + course.getCourseCode() + ").");
        SystemLogger.logEvent("ENROLL",
                name + " (" + id + ") enrolled in " + course.getCourseCode());
    }

    /**
     * Withdraws this student from the specified course.
     *
     * Business Rules Enforced:
     *   1. Student must actually be enrolled in the course
     *   2. After withdrawal, grade for that course is removed from
     *      current grades map (grade history is preserved — immutable)
     *
     * Side Effects:
     *   - Removes course from enrolledCourses
     *   - Removes grade from grades map (history preserved in gradeHistory)
     *   - Calls course.decrementEnrollment()
     *   - Logs the event to SystemLogger
     *
     * @param course The Course object to withdraw the student from
     */
    public void withdrawFromCourse(Course course) {
        if (course == null) {
            System.out.println("  [ERROR] Cannot withdraw from a null course.");
            return;
        }
        if (!enrolledCourses.contains(course)) {
            System.out.println("  [WARNING] " + name + " is not enrolled in '"
                    + course.getCourseName() + "'. Cannot withdraw.");
            return;
        }

        enrolledCourses.remove(course);
        grades.remove(course); // Remove current grade; gradeHistory entry stays
        course.decrementEnrollment();

        System.out.println("  [SUCCESS] " + name + " withdrawn from '"
                + course.getCourseName() + "'.");
        SystemLogger.logEvent("WITHDRAW",
                name + " (" + id + ") withdrew from " + course.getCourseCode());
    }

    // =========================================================================
    // INSTANCE METHODS — GRADE BEHAVIOR
    // =========================================================================

    /**
     * Assigns a numeric grade to this student for the specified course.
     *
     * Business Rules Enforced:
     *   1. Student must be enrolled in the course
     *   2. Grade must be within valid range (0.0 - 100.0)
     *   3. If a previous grade exists, it is overwritten in the current
     *      grades map, but the old grade is PRESERVED in gradeHistory
     *
     * Side Effects:
     *   - Updates grades map (current grade)
     *   - Creates and stores a new GradeRecord in gradeHistory
     *   - Logs the event to SystemLogger
     *
     * @param course The course for which to assign the grade
     * @param grade  The numeric grade (0.0 - 100.0)
     */
    public void assignGrade(Course course, double grade) {
        if (course == null) {
            System.out.println("  [ERROR] Course cannot be null.");
            return;
        }
        if (!enrolledCourses.contains(course)) {
            System.out.println("  [ERROR] " + name
                    + " is not enrolled in '" + course.getCourseName()
                    + "'. Grade cannot be assigned.");
            return;
        }
        if (grade < 0.0 || grade > 100.0) {
            System.out.println("  [ERROR] Grade " + grade
                    + " is out of valid range (0.0 - 100.0). Grade not assigned.");
            return;
        }

        // Update current grade
        grades.put(course, grade);

        // Create immutable history record — OLD grade is NOT deleted
        GradeRecord record = new GradeRecord(
                name, id,
                course.getCourseCode(),
                course.getCourseName(),
                grade);
        gradeHistory.add(record);

        System.out.printf("  [SUCCESS] Grade %.2f (%s) assigned to %s for '%s'.%n",
                grade, record.getLetterGrade(), name, course.getCourseName());
        SystemLogger.logEvent("GRADE",
                name + " (" + id + ") | " + course.getCourseCode()
                + " | " + grade + " (" + record.getLetterGrade() + ")");
    }

    // =========================================================================
    // COMPUTED METHODS
    // =========================================================================

    /**
     * Calculates this student's GPA on the 4.0 scale.
     *
     * Algorithm:
     *   Sum of GPA points for all graded courses / number of graded courses
     *
     * Only courses with assigned grades are included.
     * Enrolled-but-ungraded courses do not affect GPA calculation.
     *
     * @return GPA as a double (0.00 - 4.00), or -1.0 if no grades assigned
     */
    public double calculateGPA() {
        if (grades.isEmpty()) {
            return -1.0;
        }

        double totalGpaPoints = 0.0;
        int gradedCount       = 0;

        for (double numericGrade : grades.values()) {
            // Convert each numeric grade to GPA points using GradeRecord logic
            GradeRecord tempRecord = new GradeRecord(
                    name, id, "TEMP", "TEMP", numericGrade);
            totalGpaPoints += tempRecord.getGpaPoints();
            gradedCount++;
        }

        return (gradedCount > 0) ? (totalGpaPoints / gradedCount) : -1.0;
    }

    /**
     * Calculates the simple numeric average of all grades assigned.
     *
     * @return Average numeric grade (0.0-100.0), or -1.0 if no grades
     */
    public double calculateNumericAverage() {
        if (grades.isEmpty()) {
            return -1.0;
        }

        double total = 0.0;
        for (double g : grades.values()) {
            total += g;
        }
        return total / grades.size();
    }

    /**
     * Returns the number of courses this student is currently enrolled in.
     *
     * @return Count of enrolled courses
     */
    public int getEnrollmentCount() {
        return enrolledCourses.size();
    }

    /**
     * Returns a formatted string representation of this Student.
     * Used in listings and display tables.
     *
     * @return Formatted student summary string
     */
    @Override
    public String toString() {
        double gpa = calculateGPA();
        String gpaStr = (gpa >= 0) ? String.format("%.2f", gpa) : "N/A";
        return String.format("Student[ID: %-8s | Name: %-20s | Courses: %d | GPA: %s]",
                id, name, enrolledCourses.size(), gpaStr);
    }
}
