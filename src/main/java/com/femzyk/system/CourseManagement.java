package com.femzyk.system;

import java.util.ArrayList;
import java.util.HashMap;

public class CourseManagement {

    // =========================================================================
    // PRIVATE STATIC VARIABLES
    // =========================================================================
    // These belong to the CourseManagement CLASS — not to any instance.
    // Private: external classes cannot access them directly.
    // Static:  persists across all method calls; system-wide state.

    /**
     * Master list of all Course objects registered in the system.
     *
     * WHY STATIC: The course catalog belongs to the entire system,
     * not to any individual object. One list, shared everywhere.
     *
     * WHY PRIVATE: External code must use addCourse(), findCourseByCode(),
     * etc., to interact with this list in a controlled, validated way.
     */
    private static ArrayList<Course> courses = new ArrayList<>();

    /**
     * Master list of all registered Student objects.
     *
     * WHY STATIC: The student registry is system-wide — one list,
     * accessible from any CourseManagement method.
     *
     * WHY PRIVATE: Controlled access prevents accidental removal or
     * corruption of the student registry.
     */
    private static ArrayList<Student> students = new ArrayList<>();

    /**
     * System-level grade registry.
     *
     * Outer HashMap: Student → inner map
     * Inner HashMap: Course  → numeric grade
     *
     * This provides O(1) average-time grade lookup at the system level,
     * independent of the Student object's internal grade map.
     *
     * Note: This is maintained in parallel with Student.grades.
     * Both are updated together in assignGrade() for consistency.
     *
     * WHY STATIC + PRIVATE: One grade registry for the system;
     * modifications only through assignGrade() method.
     */
    private static HashMap<Student, HashMap<Course, Double>> studentGrades
            = new HashMap<>();

    // =========================================================================
    // PRIVATE CONSTRUCTOR
    // =========================================================================

    /**
     * Private constructor — CourseManagement is not meant to be instantiated.
     * All functionality is accessed through static methods on the class itself.
     */
    private CourseManagement() {
        // Utility/controller class — static access only
    }

    // =========================================================================
    // STATIC METHODS — COURSE MANAGEMENT
    // =========================================================================

    /**
     * Creates a new Course and adds it to the master course catalog.
     *
     * Validation Checks:
     *   1. Course code must not be null or empty
     *   2. Course name must not be null or empty
     *   3. maxCapacity must be greater than zero
     *   4. Course code must not already exist (no duplicates)
     *
     * On success: Course object created, added to courses list, event logged.
     * On failure: Descriptive error message shown, no course added.
     *
     * @param courseCode  Unique identifier for the course (e.g., "CS101")
     * @param courseName  Descriptive name (e.g., "Introduction to Programming")
     * @param maxCapacity Maximum student enrollment (must be > 0)
     */
    public static void addCourse(String courseCode,
                                 String courseName,
                                 int maxCapacity) {
        // Input validation
        if (courseCode == null || courseCode.trim().isEmpty()) {
            System.out.println("  [ERROR] Course code cannot be empty.");
            return;
        }
        if (courseName == null || courseName.trim().isEmpty()) {
            System.out.println("  [ERROR] Course name cannot be empty.");
            return;
        }
        if (maxCapacity <= 0) {
            System.out.println("  [ERROR] Maximum capacity must be greater than 0.");
            return;
        }

        // Check for duplicate course code (case-insensitive)
        if (findCourseByCode(courseCode) != null) {
            System.out.println("  [ERROR] Course code '" + courseCode.toUpperCase()
                    + "' already exists in the system.");
            return;
        }

        // Create and register the new course
        Course newCourse = new Course(courseCode, courseName, maxCapacity);
        courses.add(newCourse);

        System.out.println("  [SUCCESS] Course '" + courseName
                + "' (" + courseCode.toUpperCase() + ") added. Capacity: "
                + maxCapacity + " students.");
        SystemLogger.logEvent("ADD_COURSE",
                courseCode.toUpperCase() + " | " + courseName
                + " | Capacity: " + maxCapacity);
    }

    /**
     * Removes a course from the system by its course code.
     *
     * Validation Checks:
     *   1. Course must exist in the system
     *   2. Course must have zero enrolled students (cannot remove active course)
     *
     * This safety rule prevents orphaned enrollment records — a critical
     * data integrity requirement in real university systems.
     *
     * @param courseCode The code of the course to remove
     */
    public static void removeCourse(String courseCode) {
        Course target = findCourseByCode(courseCode);

        if (target == null) {
            System.out.println("  [ERROR] Course '" + courseCode + "' not found.");
            return;
        }
        if (target.getCurrentEnrollment() > 0) {
            System.out.println("  [ERROR] Cannot remove '" + target.getCourseName()
                    + "' — " + target.getCurrentEnrollment()
                    + " student(s) are currently enrolled.");
            return;
        }

        courses.remove(target);
        System.out.println("  [SUCCESS] Course '" + target.getCourseName()
                + "' removed from the system.");
        SystemLogger.logEvent("REMOVE_COURSE", courseCode.toUpperCase()
                + " | " + target.getCourseName());
    }

    // =========================================================================
    // STATIC METHODS — STUDENT MANAGEMENT
    // =========================================================================

    /**
     * Registers a new student in the system.
     *
     * Validation Checks:
     *   1. Name must not be null or empty
     *   2. ID must not be null or empty
     *   3. Student ID must be unique (no duplicate registrations)
     *
     * On success: Student object created, added to students list,
     *             initialized in studentGrades registry, event logged.
     *
     * @param name The student's full name
     * @param id   The unique student identifier
     * @return The newly created Student object, or null if registration failed
     */
    public static Student registerStudent(String name, String id) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("  [ERROR] Student name cannot be empty.");
            return null;
        }
        if (id == null || id.trim().isEmpty()) {
            System.out.println("  [ERROR] Student ID cannot be empty.");
            return null;
        }
        if (findStudentById(id) != null) {
            System.out.println("  [ERROR] Student ID '" + id
                    + "' is already registered in the system.");
            return null;
        }

        Student newStudent = new Student(name, id);
        students.add(newStudent);
        studentGrades.put(newStudent, new HashMap<>()); // Initialize grade map

        System.out.println("  [SUCCESS] Student '" + name
                + "' (ID: " + id + ") registered successfully.");
        SystemLogger.logEvent("REGISTER",
                "New student: " + name + " | ID: " + id);

        return newStudent;
    }

    // =========================================================================
    // STATIC METHODS — ENROLLMENT MANAGEMENT
    // =========================================================================

    /**
     * Enrolls a student in a specified course.
     *
     * Validation Checks (in order):
     *   1. Student object must not be null
     *   2. Course object must not be null
     *   3. Course must not be at maximum capacity
     *   4. Student must not already be enrolled (checked in Student class)
     *
     * Delegation:
     *   Actual enrollment logic is delegated to student.enrollInCourse(course),
     *   which handles the Student-side state changes and calls
     *   course.incrementEnrollment() for Course-side state changes.
     *
     *   CourseManagement's role here is COORDINATION and VALIDATION,
     *   not direct state manipulation — correct separation of concerns.
     *
     * @param student The Student to enroll
     * @param course  The Course to enroll the student in
     */
    public static void enrollStudent(Student student, Course course) {
        if (student == null) {
            System.out.println("  [ERROR] Student reference is null.");
            return;
        }
        if (course == null) {
            System.out.println("  [ERROR] Course reference is null.");
            return;
        }
        if (course.isFull()) {
            System.out.println("  [ERROR] '" + course.getCourseName()
                    + "' is at maximum capacity (" + course.getMaxCapacity()
                    + " students). Enrollment not permitted.");
            System.out.println("          Available slots: 0. Please contact the registrar.");
            return;
        }

        // Ensure student is tracked in studentGrades registry
        studentGrades.putIfAbsent(student, new HashMap<>());

        // Ensure student is in the master students list
        if (!students.contains(student)) {
            students.add(student);
        }

        // Delegate to Student instance method for enrollment
        student.enrollInCourse(course);
    }

    /**
     * Withdraws a student from a specified course.
     *
     * Delegates to student.withdrawFromCourse(course) for Student-side
     * state changes, then removes the grade entry from the
     * CourseManagement-level studentGrades registry.
     *
     * @param student The Student to withdraw
     * @param course  The Course to withdraw the student from
     */
    public static void withdrawStudent(Student student, Course course) {
        if (student == null || course == null) {
            System.out.println("  [ERROR] Student or course reference is null.");
            return;
        }

        // Delegate to Student instance method
        student.withdrawFromCourse(course);

        // Update CourseManagement-level grade registry
        if (studentGrades.containsKey(student)) {
            studentGrades.get(student).remove(course);
        }
    }

    // =========================================================================
    // STATIC METHODS — GRADE MANAGEMENT
    // =========================================================================

    /**
     * Assigns a numeric grade to a student for a specific course.
     *
     * Validation Checks:
     *   1. Student must not be null
     *   2. Course must not be null
     *   3. Student must be enrolled in the course
     *   4. Grade must be in range 0.0 - 100.0
     *
     * Updates both:
     *   - The Student object's internal grades map (via student.assignGrade())
     *   - The CourseManagement studentGrades registry
     *
     * This dual-update maintains consistency between both storage locations,
     * enabling fast lookup from either the student level or system level.
     *
     * @param student The student receiving the grade
     * @param course  The course for which the grade is assigned
     * @param grade   Numeric grade value (0.0 - 100.0)
     */
    public static void assignGrade(Student student, Course course, double grade) {
        if (student == null) {
            System.out.println("  [ERROR] Student reference is null.");
            return;
        }
        if (course == null) {
            System.out.println("  [ERROR] Course reference is null.");
            return;
        }
        if (!student.getEnrolledCourses().contains(course)) {
            System.out.println("  [ERROR] " + student.getName()
                    + " is not enrolled in '" + course.getCourseName()
                    + "'. Cannot assign grade.");
            return;
        }
        if (grade < 0.0 || grade > 100.0) {
            System.out.println("  [ERROR] Grade must be between 0.0 and 100.0. "
                    + "Received: " + grade);
            return;
        }

        // Delegate grade assignment to Student instance method
        student.assignGrade(course, grade);

        // Sync to CourseManagement-level registry
        studentGrades.putIfAbsent(student, new HashMap<>());
        studentGrades.get(student).put(course, grade);
    }

    /**
     * Calculates and displays the overall average numeric grade for a student
     * across all courses that have grades assigned.
     *
     * Algorithm:
     *   Sum of all assigned grades / number of graded courses
     *
     * Also retrieves and displays the GPA on the 4.0 scale.
     * Ungraded enrolled courses are NOT included in the calculation.
     *
     * Displays:
     *   - Numeric average (e.g., 89.75%)
     *   - Letter grade (e.g., "B+")
     *   - GPA on 4.0 scale (e.g., 3.3)
     *   - Academic standing (e.g., "Good Standing", "Dean's List")
     *
     * @param student The student to calculate the overall grade for
     * @return The overall numeric average, or -1.0 if no grades are found
     */
    public static double calculateOverallGrade(Student student) {
        if (student == null) {
            System.out.println("  [ERROR] Student reference is null.");
            return -1.0;
        }

        HashMap<Course, Double> gradeMap = studentGrades.get(student);

        if (gradeMap == null || gradeMap.isEmpty()) {
            System.out.println("  [INFO] No grades have been assigned to "
                    + student.getName() + " yet.");
            return -1.0;
        }

        double totalGrade = 0.0;
        int    count      = 0;

        for (double g : gradeMap.values()) {
            totalGrade += g;
            count++;
        }

        double average = totalGrade / count;
        double gpa     = student.calculateGPA();

        // Determine letter grade
        GradeRecord tempRecord = new GradeRecord(
                student.getName(), student.getId(), "CALC", "CALC", average);
        String letterGrade     = tempRecord.getLetterGrade();

        // Determine academic standing
        String standing;
        if (gpa >= 3.9)      standing = "SUMMA CUM LAUDE (Dean's List)";
        else if (gpa >= 3.7) standing = "MAGNA CUM LAUDE (Dean's List)";
        else if (gpa >= 3.5) standing = "CUM LAUDE";
        else if (gpa >= 2.0) standing = "Good Standing";
        else if (gpa >= 1.0) standing = "Academic Probation";
        else                 standing = "Academic Suspension Risk";

        System.out.println("\n  ┌─────────────────────────────────────────┐");
        System.out.printf("  │  GRADE REPORT: %-25s  │%n",
                student.getName());
        System.out.println("  ├─────────────────────────────────────────┤");
        System.out.printf("  │  Numeric Average : %-6.2f%%               │%n", average);
        System.out.printf("  │  Letter Grade    : %-25s  │%n", letterGrade);
        System.out.printf("  │  GPA (4.0 Scale) : %-6.2f               │%n", gpa);
        System.out.printf("  │  Academic Standing: %-20s  │%n", standing);
        System.out.printf("  │  Graded Courses  : %-3d                   │%n", count);
        System.out.println("  └─────────────────────────────────────────┘");

        return average;
    }

    // =========================================================================
    // STATIC METHODS — DISPLAY / REPORTING
    // =========================================================================

    /**
     * Displays the complete course catalog in a formatted table.
     * Shows course code, name, enrollment status, capacity, and
     * available slots for each course in the system.
     */
    public static void displayAllCourses() {
        System.out.println("\n╔══════════════════════════════════════════════════════════╗");
        System.out.println("║                    COURSE CATALOG                        ║");
        System.out.println("╠══════════════════════════════════════════════════════════╣");

        if (courses.isEmpty()) {
            System.out.println("║  No courses have been added to the system yet.           ║");
            System.out.println("╚══════════════════════════════════════════════════════════╝");
            return;
        }

        System.out.printf("║  %-8s %-28s %8s %8s %6s  ║%n",
                "CODE", "COURSE NAME", "ENROLLED", "CAPACITY", "AVAIL");
        System.out.println("╠══════════════════════════════════════════════════════════╣");

        for (Course c : courses) {
            System.out.printf("║  %-8s %-28s %8d %8d %6d  ║%n",
                    c.getCourseCode(), c.getCourseName(),
                    c.getCurrentEnrollment(), c.getMaxCapacity(),
                    c.getAvailableSlots());
        }

        System.out.println("╠══════════════════════════════════════════════════════════╣");
        System.out.printf("║  Total Courses: %-3d  |  System-Wide Total Enrollments: %-4d ║%n",
                courses.size(), Course.getTotalEnrolledStudents());
        System.out.println("╚══════════════════════════════════════════════════════════╝\n");
    }

    /**
     * Displays the complete student registry in a formatted table.
     * Shows student ID, name, number of enrolled courses, and GPA.
     */
    public static void displayAllStudents() {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║                 STUDENT REGISTRY                 ║");
        System.out.println("╠══════════════════════════════════════════════════╣");

        if (students.isEmpty()) {
            System.out.println("║  No students have been registered yet.           ║");
            System.out.println("╚══════════════════════════════════════════════════╝");
            return;
        }

        System.out.printf("║  %-10s %-20s %-8s %-6s  ║%n",
                "ID", "NAME", "COURSES", "GPA");
        System.out.println("╠══════════════════════════════════════════════════╣");

        for (Student s : students) {
            double gpa    = s.calculateGPA();
            String gpaStr = (gpa >= 0) ? String.format("%.2f", gpa) : "N/A";
            System.out.printf("║  %-10s %-20s %-8d %-6s  ║%n",
                    s.getId(), s.getName(), s.getEnrollmentCount(), gpaStr);
        }

        System.out.println("╠══════════════════════════════════════════════════╣");
        System.out.printf("║  Total Registered Students: %-3d                  ║%n",
                students.size());
        System.out.println("╚══════════════════════════════════════════════════╝\n");
    }

    /**
     * Displays the grade transcript for a specific student.
     * Shows each enrolled course, current grade, letter grade, and GPA points.
     *
     * @param student The student whose transcript should be displayed
     */
    public static void displayStudentTranscript(Student student) {
        if (student == null) {
            System.out.println("  [ERROR] Student reference is null.");
            return;
        }

        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.printf("║  TRANSCRIPT: %-38s ║%n", student.getName());
        System.out.printf("║  Student ID: %-38s ║%n", student.getId());
        System.out.println("╠══════════════════════════════════════════════════════╣");

        ArrayList<Course> enrolled = student.getEnrolledCourses();

        if (enrolled.isEmpty()) {
            System.out.println("║  Not enrolled in any courses.                        ║");
            System.out.println("╚══════════════════════════════════════════════════════╝");
            return;
        }

        System.out.printf("║  %-8s %-24s %-7s %-6s %-4s  ║%n",
                "CODE", "COURSE NAME", "GRADE", "LETTER", "GPA");
        System.out.println("╠══════════════════════════════════════════════════════╣");

        for (Course c : enrolled) {
            double grade = student.getGrade(c);
            if (grade >= 0) {
                GradeRecord temp = new GradeRecord(
                        student.getName(), student.getId(),
                        c.getCourseCode(), c.getCourseName(), grade);
                System.out.printf("║  %-8s %-24s %-7.2f %-6s %-4.1f  ║%n",
                        c.getCourseCode(), c.getCourseName(),
                        grade, temp.getLetterGrade(), temp.getGpaPoints());
            } else {
                System.out.printf("║  %-8s %-24s %-7s %-6s %-4s  ║%n",
                        c.getCourseCode(), c.getCourseName(),
                        "N/A", "N/A", "N/A");
            }
        }

        System.out.println("╠══════════════════════════════════════════════════════╣");
        double avg = student.calculateNumericAverage();
        double gpa = student.calculateGPA();
        System.out.printf("║  Average: %-6.2f  |  GPA: %-6.2f                     ║%n",
                (avg >= 0 ? avg : 0.0), (gpa >= 0 ? gpa : 0.0));
        System.out.println("╚══════════════════════════════════════════════════════╝\n");
    }

    /**
     * Displays the complete grade history (audit trail) for a student.
     * Shows every grade that was ever assigned, including updates.
     *
     * @param student The student whose grade history should be displayed
     */
    public static void displayGradeHistory(Student student) {
        if (student == null) {
            System.out.println("  [ERROR] Student reference is null.");
            return;
        }

        ArrayList<GradeRecord> history = student.getGradeHistory();

        System.out.println("\n╔══════════════════════════════════════════════════════════╗");
        System.out.printf("║  GRADE HISTORY: %-42s║%n",
                student.getName() + " (" + student.getId() + ")");
        System.out.println("╠══════════════════════════════════════════════════════════╣");

        if (history.isEmpty()) {
            System.out.println("║  No grade history found for this student.                ║");
        } else {
            for (GradeRecord record : history) {
                System.out.println("║  " + record);
            }
        }
        System.out.println("╚══════════════════════════════════════════════════════════╝\n");
    }

    // =========================================================================
    // STATIC UTILITY METHODS — LOOKUP
    // =========================================================================

    /**
     * Searches the course catalog for a course matching the given code.
     * Case-insensitive comparison ensures "cs101", "CS101", and "Cs101"
     * all find the same course.
     *
     * @param courseCode The course code to search for
     * @return The matching Course object, or null if not found
     */
    public static Course findCourseByCode(String courseCode) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            return null;
        }
        for (Course c : courses) {
            if (c.getCourseCode().equalsIgnoreCase(courseCode.trim())) {
                return c;
            }
        }
        return null;
    }

    /**
     * Searches the student registry for a student matching the given ID.
     * Case-insensitive comparison for flexible lookup.
     *
     * @param studentId The student ID to search for
     * @return The matching Student object, or null if not found
     */
    public static Student findStudentById(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return null;
        }
        for (Student s : students) {
            if (s.getId().equalsIgnoreCase(studentId.trim())) {
                return s;
            }
        }
        return null;
    }

    /**
     * Returns the master course list.
     * @return ArrayList of all Course objects in the system
     */
    public static ArrayList<Course> getCourses() {
        return courses;
    }

    /**
     * Returns the master student list.
     * @return ArrayList of all Student objects in the system
     */
    public static ArrayList<Student> getStudents() {
        return students;
    }

    /**
     * Displays comprehensive system-wide statistics.
     * Intended for the System Statistics menu option.
     */
    public static void displaySystemStatistics() {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║              SYSTEM STATISTICS                   ║");
        System.out.println("╠══════════════════════════════════════════════════╣");
        System.out.printf("║  Total Courses Registered   : %-18d║%n",
                courses.size());
        System.out.printf("║  Total Students Registered  : %-18d║%n",
                students.size());
        System.out.printf("║  Total System Enrollments   : %-18d║%n",
                Course.getTotalEnrolledStudents());
        System.out.printf("║  Total System Log Events    : %-18d║%n",
                SystemLogger.getTotalEvents());

        // Count students on Dean's List (GPA >= 3.7)
        int deansListCount = 0;
        for (Student s : students) {
            if (s.calculateGPA() >= 3.7) deansListCount++;
        }
        System.out.printf("║  Students on Dean's List    : %-18d║%n",
                deansListCount);

        // Find most enrolled course
        Course topCourse = null;
        for (Course c : courses) {
            if (topCourse == null
                    || c.getCurrentEnrollment() > topCourse.getCurrentEnrollment()) {
                topCourse = c;
            }
        }
        if (topCourse != null) {
            System.out.printf("║  Most Enrolled Course       : %-18s║%n",
                    topCourse.getCourseCode());
        }

        System.out.println("╚══════════════════════════════════════════════════╝\n");
    }
}
