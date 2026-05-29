# 🎓 University Course Enrollment & Grade Management System
### CS 1102-01 Programming 1 | Unit 7 | AY2026-T4

[![Made with Java](https://img.shields.io/badge/Language-Java_11+-007396?style=flat-square&logo=java&logoColor=white)](https://www.oracle.com/java/)
[![GUI Framework](https://img.shields.io/badge/GUI_Framework-Swing-blue?style=flat-square)](https://docs.oracle.com/javase/tutorial/uiswing/)
[![Platform](https://img.shields.io/badge/Platform-Windows_|_macOS_|_Linux-orange?style=flat-square)](https://www.oracle.com/java/)
[![Status](https://img.shields.io/badge/Status-Production_Ready-success?style=flat-square)](https://github.com/)
[![License](https://img.shields.io/badge/License-MIT-green?style=flat-square)](LICENSE)

---

## 📸 Screenshots

Pictures of the interface are available in the repository folders. See:
* 🖥️ **CLI screenshots:** Available inside the `CLI SCREENSHOTS` directory.
* 🎨 **GUI screenshots:** Available inside the `GUI SCREENSHOTS` directory, containing:
  * `first interface.png` — Main dashboard layout
  * `course catalog.png` — Catalog of registered courses
  * `student registry.png` — Active registered students table
  * `course enrolment and grading.png` — Double-click inline edits, enrollment and grading controls
  * `student transcript.png` — Academic transcript generation
  * `system log.png` — System log database operations audit
  * `notification for activities.png` — Confirmation popups and activity status indicators
  * `warning-notification for clearing of system l...` — Warning dialogues for destructive actions

---

## 👨‍💻 Project Information

| Attribute | Details |
| :--- | :--- |
| **Institution** | University of the People (UoPeople) |
| **Course** | CS 1102-01 Programming 1 |
| **Unit** | Unit 7 Term Project |
| **Author** | Olufemi Benua Keripe (*a.k.a FEMZYK*) |
| **Academic Term** | AY2026-T4 |

---

## 🎯 About The Project

The **Course Enrollment & Grade Management System** is an enterprise-grade desktop utility that manages academic course catalogs, student registries, course enrollments, grade distributions, and chronological system logs. 

This system demonstrates robust Object-Oriented Programming (OOP) architectures, high-cohesion module design, and defensive programming guards modeled after production Student Information Systems (SIS).

### Core Architectural Safeguards:
* 🔐 **Unique Identifier Locking:** Systemwide unique ID constraints prevent duplicate Student IDs or Course Codes before registration.
* 🗑️ **Course Deletion Active-Lock:** Prevents deletion of active courses if they have registered students.
* 🛑 **Enrollment Capacity Gatekeeper:** Hard cap controls block over-enrollment when a course's maximum capacity is reached.
* 📝 **Immutable Transaction Audit Trail:** Grading updates do not overwrite academic history. Every grading change is appended chronologically to an immutable ledger (`GradeRecord`).

---

## ✨ System Features

### 1. Course Operations (Full CRUD)
* **Create:** Register new courses with distinct course codes, descriptions, and student capacities.
* **Read:** Dynamic table rendering of course details, enrollment states, and remaining available slots.
* **Update:** Flexibly update course descriptions or expand capacities without resetting student registries.
* **Delete:** Safely remove a course—completely guarded to ensure zero orphaned student registries.

### 2. Student Management (Full CRUD)
* **Register:** Add students into the systemwide central registry with validation.
* **Read:** Display student IDs, names, active enrollment counts, and weighted GPAs in a real-time table.
* **Update:** Correct typographical errors in student names while maintaining active enrolled records.

### 3. Smart Course Enrollment
* **Enroll:** Instantly register students in available courses. Available courses dynamically display remaining seat counts in real-time.
* **Withdraw:** Safely withdraw a student from a course, dynamically freeing up a seat for others and clearing current grades while archiving transaction logs.

### 4. Robust Grade & GPA Management
* **Enrolled Course Filtering:** When selecting a student, the grading panel's course list dynamically filters to display **only the courses that student is actively enrolled in**, preventing grading errors.
* **Dual GPA and Score Analysis:** Computes simple averages and a weighted GPA on a standard North American **4.0 Scale** ($\text{A}^+, \text{A}, \text{A}^- \dots \text{F}$ breakdowns).
* **Academic Standings:** Dynamically computes and displays the student's academic standing:
  * $\ge 3.9 \implies$ **Summa Cum Laude (Dean's List)**
  * $\ge 3.7 \implies$ **Magna Cum Laude (Dean's List)**
  * $\ge 3.5 \implies$ **Cum Laude**
  * $\ge 2.0 \implies$ **Good Standing**
  * $< 2.0 \implies$ **Academic Probation**

### 5. Secure System Audit Trail
* Displays the complete sequential ledger of administrative logs (e.g. registration, grading actions, updating actions, and withdrawals) in an unmodifiable timeline.

---

## 🛠️ Tech Stack

* **Language Platform:** Java SE 11+
* **GUI Framework:** Java Swing
* **Build Tool:** Apache Maven 3.9+
* **Theme Styling:** Platform Native Look and Feel with Segmented Panels, custom Borders, GridBagLayouts, and Segoe UI fonts.

---

## 📁 Project Structure

```text
CourseManagementSystem/
│
├── 📁 .github/                      # GitHub workflow and pipeline files
├── 📁 CLI SCREENSHOTS/              # Documentation pictures for console interface
├── 📁 GUI SCREENSHOTS/              # Documentation pictures for desktop Swing interface
├── 📄 pom.xml                       # Maven project configuration (JVM settings & plugins)
├── 📄 README.md                     # This comprehensive file
│
└── 📁 src/
    └── main/
        └── java/
            └── com/
                └── femzyk/
                    └── system/
                        ├── Main.java              # System entry point (Dual Launch Core)
                        ├── MainGUI.java           # Main Swing Graphical Interface
                        ├── Student.java           # Student entity (Data, grades, & calculations)
                        ├── Course.java            # Course entity (Data & capacities)
                        ├── CourseManagement.java  # Central operations registrar and business rules
                        ├── GradeRecord.java       # Immutable transaction record
                        └── SystemLogger.java      # Operations chronological audit logger
```

---

## 🚀 Getting Started

### Prerequisites
* **Java JDK 11 or higher** — [Download](https://www.oracle.com/java/technologies/downloads/)
* **Apache Maven 3.9.0 or higher** — [Download](https://maven.apache.org/download.cgi)

---

### 💻 Compilation & Installation

#### 1. Build and Package
Compile the application and package it into a dually-runnable executable JAR using Maven:
```bash
mvn clean package
```
This compiles the classes and generates the output JAR: `target/course-management-3.0.0.jar`.

#### 2. Run the Graphical User Interface (GUI - Default)
Simply launch the packaged JAR. If a graphical display environment is detected, it opens the desktop GUI window:
```bash
java -jar target/course-management-3.0.0.jar
```
*Or execute directly via Maven:*
```bash
mvn exec:java
```

#### 3. Run the Command-Line Interface (CLI)
You can still access Olufemi's complete interactive terminal CLI by running with the `--cli` argument:
```bash
java -jar target/course-management-3.0.0.jar --cli
```
*Or execute CLI via Maven:*
```bash
mvn exec:java -Dexec.arguments="--cli"
```

---

## 📖 Usage Guide

### 🏫 Pre-populated Demo Data
On startup, the system automatically initializes sample values so you can preview the GUI functions instantly:
* **Courses:** `CS1102` (Programming 1, 3 seats), `MATH1201` (Calculus I, 5 seats), and `ENG1101` (English, 4 seats).
* **Registered Students:** `Olufemi Benua Keripe` (ID: STU001), `Bob Smith` (ID: STU002), and `Carol Johnson` (ID: STU003).
* Pre-enrolled classes and assigned grade records are automatically loaded to show ready-to-view transcripts.

### ➕ Managing Courses & Students
1. Navigate to **Course Catalog** or **Student Registry** tabs.
2. View active records instantly in the table.
3. Use the right form panel to Add new items. Selecting an active row in the table automatically fills the input boxes to allow instant updates.

### 📝 Processing Enrollments & Grades
1. Navigate to the **Enrollment & Grades** tab.
2. Select any registered student from the top **Master Selection Dropdown**.
3. The left JTable dynamically updates to display that student's current enrollments, scores, and letter grades.
4. On the right, use the dropdown and buttons to **enroll** them in eligible courses or **withdraw** them.
5. In the **Grading Panel**, enter a score (0-100) to assign or update their grade. The tables and average metrics recalculate instantly!

### 🎓 Exporting Transcripts
1. Navigate to the **Transcripts & History** tab.
2. Select a student and click **Calculate GPA & View Transcript**.
3. A formal report is compiled displaying individual grades, averages, the standard 4.0 weighted GPA, and academic standings.

---

## ⚙️ Design Standards & Verification

To ensure enterprise-grade stability and strict quality standards, components have been mapped to specific technical architectures:

| Technical Area | Architecture & Implementation Details | Code Reference |
| :--- | :--- | :--- |
| **Component Layout** | Organized using a clean multi-tab layout. Utilizes Segmented Panels, Titled Borders, custom margin paddings, and styled stats cards. | `MainGUI.java` |
| **System Integration** | Developed natively in Swing. Elements utilize robust Swing Layout Managers (`BorderLayout`, `GridBagLayout`, `GridLayout`, `FlowLayout`) to support window resizing and consistent platform rendering. | `MainGUI.java`, `Main.java` |
| **Student Registry** | Features student registration, search-by-row selection, updating of active profiles, and detail views linked to transcripts with interactive action listeners. | `MainGUI.java` (Tab 3), `Student.java` |
| **Course Enrollment** | Administrative control to display eligible courses, enroll students, and withdraw them. Dropdown menus (`JComboBox`) prevent typographical errors. | `MainGUI.java` (Tab 4), `CourseManagement.java` |
| **Grade Distribution** | Instantly displays enrolled courses and current grades in a table layout when a student is selected. Grades are assigned via secure dropdowns and fields with automatic conversion to the letter-grade scale. | `MainGUI.java` (Tab 4), `GradeRecord.java` |
| **Dynamic Refreshes** | Any state change (e.g. registering a student, changing capacity, assigning a grade, or withdrawing) triggers a dynamic reactive GUI update. Tables, dashboard metric cards, combobox lists, and logs refresh instantly. | `MainGUI.java` (`refreshAllData()`) |
| **Defensive Validation** | Inputs are validated against boundary constraints (grades must be 0-100, capacities must be positive). String parse errors are caught in try-catch blocks and handled gracefully by showing non-crashing alert dialogs. | `MainGUI.java` (Action methods), `Main.java` |
| **System Documentation** | Deep-dive design architectures, runtime instructions, and system specs. | `README.md` (This file) |

---

## 🆔 ID & Grading Systems Explained

### Dual-ID Guarantee
1. **Database ID** (e.g., `STU001` or `CS1102`): Fixed unique key. Used for system-wide lookup and data binding.
2. **Display Index** (e.g., `#1`, `#2`): Dynamic sequential number. Auto-updates and re-numbers lists when courses are removed or students withdrawn.

### Weighted GPA Scale
All numeric averages are automatically converted into the North American standard 4.0 grading scale as defined in your course handbook:

| Numeric Range | Letter Grade | GPA Value |
| :---: | :---: | :---: |
| 97 - 100 | A+ | 4.0 |
| 93 - 96 | A | 4.0 |
| 90 - 92 | A- | 3.7 |
| 87 - 89 | B+ | 3.3 |
| 83 - 86 | B | 3.0 |
| 80 - 82 | B- | 2.7 |
| 77 - 79 | C+ | 2.3 |
| 73 - 76 | C | 2.0 |
| 70 - 72 | C- | 1.7 |
| 67 - 69 | D+ | 1.3 |
| 63 - 66 | D | 1.0 |
| 60 - 62 | D- | 0.7 |
| 0 - 59 | F | 0.0 |

---

<div align="center">
  <p><b>Course Enrollment & Grade Management System</b> • Enterprise Edition v3.0</p>
  <p>Designed and Built by <b>Olufemi Benua Keripe</b> (Lagos, Nigeria)</p>
  <p>
    <a href="../../issues">Report Bug</a> • 
    <a href="../../issues">Request Feature</a> • 
    <a href="https://portal.uopeople.edu">UoPeople Portal</a>
  </p>
</div>
