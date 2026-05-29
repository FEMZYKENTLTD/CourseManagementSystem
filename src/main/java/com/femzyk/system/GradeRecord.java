package com.femzyk.system;

public class GradeRecord {

    // =========================================================================
    // PRIVATE FINAL INSTANCE VARIABLES
    // =========================================================================
    // All fields are final — this object is immutable after construction.
    // Immutability prevents accidental modification of historical records.

    /** The full name of the student receiving this grade */
    private final String studentName;

    /** The unique ID of the student receiving this grade */
    private final String studentId;

    /** The code of the course for which this grade was assigned */
    private final String courseCode;

    /** The full name of the course for which this grade was assigned */
    private final String courseName;

    /**
     * The numeric grade value assigned.
     * Valid range: 0.0 (minimum) to 100.0 (maximum).
     */
    private final double grade;

    /**
     * Human-readable timestamp of when this grade was recorded.
     * Format: "Entry #N" (sequential, for simplicity without java.time import).
     * In production: would use LocalDateTime.now().toString()
     */
    private final String timestamp;

    /** Sequence counter for generating readable timestamps */
    private static int recordCounter = 0;

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * Constructs an immutable GradeRecord capturing all details of
     * a single grade assignment event.
     *
     * The timestamp is automatically generated as a sequential entry
     * number to maintain record ordering without requiring external
     * date/time libraries.
     *
     * @param studentName The full name of the student
     * @param studentId   The unique student identifier
     * @param courseCode  The course code (e.g., "CS101")
     * @param courseName  The full course name
     * @param grade       The numeric grade (0.0 - 100.0)
     */
    public GradeRecord(String studentName, String studentId,
                       String courseCode, String courseName, double grade) {
        this.studentName = studentName;
        this.studentId   = studentId;
        this.courseCode  = courseCode;
        this.courseName  = courseName;
        this.grade       = grade;
        recordCounter++;
        this.timestamp   = "Entry #" + recordCounter;
    }

    // =========================================================================
    // GETTER METHODS (Read-Only — No Setters by Design)
    // =========================================================================

    /**
     * Returns the student's name associated with this grade record.
     * @return Student full name
     */
    public String getStudentName() { return studentName; }

    /**
     * Returns the student's ID associated with this grade record.
     * @return Student ID string
     */
    public String getStudentId() { return studentId; }

    /**
     * Returns the course code associated with this grade record.
     * @return Course code string (e.g., "CS101")
     */
    public String getCourseCode() { return courseCode; }

    /**
     * Returns the course name associated with this grade record.
     * @return Course full name
     */
    public String getCourseName() { return courseName; }

    /**
     * Returns the numeric grade stored in this record.
     * @return Numeric grade (0.0 - 100.0)
     */
    public double getGrade() { return grade; }

    /**
     * Returns the timestamp of when this grade was recorded.
     * @return Timestamp string
     */
    public String getTimestamp() { return timestamp; }

    // =========================================================================
    // COMPUTED METHODS
    // =========================================================================

    /**
     * Converts the numeric grade to a letter grade using a full
     * A+/A/A-/B+/B/B-/C+/C/C-/D+/D/D-/F scale.
     *
     * This extended scale matches the grading conventions used at
     * Harvard, Stanford, MIT, Oxford, and most accredited universities
     * worldwide.
     *
     * @return Letter grade string (e.g., "A+", "B-", "F")
     */
    public String getLetterGrade() {
        if (grade >= 97) return "A+";
        else if (grade >= 93) return "A";
        else if (grade >= 90) return "A-";
        else if (grade >= 87) return "B+";
        else if (grade >= 83) return "B";
        else if (grade >= 80) return "B-";
        else if (grade >= 77) return "C+";
        else if (grade >= 73) return "C";
        else if (grade >= 70) return "C-";
        else if (grade >= 67) return "D+";
        else if (grade >= 63) return "D";
        else if (grade >= 60) return "D-";
        else return "F";
    }

    /**
     * Converts the numeric grade to a GPA point value on the 4.0 scale.
     * This matches the scale used at most North American universities.
     *
     * @return GPA value (0.0 - 4.0)
     */
    public double getGpaPoints() {
        if (grade >= 93) return 4.0;
        else if (grade >= 90) return 3.7;
        else if (grade >= 87) return 3.3;
        else if (grade >= 83) return 3.0;
        else if (grade >= 80) return 2.7;
        else if (grade >= 77) return 2.3;
        else if (grade >= 73) return 2.0;
        else if (grade >= 70) return 1.7;
        else if (grade >= 67) return 1.3;
        else if (grade >= 63) return 1.0;
        else if (grade >= 60) return 0.7;
        else return 0.0;
    }

    // =========================================================================
    // DISPLAY / UTILITY
    // =========================================================================

    /**
     * Returns a formatted string representation of this GradeRecord.
     * Used for display in grade reports and audit trail views.
     *
     * @return Formatted grade record string
     */
    @Override
    public String toString() {
        return String.format("[%s] %s (%s) | Course: %s | Grade: %.2f (%s) | GPA: %.1f",
                timestamp, studentName, studentId, courseName,
                grade, getLetterGrade(), getGpaPoints());
    }
}
