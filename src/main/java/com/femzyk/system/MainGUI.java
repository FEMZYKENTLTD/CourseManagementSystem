package com.femzyk.system;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;

public class MainGUI extends JFrame {

    // =========================================================================
    // GUI COMPONENTS
    // =========================================================================
    private JTabbedPane tabbedPane;

    // Dashboard Tab Components
    private JLabel totalCoursesLabel;
    private JLabel totalStudentsLabel;
    private JLabel totalEnrollmentsLabel;
    private JLabel deansListLabel;
    private JLabel topCourseLabel;
    private JTextArea dashboardLogArea;

    // Course Tab Components
    private JTable courseTable;
    private DefaultTableModel courseTableModel;
    private JTextField courseCodeField;
    private JTextField courseNameField;
    private JTextField courseCapacityField;

    // Student Tab Components
    private JTable studentTable;
    private DefaultTableModel studentTableModel;
    private JTextField studentIdField;
    private JTextField studentNameField;

    // Enrollment & Grades Tab Components (REFINED FOR INLINE EDITING)
    private JComboBox<String> masterStudentCombo;
    private JTable studentEnrollmentTable;
    private DefaultTableModel studentEnrollmentTableModel;
    private JLabel studentAvgLabel;
    private JLabel studentGpaLabel;

    private JComboBox<String> registerCourseCombo;
    private JComboBox<String> gradeCourseCombo;
    private JTextField numericGradeField;

    // Academic Records Tab Components
    private JComboBox<String> recordStudentCombo;
    private JTextArea recordDisplayArea;

    // System Log Tab Components
    private JTextArea fullLogArea;

    // Design Colors
    private static final Color PRIMARY_COLOR = new Color(21, 67, 96);  // Deep Navy Blue
    private static final Color ACCENT_COLOR = new Color(41, 128, 185);  // Royal Blue
    private static final Color TEXT_COLOR = new Color(44, 62, 80);      // Dark slate
    private static final Color LIGHT_BG = new Color(245, 247, 250);     // Very light gray/blue
    private static final Color LIGHT_GREEN = new Color(39, 174, 96);    // Rich Green for legibility
    private static final Color LIGHT_RED = new Color(192, 57, 43);      // Crimson Red for legibility

    // Guard flag to prevent recursive updates during table model refresh
    private boolean isRefreshing = false;

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================
    public MainGUI() {
        setTitle("University Course Enrollment & Grade Management System - Enterprise Edition");
        setSize(1100, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen

        // Populate sample data on startup (matches standard workflow)
        populateSampleData();

        // Main Layout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(LIGHT_BG);

        // Header Banner
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Tabbed Pane Setup
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.setBackground(Color.WHITE);

        // Create Tabs
        tabbedPane.addTab(" Dashboard ", createDashboardTab());
        tabbedPane.addTab(" Course Catalog ", createCourseTab());
        tabbedPane.addTab(" Student Registry ", createStudentTab());
        tabbedPane.addTab(" Enrollment & Grades ", createEnrollmentTab());
        tabbedPane.addTab(" Transcripts & History ", createRecordsTab());
        tabbedPane.addTab(" System Audit Log ", createAuditLogTab());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // Status Bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(PRIMARY_COLOR);
        JLabel statusLabel = new JLabel("  System Active | Role: Registrar Administrator | Academic Year: AY2026-T4 | Author: Olufemi Benua Keripe");
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        statusBar.add(statusLabel);
        mainPanel.add(statusBar, BorderLayout.SOUTH);

        add(mainPanel);

        // Initial Stats and ComboBox updates
        refreshAllData();
    }

    // =========================================================================
    // BUTTON GHOST STYLING UTILITY (Cross-platform and Legible)
    // =========================================================================
    /**
     * Styles any button to look like a modern "Ghost Button" with high-contrast,
     * which only fills with solid background color when highlighted (hovered).
     * Bypasses OS native painting limitations on custom backgrounds in JButtons.
     */
    private void styleGhostButton(JButton button, Color themeColor) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(themeColor);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorder(BorderFactory.createLineBorder(themeColor, 1));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setContentAreaFilled(true);
                button.setOpaque(true);
                button.setBackground(themeColor);
                button.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setContentAreaFilled(false);
                button.setOpaque(false);
                button.setForeground(themeColor);
            }
        });
    }

    // =========================================================================
    // POPULATE SAMPLE DATA
    // =========================================================================
    private void populateSampleData() {
        // Add sample courses
        CourseManagement.addCourse("CS1102", "Programming 1", 3);
        CourseManagement.addCourse("MATH1201", "Calculus I", 5);
        CourseManagement.addCourse("ENG1101", "English Composition", 4);

        // Register sample students
        Student femi = CourseManagement.registerStudent("Olufemi Benua Keripe", "STU001");
        Student bob = CourseManagement.registerStudent("Bob Smith", "STU002");
        Student carol = CourseManagement.registerStudent("Carol Johnson", "STU003");

        // Enroll students
        if (femi != null) {
            CourseManagement.enrollStudent(femi, CourseManagement.findCourseByCode("CS1102"));
            CourseManagement.enrollStudent(femi, CourseManagement.findCourseByCode("MATH1201"));
        }
        if (bob != null) {
            CourseManagement.enrollStudent(bob, CourseManagement.findCourseByCode("CS1102"));
        }
        if (carol != null) {
            CourseManagement.enrollStudent(carol, CourseManagement.findCourseByCode("ENG1101"));
        }

        // Assign some grades
        if (femi != null) {
            CourseManagement.assignGrade(femi, CourseManagement.findCourseByCode("CS1102"), 95.5);
            CourseManagement.assignGrade(femi, CourseManagement.findCourseByCode("MATH1201"), 88.0);
        }
        if (bob != null) {
            CourseManagement.assignGrade(bob, CourseManagement.findCourseByCode("CS1102"), 72.0);
        }
    }

    // =========================================================================
    // HEADER PANEL
    // =========================================================================
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_COLOR);
        header.setBorder(new EmptyBorder(15, 20, 15, 20));

        // Title and Subtitle
        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 2, 2));
        titlePanel.setOpaque(false);

        JLabel titleLabel = new JLabel("UNIVERSITY OF THE PEOPLE");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Course Enrollment & Grade Management System (CS 1102-01 Programming 1)");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(209, 216, 224));

        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);

        // Author/Student Details (Olufemi Benua Keripe)
        JPanel authorPanel = new JPanel(new GridLayout(3, 1, 1, 1));
        authorPanel.setOpaque(false);

        JLabel nameLabel = new JLabel("Author: Olufemi Benua Keripe");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nameLabel.setForeground(new Color(241, 196, 15)); // Gold Color
        nameLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JLabel unitLabel = new JLabel("Unit 7 Term Project");
        unitLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        unitLabel.setForeground(Color.WHITE);
        unitLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JLabel termLabel = new JLabel("Academic Year: AY2026-T4");
        termLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        termLabel.setForeground(Color.WHITE);
        termLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        authorPanel.add(nameLabel);
        authorPanel.add(unitLabel);
        authorPanel.add(termLabel);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(authorPanel, BorderLayout.EAST);

        return header;
    }

    // =========================================================================
    // TAB 1: DASHBOARD
    // =========================================================================
    private JPanel createDashboardTab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Stats Cards Panel
        JPanel cardsPanel = new JPanel(new GridLayout(1, 5, 15, 0));
        cardsPanel.setOpaque(false);

        totalCoursesLabel = createStatsCard(cardsPanel, "Total Courses", "0", ACCENT_COLOR);
        totalStudentsLabel = createStatsCard(cardsPanel, "Total Students", "0", LIGHT_GREEN);
        totalEnrollmentsLabel = createStatsCard(cardsPanel, "Total Enrollments", "0", new Color(155, 89, 182));
        deansListLabel = createStatsCard(cardsPanel, "Dean's List (>=3.7)", "0", new Color(241, 196, 15));
        topCourseLabel = createStatsCard(cardsPanel, "Most Popular", "N/A", new Color(230, 126, 34));

        panel.add(cardsPanel, BorderLayout.NORTH);

        // Lower split area: Welcome message & Real-time activity log
        JPanel lowerPanel = new JPanel(new BorderLayout(15, 15));
        lowerPanel.setOpaque(false);

        // Welcome Box
        JPanel welcomeBox = new JPanel(new BorderLayout());
        welcomeBox.setBackground(Color.WHITE);
        welcomeBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel welcomeTitle = new JLabel("Welcome to the Student Information System");
        welcomeTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        welcomeTitle.setForeground(PRIMARY_COLOR);

        String descHtml = "<html><body style='font-family:Segoe UI, sans-serif; font-size:11px; color:#555;'>"
                + "<p style='margin-top:10px;'>This system provides robust safeguards and comprehensive tools to manage academic registries, matching enterprise student administration requirements.</p>"
                + "<h4 style='color:#154360; margin-top:15px; margin-bottom:5px;'>Key Safety Safeguards Implemented:</h4>"
                + "<ul>"
                + "  <li><b>Unique Identifier Verification:</b> Prevents duplicate student IDs and duplicate course codes automatically.</li>"
                + "  <li><b>Active Course Lock:</b> Prevent deletion of courses with active enrollments.</li>"
                + "  <li><b>Enrollment Capacity Gatekeeper:</b> Prevents over-enrollment based on maximum capacity.</li>"
                + "  <li><b>Immutable Audit History Log:</b> Keeps full trace of previous grades (updates don't overwrite history).</li>"
                + "</ul>"
                + "<p style='margin-top:15px;'>Select tabs above to manage courses, enroll students, grade them, and view analytical transcripts.</p>"
                + "</body></html>";
        JLabel welcomeDesc = new JLabel(descHtml);

        welcomeBox.add(welcomeTitle, BorderLayout.NORTH);
        welcomeBox.add(welcomeDesc, BorderLayout.CENTER);

        // Real-time Event Log Panel (Dashboard preview)
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBackground(Color.WHITE);
        logPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                "Recent System Event Logs",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13),
                PRIMARY_COLOR
        ));

        dashboardLogArea = new JTextArea();
        dashboardLogArea.setEditable(false);
        dashboardLogArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        dashboardLogArea.setBackground(new Color(248, 249, 249));
        JScrollPane logScroll = new JScrollPane(dashboardLogArea);

        logPanel.add(logScroll, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, welcomeBox, logPanel);
        splitPane.setDividerLocation(450);
        splitPane.setBorder(null);
        lowerPanel.add(splitPane, BorderLayout.CENTER);

        panel.add(lowerPanel, BorderLayout.CENTER);

        return panel;
    }

    private JLabel createStatsCard(JPanel container, String title, String initialVal, Color headerColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));

        JPanel cardHeader = new JPanel();
        cardHeader.setBackground(headerColor);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel.setForeground(Color.WHITE);
        cardHeader.add(titleLabel);

        JLabel valLabel = new JLabel(initialVal);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valLabel.setForeground(TEXT_COLOR);
        valLabel.setHorizontalAlignment(SwingConstants.CENTER);
        valLabel.setBorder(new EmptyBorder(15, 5, 15, 5));

        card.add(cardHeader, BorderLayout.NORTH);
        card.add(valLabel, BorderLayout.CENTER);
        container.add(card);

        return valLabel;
    }

    // =========================================================================
    // TAB 2: COURSE CATALOG & MANAGEMENT
    // =========================================================================
    private JPanel createCourseTab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Left Panel - Course Table
        courseTableModel = new DefaultTableModel(
                new Object[]{"Course Code", "Course Name", "Enrolled", "Max Capacity", "Available Slots"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        courseTable = new JTable(courseTableModel);
        courseTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Let Windows native L&F style JTableHeader (solves column headings blackout)
        courseTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        courseTable.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(courseTable);

        // Right Panel - Operations Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                "Course Operations",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13),
                PRIMARY_COLOR
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new java.awt.Insets(8, 12, 8, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Code
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Course Code:"), gbc);
        gbc.gridx = 1;
        courseCodeField = new JTextField(12);
        formPanel.add(courseCodeField, gbc);

        // Name
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Course Name:"), gbc);
        gbc.gridx = 1;
        courseNameField = new JTextField(12);
        formPanel.add(courseNameField, gbc);

        // Capacity
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Max Capacity:"), gbc);
        gbc.gridx = 1;
        courseCapacityField = new JTextField(12);
        formPanel.add(courseCapacityField, gbc);

        // Buttons styled via ghost button model
        JPanel btnPanel = new JPanel(new GridLayout(3, 1, 0, 8));
        btnPanel.setOpaque(false);

        JButton addBtn = new JButton("Add Course");
        styleGhostButton(addBtn, ACCENT_COLOR);
        addBtn.addActionListener(this::handleAddCourseAction);
        btnPanel.add(addBtn);

        JButton updateBtn = new JButton("Update Course Details");
        styleGhostButton(updateBtn, PRIMARY_COLOR);
        updateBtn.addActionListener(this::handleUpdateCourseAction);
        btnPanel.add(updateBtn);

        JButton removeBtn = new JButton("Remove Course");
        styleGhostButton(removeBtn, LIGHT_RED);
        removeBtn.addActionListener(this::handleRemoveCourseAction);
        btnPanel.add(removeBtn);

        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new java.awt.Insets(15, 12, 8, 12);
        formPanel.add(btnPanel, gbc);

        // Selection listener to populate form fields
        courseTable.getSelectionModel().addListSelectionListener(e -> {
            int row = courseTable.getSelectedRow();
            if (row >= 0) {
                courseCodeField.setText((String) courseTable.getValueAt(row, 0));
                courseNameField.setText((String) courseTable.getValueAt(row, 1));
                courseCapacityField.setText(String.valueOf(courseTable.getValueAt(row, 3)));
            }
        });

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollPane, formPanel);
        splitPane.setDividerLocation(650);
        splitPane.setBorder(null);

        panel.add(splitPane, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // TAB 3: STUDENT REGISTRY & MANAGEMENT
    // =========================================================================
    private JPanel createStudentTab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Left Panel - Student Table
        studentTableModel = new DefaultTableModel(
                new Object[]{"ID", "Name", "Enrolled Courses Count", "Current GPA"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        studentTable = new JTable(studentTableModel);
        studentTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Let Windows native L&F style JTableHeader (solves column headings blackout)
        studentTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        studentTable.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(studentTable);

        // Right Panel - Operations Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                "Student Operations",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13),
                PRIMARY_COLOR
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new java.awt.Insets(10, 12, 10, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ID
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Student ID:"), gbc);
        gbc.gridx = 1;
        studentIdField = new JTextField(12);
        formPanel.add(studentIdField, gbc);

        // Name
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        studentNameField = new JTextField(12);
        formPanel.add(studentNameField, gbc);

        // Buttons styled via ghost button model
        JPanel btnPanel = new JPanel(new GridLayout(3, 1, 0, 10));
        btnPanel.setOpaque(false);

        JButton registerBtn = new JButton("Register Student");
        styleGhostButton(registerBtn, ACCENT_COLOR);
        registerBtn.addActionListener(this::handleRegisterStudentAction);
        btnPanel.add(registerBtn);

        JButton updateBtn = new JButton("Update Student Name");
        styleGhostButton(updateBtn, PRIMARY_COLOR);
        updateBtn.addActionListener(this::handleUpdateStudentAction);
        btnPanel.add(updateBtn);

        JButton viewRecBtn = new JButton("View Student Transcript");
        styleGhostButton(viewRecBtn, PRIMARY_COLOR);
        viewRecBtn.addActionListener(e -> {
            int selectedRow = studentTable.getSelectedRow();
            if (selectedRow >= 0) {
                String id = (String) studentTable.getValueAt(selectedRow, 0);
                // Synchronize dropdown on transcript tab
                for (int i = 0; i < recordStudentCombo.getItemCount(); i++) {
                    String item = recordStudentCombo.getItemAt(i);
                    if (item.startsWith(id)) {
                        recordStudentCombo.setSelectedIndex(i);
                        break;
                    }
                }
            }
            tabbedPane.setSelectedIndex(4); // Switch to Transcripts
        });
        btnPanel.add(viewRecBtn);

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new java.awt.Insets(20, 12, 10, 12);
        formPanel.add(btnPanel, gbc);

        // Selection listener
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            int row = studentTable.getSelectedRow();
            if (row >= 0) {
                studentIdField.setText((String) studentTable.getValueAt(row, 0));
                studentNameField.setText((String) studentTable.getValueAt(row, 1));
            }
        });

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollPane, formPanel);
        splitPane.setDividerLocation(650);
        splitPane.setBorder(null);

        panel.add(splitPane, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // TAB 4: ENROLLMENT & GRADES (WITH REAL-TIME JTABLE INLINE EDITING)
    // =========================================================================
    private JPanel createEnrollmentTab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // TOP SELECTOR PANEL (Logical Master Component)
        JPanel topSelectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        topSelectionPanel.setBackground(Color.WHITE);
        topSelectionPanel.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));

        topSelectionPanel.add(new JLabel("SELECT STUDENT TO MANAGE:"));
        masterStudentCombo = new JComboBox<>();
        masterStudentCombo.setPreferredSize(new Dimension(320, 26));
        masterStudentCombo.addActionListener(e -> handleMasterStudentSelection());
        topSelectionPanel.add(masterStudentCombo);

        panel.add(topSelectionPanel, BorderLayout.NORTH);

        // MIDDLE AREA: Left Display Table vs Right Forms
        JPanel middlePanel = new JPanel(new GridLayout(1, 2, 15, 0));
        middlePanel.setOpaque(false);

        // Left Display - Enrolled courses
        JPanel currentEnrollmentPanel = new JPanel(new BorderLayout(10, 10));
        currentEnrollmentPanel.setBackground(Color.WHITE);
        currentEnrollmentPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                "Current Course Enrolments & Grades (Editable)",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13), PRIMARY_COLOR
        ));

        // Subclass DefaultTableModel to allow editing ONLY for column 2 (Numeric Grade)
        studentEnrollmentTableModel = new DefaultTableModel(
                new Object[]{"Course Code", "Course Title", "Numeric Grade (Double-click to Edit)", "Letter Grade"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Column 2 (Numeric Grade) is editable!
                return column == 2;
            }
        };
        studentEnrollmentTable = new JTable(studentEnrollmentTableModel);
        studentEnrollmentTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Let Windows native L&F style JTableHeader (solves column headings blackout)
        studentEnrollmentTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        studentEnrollmentTable.setRowHeight(22);
        JScrollPane enrollmentScroll = new JScrollPane(studentEnrollmentTable);
        currentEnrollmentPanel.add(enrollmentScroll, BorderLayout.CENTER);

        // Table Model Listener to support immediate result editing!
        studentEnrollmentTableModel.addTableModelListener(e -> {
            if (isRefreshing) return; // Prevent infinite loops during table repopulation
            if (e.getType() == javax.swing.event.TableModelEvent.UPDATE) {
                int row = e.getFirstRow();
                int col = e.getColumn();
                if (col == 2) { // Numeric Grade Edited!
                    String courseCode = (String) studentEnrollmentTableModel.getValueAt(row, 0);
                    String newGradeStr = (String) studentEnrollmentTableModel.getValueAt(row, 2);

                    if (newGradeStr == null || newGradeStr.trim().isEmpty() || newGradeStr.equalsIgnoreCase("Not Graded")) {
                        return;
                    }

                    try {
                        double newGrade = Double.parseDouble(newGradeStr.trim());
                        if (newGrade < 0.0 || newGrade > 100.0) {
                            JOptionPane.showMessageDialog(this, "[ERROR] Grade must be a decimal value between 0.0 and 100.0.",
                                    "Input Boundary Constraint", JOptionPane.ERROR_MESSAGE);
                            handleMasterStudentSelection(); // Revert to old value
                            return;
                        }

                        String studentStr = (String) masterStudentCombo.getSelectedItem();
                        if (studentStr != null && !studentStr.startsWith("---")) {
                            String id = studentStr.split(" - ")[0].trim();
                            Student student = CourseManagement.findStudentById(id);
                            Course course = CourseManagement.findCourseByCode(courseCode);
                            if (student != null && course != null) {
                                CourseManagement.assignGrade(student, course, newGrade);
                                JOptionPane.showMessageDialog(this, String.format("[SUCCESS] Grade updated to %.2f for %s on %s.", 
                                        newGrade, student.getName(), course.getCourseCode()),
                                        "Grade Edited Inline", JOptionPane.INFORMATION_MESSAGE);
                                refreshAllData(); // Synchronize all tabs, statistics and logs
                            }
                        }
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "[ERROR] Please enter a valid decimal number (0-100).",
                                "Input Format Error", JOptionPane.ERROR_MESSAGE);
                        handleMasterStudentSelection(); // Revert to old value
                    }
                }
            }
        });

        // Student GPA Status labels
        JPanel gpaSummaryPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        gpaSummaryPanel.setBackground(new Color(248, 249, 250));
        gpaSummaryPanel.setBorder(new EmptyBorder(8, 12, 8, 12));

        studentAvgLabel = new JLabel("Simple Average: N/A");
        studentAvgLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        studentAvgLabel.setForeground(TEXT_COLOR);

        studentGpaLabel = new JLabel("Weighted GPA: N/A");
        studentGpaLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        studentGpaLabel.setForeground(TEXT_COLOR);

        gpaSummaryPanel.add(studentAvgLabel);
        gpaSummaryPanel.add(studentGpaLabel);
        currentEnrollmentPanel.add(gpaSummaryPanel, BorderLayout.SOUTH);

        middlePanel.add(currentEnrollmentPanel);

        // Right Panel - Forms
        JPanel rightActionsPanel = new JPanel(new GridLayout(2, 1, 0, 15));
        rightActionsPanel.setOpaque(false);

        // Course Register / Withdraw Form
        JPanel enrollControlPanel = new JPanel(new GridBagLayout());
        enrollControlPanel.setBackground(Color.WHITE);
        enrollControlPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                "Course Registration & Withdrawal Operations",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13), PRIMARY_COLOR
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new java.awt.Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        enrollControlPanel.add(new JLabel("Select Eligible Course:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        registerCourseCombo = new JComboBox<>();
        enrollControlPanel.add(registerCourseCombo, gbc);

        // Buttons styled via ghost button model
        JPanel enrollButtonGrid = new JPanel(new GridLayout(1, 2, 10, 0));
        enrollButtonGrid.setOpaque(false);

        JButton enrollBtn = new JButton("Register / Enroll");
        styleGhostButton(enrollBtn, LIGHT_GREEN);
        enrollBtn.addActionListener(this::handleEnrollAction);
        enrollButtonGrid.add(enrollBtn);

        JButton withdrawBtn = new JButton("Withdraw Student");
        styleGhostButton(withdrawBtn, LIGHT_RED);
        withdrawBtn.addActionListener(this::handleWithdrawAction);
        enrollButtonGrid.add(withdrawBtn);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        gbc.insets = new java.awt.Insets(15, 15, 10, 15);
        enrollControlPanel.add(enrollButtonGrid, gbc);

        rightActionsPanel.add(enrollControlPanel);

        // Lower Right: Academic Grading Form
        JPanel gradingControlPanel = new JPanel(new GridBagLayout());
        gradingControlPanel.setBackground(Color.WHITE);
        gradingControlPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                "Academic Grading Operations",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13), PRIMARY_COLOR
        ));

        GridBagConstraints gbcG = new GridBagConstraints();
        gbcG.insets = new java.awt.Insets(8, 15, 8, 15);
        gbcG.fill = GridBagConstraints.HORIZONTAL;

        gbcG.gridx = 0; gbcG.gridy = 0; gbcG.weightx = 0.0;
        gradingControlPanel.add(new JLabel("Select Enrolled Course:"), gbcG);
        gbcG.gridx = 1; gbcG.weightx = 1.0;
        gradeCourseCombo = new JComboBox<>();
        gradingControlPanel.add(gradeCourseCombo, gbcG);

        gbcG.gridx = 0; gbcG.gridy = 1; gbcG.weightx = 0.0;
        gradingControlPanel.add(new JLabel("Enter Numeric Grade (0-100):"), gbcG);
        gbcG.gridx = 1; gbcG.weightx = 1.0;
        numericGradeField = new JTextField(8);
        gradingControlPanel.add(numericGradeField, gbcG);

        JButton assignBtn = new JButton("Assign & Record Academic Grade");
        styleGhostButton(assignBtn, ACCENT_COLOR);
        assignBtn.addActionListener(this::handleAssignGradeAction);

        gbcG.gridx = 0; gbcG.gridy = 2; gbcG.gridwidth = 2;
        gbcG.insets = new java.awt.Insets(15, 15, 10, 15);
        gradingControlPanel.add(assignBtn, gbcG);

        rightActionsPanel.add(gradingControlPanel);

        middlePanel.add(rightActionsPanel);
        panel.add(middlePanel, BorderLayout.CENTER);

        // Selection Listener: Selecting a row automatically populates the form for editing!
        studentEnrollmentTable.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = studentEnrollmentTable.getSelectedRow();
            if (selectedRow >= 0) {
                String courseCode = (String) studentEnrollmentTable.getValueAt(selectedRow, 0);
                String currentGrade = (String) studentEnrollmentTable.getValueAt(selectedRow, 2);

                // 1. Sync the Grading Dropdown with the selected row
                for (int i = 0; i < gradeCourseCombo.getItemCount(); i++) {
                    String item = gradeCourseCombo.getItemAt(i);
                    if (item.startsWith(courseCode)) {
                        gradeCourseCombo.setSelectedIndex(i);
                        break;
                    }
                }

                // 2. Autofill the input text box with the current grade value to edit immediately!
                if (currentGrade != null && !currentGrade.equals("Not Graded")) {
                    numericGradeField.setText(currentGrade);
                } else {
                    numericGradeField.setText("");
                }
            }
        });

        return panel;
    }

    private void handleMasterStudentSelection() {
        isRefreshing = true; // Block update listener triggers
        studentEnrollmentTableModel.setRowCount(0);
        gradeCourseCombo.removeAllItems();
        registerCourseCombo.removeAllItems();

        String selectedStudentStr = (String) masterStudentCombo.getSelectedItem();
        if (selectedStudentStr == null || selectedStudentStr.startsWith("---")) {
            studentAvgLabel.setText("Simple Average: N/A");
            studentGpaLabel.setText("Weighted GPA: N/A");
            isRefreshing = false;
            return;
        }

        String id = selectedStudentStr.split(" - ")[0].trim();
        Student student = CourseManagement.findStudentById(id);

        if (student != null) {
            // Populate current enrollment table
            ArrayList<Course> enrolled = student.getEnrolledCourses();
            for (Course c : enrolled) {
                double gradeVal = student.getGrade(c);
                String gradeStr = (gradeVal >= 0) ? String.format("%.2f", gradeVal) : "Not Graded";
                String letterStr = "N/A";
                if (gradeVal >= 0) {
                    GradeRecord rec = new GradeRecord(student.getName(), student.getId(), c.getCourseCode(), c.getCourseName(), gradeVal);
                    letterStr = rec.getLetterGrade();
                }
                studentEnrollmentTableModel.addRow(new Object[]{
                        c.getCourseCode(),
                        c.getCourseName(),
                        gradeStr,
                        letterStr
                });
            }

            // Populate GPAs
            double avg = student.calculateNumericAverage();
            double gpa = student.calculateGPA();
            studentAvgLabel.setText(String.format("Simple Average: %s", (avg >= 0 ? String.format("%.2f%%", avg) : "N/A")));
            studentGpaLabel.setText(String.format("Weighted GPA: %s", (gpa >= 0 ? String.format("%.2f / 4.0", gpa) : "N/A")));

            // Populate enrolled courses in grading dropdown
            for (Course c : enrolled) {
                gradeCourseCombo.addItem(c.getCourseCode() + " - " + c.getCourseName());
            }

            // Populate eligible courses in registration dropdown
            ArrayList<Course> allCourses = CourseManagement.getCourses();
            for (Course c : allCourses) {
                if (!enrolled.contains(c)) {
                    registerCourseCombo.addItem(c.getCourseCode() + " - " + c.getCourseName() + " (" + c.getAvailableSlots() + " slots left)");
                }
            }
            if (registerCourseCombo.getItemCount() == 0) {
                registerCourseCombo.addItem("Fully enrolled in all system courses");
            }
        }
        isRefreshing = false; // Restore update listener triggers
    }

    // =========================================================================
    // TAB 5: ACADEMIC TRANSCRIPTS & HISTORY
    // =========================================================================
    private JPanel createRecordsTab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));

        filterPanel.add(new JLabel("Select Student ID/Name:"));
        recordStudentCombo = new JComboBox<>();
        recordStudentCombo.setPreferredSize(new Dimension(300, 26));
        filterPanel.add(recordStudentCombo);

        JButton viewTranscriptBtn = new JButton("Calculate GPA & View Transcript");
        styleGhostButton(viewTranscriptBtn, ACCENT_COLOR);
        viewTranscriptBtn.addActionListener(this::handleViewTranscriptAction);
        filterPanel.add(viewTranscriptBtn);

        JButton viewHistoryBtn = new JButton("Show Grade History Logs (Audit Trail)");
        styleGhostButton(viewHistoryBtn, PRIMARY_COLOR);
        viewHistoryBtn.addActionListener(this::handleViewGradeHistoryAction);
        filterPanel.add(viewHistoryBtn);

        panel.add(filterPanel, BorderLayout.NORTH);

        // Display Area
        JPanel displayPanel = new JPanel(new BorderLayout());
        displayPanel.setBackground(Color.WHITE);
        displayPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                "Academic Report Display Panel",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13),
                PRIMARY_COLOR
        ));

        recordDisplayArea = new JTextArea();
        recordDisplayArea.setEditable(false);
        recordDisplayArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        recordDisplayArea.setBackground(new Color(248, 249, 249));
        JScrollPane scroll = new JScrollPane(recordDisplayArea);

        displayPanel.add(scroll, BorderLayout.CENTER);
        panel.add(displayPanel, BorderLayout.CENTER);

        return panel;
    }

    // =========================================================================
    // TAB 6: SYSTEM AUDIT LOG
    // =========================================================================
    private JPanel createAuditLogTab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBackground(Color.WHITE);
        logPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                "Full System Operations Chronological Audit Trail",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13),
                PRIMARY_COLOR
        ));

        fullLogArea = new JTextArea();
        fullLogArea.setEditable(false);
        fullLogArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        fullLogArea.setBackground(new Color(248, 249, 249));
        JScrollPane scroll = new JScrollPane(fullLogArea);
        logPanel.add(scroll, BorderLayout.CENTER);

        // Operations Panel
        JPanel opPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        opPanel.setOpaque(false);

        JButton refreshBtn = new JButton("Refresh Log");
        styleGhostButton(refreshBtn, PRIMARY_COLOR);
        refreshBtn.addActionListener(e -> refreshLogArea());
        opPanel.add(refreshBtn);

        JButton clearBtn = new JButton("Clear Audit Trail");
        styleGhostButton(clearBtn, LIGHT_RED);
        clearBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to clear the system log?\nThis is a destructive action.",
                    "Confirm Clear Log", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                SystemLogger.clearLog();
                refreshLogArea();
                refreshStats();
            }
        });
        opPanel.add(clearBtn);

        panel.add(logPanel, BorderLayout.CENTER);
        panel.add(opPanel, BorderLayout.SOUTH);

        return panel;
    }

    // =========================================================================
    // ACTION HANDLERS
    // =========================================================================

    // ADD COURSE
    private void handleAddCourseAction(ActionEvent e) {
        String code = courseCodeField.getText().trim();
        String name = courseNameField.getText().trim();
        String capStr = courseCapacityField.getText().trim();

        if (code.isEmpty() || name.isEmpty() || capStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "[ERROR] Please fill in all course details.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int capacity = Integer.parseInt(capStr);
            if (capacity <= 0) {
                JOptionPane.showMessageDialog(this, "[ERROR] Capacity must be a positive integer.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (CourseManagement.findCourseByCode(code) != null) {
                JOptionPane.showMessageDialog(this, "[ERROR] Course code '" + code.toUpperCase() + "' already exists.",
                        "Duplicate Course Code", JOptionPane.ERROR_MESSAGE);
                return;
            }

            CourseManagement.addCourse(code, name, capacity);
            JOptionPane.showMessageDialog(this, "[SUCCESS] Course '" + name + "' registered successfully.",
                    "Course Added", JOptionPane.INFORMATION_MESSAGE);

            // Clean Form
            courseCodeField.setText("");
            courseNameField.setText("");
            courseCapacityField.setText("");

            refreshAllData();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "[ERROR] Invalid capacity value. Please enter a whole number.",
                    "Number Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // UPDATE COURSE
    private void handleUpdateCourseAction(ActionEvent e) {
        String code = courseCodeField.getText().trim();
        String newName = courseNameField.getText().trim();
        String newCapStr = courseCapacityField.getText().trim();

        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "[ERROR] Specify a course code to update.",
                    "Selection Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Course course = CourseManagement.findCourseByCode(code);
        if (course == null) {
            JOptionPane.showMessageDialog(this, "[ERROR] Course '" + code + "' not found.",
                    "Not Found", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean updated = false;

        if (!newName.isEmpty() && !newName.equalsIgnoreCase(course.getCourseName())) {
            course.setCourseName(newName);
            SystemLogger.logEvent("UPDATE_COURSE", course.getCourseCode() + " name changed to: " + newName);
            updated = true;
        }

        if (!newCapStr.isEmpty()) {
            try {
                int newCap = Integer.parseInt(newCapStr);
                if (newCap < course.getCurrentEnrollment()) {
                    JOptionPane.showMessageDialog(this, "[ERROR] New capacity (" + newCap
                            + ") cannot be less than current enrollment (" + course.getCurrentEnrollment() + ").",
                            "Capacity Constraint Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (newCap != course.getMaxCapacity()) {
                    course.setMaxCapacity(newCap);
                    SystemLogger.logEvent("UPDATE_COURSE", course.getCourseCode() + " capacity changed to: " + newCap);
                    updated = true;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "[ERROR] Capacity must be a valid whole number.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        if (updated) {
            JOptionPane.showMessageDialog(this, "[SUCCESS] Course details updated successfully.",
                    "Course Updated", JOptionPane.INFORMATION_MESSAGE);
            refreshAllData();
        } else {
            JOptionPane.showMessageDialog(this, "[INFO] No changes detected.",
                    "No Update", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // REMOVE COURSE
    private void handleRemoveCourseAction(ActionEvent e) {
        String code = courseCodeField.getText().trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "[ERROR] Select a course from the table or type its code to remove.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Course target = CourseManagement.findCourseByCode(code);
        if (target == null) {
            JOptionPane.showMessageDialog(this, "[ERROR] Course '" + code + "' not found.",
                    "Not Found", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (target.getCurrentEnrollment() > 0) {
            JOptionPane.showMessageDialog(this, "[ERROR] Cannot remove course '" + target.getCourseName()
                    + "' because " + target.getCurrentEnrollment() + " students are active.\nWithdraw students first.",
                    "Database Safety Guard Triggered", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to permanently remove Course '"
                + target.getCourseName() + "'?", "Confirm Removal", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            CourseManagement.removeCourse(code);
            JOptionPane.showMessageDialog(this, "[SUCCESS] Course removed successfully.",
                    "Course Removed", JOptionPane.INFORMATION_MESSAGE);

            courseCodeField.setText("");
            courseNameField.setText("");
            courseCapacityField.setText("");

            refreshAllData();
        }
    }

    // REGISTER STUDENT
    private void handleRegisterStudentAction(ActionEvent e) {
        String id = studentIdField.getText().trim();
        String name = studentNameField.getText().trim();

        if (id.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "[ERROR] Student ID and Name cannot be empty.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (CourseManagement.findStudentById(id) != null) {
            JOptionPane.showMessageDialog(this, "[ERROR] Student ID '" + id + "' is already registered.",
                    "Duplicate Student ID", JOptionPane.ERROR_MESSAGE);
            return;
        }

        CourseManagement.registerStudent(name, id);
        JOptionPane.showMessageDialog(this, "[SUCCESS] Student registered successfully.",
                "Student Registered", JOptionPane.INFORMATION_MESSAGE);

        studentIdField.setText("");
        studentNameField.setText("");

        refreshAllData();
    }

    // UPDATE STUDENT
    private void handleUpdateStudentAction(ActionEvent e) {
        String id = studentIdField.getText().trim();
        String newName = studentNameField.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "[ERROR] Specify a student ID to update.",
                    "Selection Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Student student = CourseManagement.findStudentById(id);
        if (student == null) {
            JOptionPane.showMessageDialog(this, "[ERROR] Student with ID '" + id + "' not found.",
                    "Not Found", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!newName.isEmpty()) {
            student.setName(newName);
            SystemLogger.logEvent("UPDATE_STUDENT", id + " name updated to: " + newName);
            JOptionPane.showMessageDialog(this, "[SUCCESS] Student name updated to '" + newName + "'.",
                    "Profile Updated", JOptionPane.INFORMATION_MESSAGE);
            refreshAllData();
        } else {
            JOptionPane.showMessageDialog(this, "[INFO] Type a new name to update.",
                    "No Change", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ENROLL STUDENT
    private void handleEnrollAction(ActionEvent e) {
        String studentStr = (String) masterStudentCombo.getSelectedItem();
        String courseStr = (String) registerCourseCombo.getSelectedItem();

        if (studentStr == null || studentStr.startsWith("---") || courseStr == null || courseStr.startsWith("---") || courseStr.startsWith("Fully enrolled")) {
            JOptionPane.showMessageDialog(this, "[ERROR] Please select both a student and an eligible course.",
                    "Selection Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String id = studentStr.split(" - ")[0].trim();
        String code = courseStr.split(" - ")[0].trim();

        Student student = CourseManagement.findStudentById(id);
        Course course = CourseManagement.findCourseByCode(code);

        if (student == null || course == null) {
            JOptionPane.showMessageDialog(this, "[ERROR] System lookup failed.",
                    "Lookup Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (student.getEnrolledCourses().contains(course)) {
            JOptionPane.showMessageDialog(this, "[WARNING] Student is already enrolled in " + course.getCourseCode() + ".",
                    "Enrollment Guard", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (course.isFull()) {
            JOptionPane.showMessageDialog(this, "[ERROR] '" + course.getCourseName() + "' is full (" + course.getMaxCapacity() + " slots max).\nEnrollment rejected.",
                    "Course Capacity Guard", JOptionPane.ERROR_MESSAGE);
            return;
        }

        CourseManagement.enrollStudent(student, course);
        JOptionPane.showMessageDialog(this, "[SUCCESS] enrolled " + student.getName() + " in " + course.getCourseCode() + ".",
                "Student Enrolled", JOptionPane.INFORMATION_MESSAGE);

        refreshAllData();
    }

    // WITHDRAW STUDENT
    private void handleWithdrawAction(ActionEvent e) {
        String studentStr = (String) masterStudentCombo.getSelectedItem();
        String courseStr = (String) gradeCourseCombo.getSelectedItem(); // Withdraw takes from enrolled list

        if (studentStr == null || studentStr.startsWith("---") || courseStr == null || courseStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "[ERROR] Please select a student and an enrolled course to withdraw.",
                    "Selection Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String id = studentStr.split(" - ")[0].trim();
        String code = courseStr.split(" - ")[0].trim();

        Student student = CourseManagement.findStudentById(id);
        Course course = CourseManagement.findCourseByCode(code);

        if (student == null || course == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to withdraw student "
                + student.getName() + " from " + course.getCourseCode() + "?", "Confirm Withdrawal", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            CourseManagement.withdrawStudent(student, course);
            JOptionPane.showMessageDialog(this, "[SUCCESS] Student withdrawn from course.",
                    "Withdrawn", JOptionPane.INFORMATION_MESSAGE);
            refreshAllData();
        }
    }

    // ASSIGN GRADE
    private void handleAssignGradeAction(ActionEvent e) {
        String studentStr = (String) masterStudentCombo.getSelectedItem();
        String courseStr = (String) gradeCourseCombo.getSelectedItem();
        String gradeStr = numericGradeField.getText().trim();

        if (studentStr == null || studentStr.startsWith("---") || courseStr == null || courseStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "[ERROR] Select a student and their enrolled course to grade.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (gradeStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "[ERROR] Numeric grade field cannot be empty.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double grade = Double.parseDouble(gradeStr);
            if (grade < 0.0 || grade > 100.0) {
                JOptionPane.showMessageDialog(this, "[ERROR] Grade must be a decimal value between 0.0 and 100.0.",
                        "Input Boundary Constraint", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String studentId = studentStr.split(" - ")[0].trim();
            String courseCode = courseStr.split(" - ")[0].trim();

            Student student = CourseManagement.findStudentById(studentId);
            Course course = CourseManagement.findCourseByCode(courseCode);

            if (student != null && course != null) {
                CourseManagement.assignGrade(student, course, grade);
                JOptionPane.showMessageDialog(this, String.format("[SUCCESS] Grade %.2f recorded for %s.", grade, student.getName()),
                        "Grade Recorded", JOptionPane.INFORMATION_MESSAGE);
                numericGradeField.setText("");
                refreshAllData();
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "[ERROR] Grade must be a valid number (e.g. 89.5).",
                    "Input Format Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // VIEW TRANSCRIPT (TAB 5)
    private void handleViewTranscriptAction(ActionEvent e) {
        String studentStr = (String) recordStudentCombo.getSelectedItem();
        if (studentStr == null || studentStr.startsWith("---")) {
            recordDisplayArea.setText("Please select a student above to generate a transcript.");
            return;
        }

        String id = studentStr.split(" - ")[0].trim();
        Student student = CourseManagement.findStudentById(id);

        if (student == null) {
            recordDisplayArea.setText("Student lookup failed.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("========================================================================\n");
        sb.append("                  OFFICIAL ACADEMIC TRANSCRIPT REPORT                  \n");
        sb.append("========================================================================\n\n");
        sb.append(String.format("  Student Name: %-30s ID: %-15s\n", student.getName(), student.getId()));
        sb.append("  Institution : University of the People         Term: AY2026-T4\n");
        sb.append("------------------------------------------------------------------------\n");
        sb.append(String.format("  %-10s | %-32s | %-8s | %-6s | %-4s\n", "CODE", "COURSE TITLE", "GRADE", "LETTER", "GPA"));
        sb.append("------------------------------------------------------------------------\n");

        ArrayList<Course> enrolled = student.getEnrolledCourses();
        if (enrolled.isEmpty()) {
            sb.append("  [INFO] No courses enrolled for this academic term.\n");
        } else {
            for (Course c : enrolled) {
                double grade = student.getGrade(c);
                if (grade >= 0) {
                    GradeRecord temp = new GradeRecord(student.getName(), student.getId(), c.getCourseCode(), c.getCourseName(), grade);
                    sb.append(String.format("  %-10s | %-32s | %-8.2f | %-6s | %-4.1f\n",
                            c.getCourseCode(), c.getCourseName(), grade, temp.getLetterGrade(), temp.getGpaPoints()));
                } else {
                    sb.append(String.format("  %-10s | %-32s | %-8s | %-6s | %-4s\n",
                            c.getCourseCode(), c.getCourseName(), "N/A", "N/A", "N/A"));
                }
            }
        }
        sb.append("------------------------------------------------------------------------\n");

        double avg = student.calculateNumericAverage();
        double gpa = student.calculateGPA();

        sb.append(String.format("  Simple Numeric Average: %.2f%%\n", (avg >= 0 ? avg : 0.0)));
        sb.append(String.format("  Weighted Grade Point Average (GPA): %.2f / 4.0\n", (gpa >= 0 ? gpa : 0.0)));

        String standing;
        if (gpa >= 3.9)      standing = "SUMMA CUM LAUDE (Dean's List)";
        else if (gpa >= 3.7) standing = "MAGNA CUM LAUDE (Dean's List)";
        else if (gpa >= 3.5) standing = "CUM LAUDE";
        else if (gpa >= 2.0) standing = "Good Standing";
        else if (gpa >= 1.0) standing = "Academic Probation";
        else                 standing = "Academic Suspension Risk";

        sb.append(String.format("  Current Academic Standing: %s\n", standing));
        sb.append("========================================================================\n");
        sb.append("  Audit status: SECURE AUDIT COMPLIANT | generated securely via GUI panel.\n");

        recordDisplayArea.setText(sb.toString());
    }

    // VIEW GRADE HISTORY (TAB 5)
    private void handleViewGradeHistoryAction(ActionEvent e) {
        String studentStr = (String) recordStudentCombo.getSelectedItem();
        if (studentStr == null || studentStr.startsWith("---")) {
            recordDisplayArea.setText("Please select a student above to audit grade history.");
            return;
        }

        String id = studentStr.split(" - ")[0].trim();
        Student student = CourseManagement.findStudentById(id);

        if (student == null) {
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("========================================================================\n");
        sb.append("                SECURE GRADE HISTORY TRANSACTION LOGS                 \n");
        sb.append("========================================================================\n");
        sb.append("  Student: ").append(student.getName()).append(" (ID: ").append(student.getId()).append(")\n");
        sb.append("------------------------------------------------------------------------\n\n");

        ArrayList<GradeRecord> history = student.getGradeHistory();
        if (history.isEmpty()) {
            sb.append("  No historical grading transactions logged for this student.\n");
        } else {
            for (GradeRecord rec : history) {
                sb.append("  ").append(rec.toString()).append("\n");
            }
        }
        sb.append("\n========================================================================\n");
        sb.append("  Audit logs are read-only and immutable. Integrity safe.\n");

        recordDisplayArea.setText(sb.toString());
    }

    // =========================================================================
    // REFRESH / DATA SYNCHRONIZATION
    // =========================================================================
    private void refreshAllData() {
        refreshStats();
        refreshCourseTable();
        refreshStudentTable();
        refreshComboBoxes();
        refreshLogArea();
        handleMasterStudentSelection(); // Force updates of active selected student sub-view
    }

    private void refreshStats() {
        totalCoursesLabel.setText(String.valueOf(CourseManagement.getCourses().size()));
        totalStudentsLabel.setText(String.valueOf(CourseManagement.getStudents().size()));
        totalEnrollmentsLabel.setText(String.valueOf(Course.getTotalEnrolledStudents()));

        // Count dean's list
        int deans = 0;
        for (Student s : CourseManagement.getStudents()) {
            if (s.calculateGPA() >= 3.7) deans++;
        }
        deansListLabel.setText(String.valueOf(deans));

        // Most popular course
        Course topCourse = null;
        for (Course c : CourseManagement.getCourses()) {
            if (topCourse == null || c.getCurrentEnrollment() > topCourse.getCurrentEnrollment()) {
                topCourse = c;
            }
        }
        if (topCourse != null && topCourse.getCurrentEnrollment() > 0) {
            topCourseLabel.setText(topCourse.getCourseCode() + " (" + topCourse.getCurrentEnrollment() + ")");
        } else {
            topCourseLabel.setText("N/A");
        }
    }

    private void refreshCourseTable() {
        courseTableModel.setRowCount(0);
        for (Course c : CourseManagement.getCourses()) {
            courseTableModel.addRow(new Object[]{
                    c.getCourseCode(),
                    c.getCourseName(),
                    c.getCurrentEnrollment(),
                    c.getMaxCapacity(),
                    c.getAvailableSlots()
            });
        }
    }

    private void refreshStudentTable() {
        studentTableModel.setRowCount(0);
        for (Student s : CourseManagement.getStudents()) {
            double gpa = s.calculateGPA();
            String gpaStr = (gpa >= 0) ? String.format("%.2f", gpa) : "N/A";
            studentTableModel.addRow(new Object[]{
                    s.getId(),
                    s.getName(),
                    s.getEnrollmentCount(),
                    gpaStr
            });
        }
    }

    private void refreshComboBoxes() {
        // Save current selections if any
        int masterSelIndex = masterStudentCombo.getSelectedIndex();
        int recordSelIndex = recordStudentCombo.getSelectedIndex();

        // Clear
        masterStudentCombo.removeAllItems();
        recordStudentCombo.removeAllItems();

        ArrayList<Student> students = CourseManagement.getStudents();

        if (students.isEmpty()) {
            masterStudentCombo.addItem("--- No Students Registered ---");
            recordStudentCombo.addItem("--- No Students Registered ---");
        } else {
            masterStudentCombo.addItem("--- Select Student ---");
            recordStudentCombo.addItem("--- Select Student ---");
            for (Student s : students) {
                String item = s.getId() + " - " + s.getName();
                masterStudentCombo.addItem(item);
                recordStudentCombo.addItem(item);
            }
        }

        // Restore selections if valid
        if (masterSelIndex >= 0 && masterSelIndex < masterStudentCombo.getItemCount()) masterStudentCombo.setSelectedIndex(masterSelIndex);
        if (recordSelIndex >= 0 && recordSelIndex < recordStudentCombo.getItemCount()) recordStudentCombo.setSelectedIndex(recordSelIndex);
    }

    private void refreshLogArea() {
        ArrayList<String> logs = SystemLogger.getEventLog();
        StringBuilder sb = new StringBuilder();
        for (int i = logs.size() - 1; i >= 0; i--) { // Newest first for dashboard preview
            sb.append(logs.get(i)).append("\n");
        }
        dashboardLogArea.setText(sb.toString());

        StringBuilder sbFull = new StringBuilder();
        for (String entry : logs) { // Chronological order for full audit tab
            sbFull.append(entry).append("\n");
        }
        fullLogArea.setText(sbFull.toString());
    }
}
