package ui;

import dao.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import models.*;
import utils.SessionManager;

/**
 * Faculty Dashboard
 * Main interface for faculty users
 */
public class FacultyDashboard extends JFrame {
    private JPanel contentPanel;
    private CourseDAO courseDAO;
    private AttendanceDAO attendanceDAO;
    private GradeDAO gradeDAO;
    private AnnouncementDAO announcementDAO;
    private ClassScheduleDAO scheduleDAO;
    private EnrollmentDAO enrollmentDAO;

    public FacultyDashboard() {
        // Initialize DAOs
        courseDAO = new CourseDAO();
        attendanceDAO = new AttendanceDAO();
        gradeDAO = new GradeDAO();
        announcementDAO = new AnnouncementDAO();
        scheduleDAO = new ClassScheduleDAO();
        enrollmentDAO = new EnrollmentDAO();

        setTitle("Faculty Dashboard - University Management System");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initializeComponents();
    }

    private void initializeComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(142, 68, 173));
        headerPanel.setPreferredSize(new Dimension(getWidth(), 70));
        headerPanel.setLayout(new BorderLayout());

        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        userInfoPanel.setOpaque(false);

        JLabel nameLabel = new JLabel("Faculty: " + SessionManager.getInstance().getUserName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 18));
        nameLabel.setForeground(Color.WHITE);
        userInfoPanel.add(nameLabel);

        JLabel idLabel = new JLabel("ID: " + SessionManager.getInstance().getUserId());
        idLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        idLabel.setForeground(Color.WHITE);
        userInfoPanel.add(idLabel);

        headerPanel.add(userInfoPanel, BorderLayout.WEST);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Arial", Font.BOLD, 12));
        logoutButton.setBackground(new Color(231, 76, 60));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> logout());

        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 25));
        logoutPanel.setOpaque(false);
        logoutPanel.add(logoutButton);
        headerPanel.add(logoutPanel, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Left Navigation Panel
        JPanel navigationPanel = new JPanel();
        navigationPanel.setBackground(new Color(44, 62, 80));
        navigationPanel.setPreferredSize(new Dimension(180, getHeight()));
        navigationPanel.setLayout(new GridLayout(6, 1, 0, 5));
        navigationPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));

        String[] menuItems = {
                "Dashboard",
                "Mark Attendance",
                "Set Grades",
                "Post Announcement",
                "My Schedule",
                "My Courses"
        };

        for (String item : menuItems) {
            JButton menuButton = createMenuButton(item);
            navigationPanel.add(menuButton);
        }

        mainPanel.add(navigationPanel, BorderLayout.WEST);

        // Content Panel
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        add(mainPanel);
        loadDashboard();
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setBackground(new Color(52, 73, 94));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(142, 68, 173));
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(52, 73, 94));
            }
        });

        button.addActionListener(e -> handleMenuSelection(text));

        return button;
    }

    private void handleMenuSelection(String menuItem) {
        contentPanel.removeAll();

        switch (menuItem) {
            case "Dashboard":
                loadDashboard();
                break;
            case "Mark Attendance":
                loadMarkAttendancePanel();
                break;
            case "Set Grades":
                loadSetGradesPanel();
                break;
            case "Post Announcement":
                loadPostAnnouncementPanel();
                break;
            case "My Schedule":
                loadSchedulePanel();
                break;
            case "My Courses":
                loadMyCoursesPanel();
                break;
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void loadDashboard() {
        JPanel dashboardPanel = new JPanel();
        dashboardPanel.setLayout(new BoxLayout(dashboardPanel, BoxLayout.Y_AXIS));
        dashboardPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Faculty Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dashboardPanel.add(titleLabel);
        dashboardPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        int empId = SessionManager.getInstance().getUserId();
        List<CourseOffering> offerings = courseDAO.getOfferingsByFaculty(empId);

        JLabel coursesLabel = new JLabel("My Courses (" + offerings.size() + ")");
        coursesLabel.setFont(new Font("Arial", Font.BOLD, 18));
        coursesLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dashboardPanel.add(coursesLabel);
        dashboardPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        for (CourseOffering offering : offerings) {
            JPanel courseCard = createCourseCard(offering);
            dashboardPanel.add(courseCard);
            dashboardPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        contentPanel.add(new JScrollPane(dashboardPanel), BorderLayout.CENTER);
    }

    private JPanel createCourseCard(CourseOffering offering) {
        JPanel card = new JPanel(new BorderLayout());
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(142, 68, 173), 2),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        card.setBackground(new Color(245, 245, 250));

        JLabel courseLabel = new JLabel(offering.getCourseCode() + " - " + offering.getCourseName());
        courseLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel detailsLabel = new JLabel(offering.getSemester() + " " + offering.getBatchYear() +
                " | Section: " + offering.getSecCode() +
                " | Students: " + offering.getCurrentStudents() + "/" + offering.getMaxStudents());
        detailsLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        detailsLabel.setForeground(Color.GRAY);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(courseLabel);
        textPanel.add(detailsLabel);

        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }

    private void loadMarkAttendancePanel() {
        JPanel attendancePanel = new JPanel(new BorderLayout());
        attendancePanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Mark Attendance");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        attendancePanel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Course Selection
        JLabel courseLabel = new JLabel("Select Course:");
        courseLabel.setFont(new Font("Arial", Font.BOLD, 14));
        courseLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        int empId = SessionManager.getInstance().getUserId();
        List<CourseOffering> offerings = courseDAO.getOfferingsByFaculty(empId);

        JComboBox<String> courseComboBox = new JComboBox<>();
        for (CourseOffering offering : offerings) {
            courseComboBox.addItem(offering.getCourseId() + " - " + offering.getCourseCode() +
                    " - " + offering.getSemester() + " " + offering.getBatchYear());
        }
        courseComboBox.setMaximumSize(new Dimension(500, 30));
        courseComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Date Selection
        JLabel dateLabel = new JLabel("Date:");
        dateLabel.setFont(new Font("Arial", Font.BOLD, 14));
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField dateField = new JTextField(LocalDate.now().toString());
        dateField.setMaximumSize(new Dimension(200, 30));
        dateField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton loadStudentsButton = new JButton("Load Students");
        loadStudentsButton.setFont(new Font("Arial", Font.BOLD, 13));
        loadStudentsButton.setBackground(new Color(52, 152, 219));
        loadStudentsButton.setForeground(Color.WHITE);
        loadStudentsButton.setFocusPainted(false);
        loadStudentsButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        formPanel.add(courseLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        formPanel.add(courseComboBox);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        formPanel.add(dateLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        formPanel.add(dateField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        formPanel.add(loadStudentsButton);

        JPanel studentsPanel = new JPanel();
        studentsPanel.setLayout(new BoxLayout(studentsPanel, BoxLayout.Y_AXIS));
        studentsPanel.setBackground(Color.WHITE);

        loadStudentsButton.addActionListener(e -> {
            if (courseComboBox.getSelectedItem() != null) {
                String selected = courseComboBox.getSelectedItem().toString();
                int courseId = Integer.parseInt(selected.split(" - ")[0]);
                String semester = selected.split(" - ")[2].split(" ")[0];
                int batchYear = Integer.parseInt(selected.split(" ")[selected.split(" ").length - 1]);

                studentsPanel.removeAll();

                List<Enrollment> enrollments = enrollmentDAO.getEnrollmentsByCourse(courseId, semester, batchYear);

                JLabel studentsTitle = new JLabel("Students Enrolled:");
                studentsTitle.setFont(new Font("Arial", Font.BOLD, 16));
                studentsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
                studentsPanel.add(studentsTitle);
                studentsPanel.add(Box.createRigidArea(new Dimension(0, 10)));

                ButtonGroup[] statusGroups = new ButtonGroup[enrollments.size()];

                for (int i = 0; i < enrollments.size(); i++) {
                    Enrollment enrollment = enrollments.get(i);
                    JPanel studentRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
                    studentRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
                    studentRow.setBackground(new Color(245, 245, 245));

                    JLabel nameLabel = new JLabel(enrollment.getStudentName() + " (ID: " + enrollment.getStdId() + ")");
                    nameLabel.setPreferredSize(new Dimension(250, 25));
                    nameLabel.setFont(new Font("Arial", Font.PLAIN, 13));

                    statusGroups[i] = new ButtonGroup();
                    JRadioButton presentBtn = new JRadioButton("Present");
                    JRadioButton absentBtn = new JRadioButton("Absent");
                    JRadioButton leaveBtn = new JRadioButton("Leave");

                    presentBtn.setSelected(true);
                    statusGroups[i].add(presentBtn);
                    statusGroups[i].add(absentBtn);
                    statusGroups[i].add(leaveBtn);

                    studentRow.add(nameLabel);
                    studentRow.add(presentBtn);
                    studentRow.add(absentBtn);
                    studentRow.add(leaveBtn);

                    studentsPanel.add(studentRow);
                    studentsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
                }

                JButton submitButton = new JButton("Submit Attendance");
                submitButton.setFont(new Font("Arial", Font.BOLD, 14));
                submitButton.setBackground(new Color(46, 204, 113));
                submitButton.setForeground(Color.WHITE);
                submitButton.setFocusPainted(false);
                submitButton.setAlignmentX(Component.LEFT_ALIGNMENT);

                submitButton.addActionListener(evt -> {
                    try {
                        Date attendanceDate = Date.valueOf(dateField.getText());

                        for (int i = 0; i < enrollments.size(); i++) {
                            Enrollment enrollment = enrollments.get(i);
                            String status = "Present";

                            JPanel studentRow = (JPanel) studentsPanel.getComponent(i * 2 + 2); // Skip title and
                                                                                                // spacing
                            Component[] components = studentRow.getComponents();

                            for (Component comp : components) {
                                if (comp instanceof JRadioButton && ((JRadioButton) comp).isSelected()) {
                                    status = ((JRadioButton) comp).getText();
                                }
                            }

                            attendanceDAO.markAttendance(enrollment.getStdId(), courseId, semester,
                                    attendanceDate, status, "");
                        }

                        JOptionPane.showMessageDialog(FacultyDashboard.this,
                                "Attendance marked successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                        studentsPanel.removeAll();
                        studentsPanel.revalidate();
                        studentsPanel.repaint();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(FacultyDashboard.this,
                                "Error marking attendance: " + ex.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                });

                studentsPanel.add(Box.createRigidArea(new Dimension(0, 15)));
                studentsPanel.add(submitButton);

                studentsPanel.revalidate();
                studentsPanel.repaint();
            }
        });

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(studentsPanel), BorderLayout.CENTER);

        attendancePanel.add(mainPanel, BorderLayout.CENTER);
        contentPanel.add(attendancePanel);
    }

    private void loadSetGradesPanel() {
        JPanel gradesPanel = new JPanel(new BorderLayout());
        gradesPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Set Grades");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        gradesPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Course Selection
        JLabel courseLabel = new JLabel("Select Course:");
        courseLabel.setFont(new Font("Arial", Font.BOLD, 14));

        int empId = SessionManager.getInstance().getUserId();
        List<CourseOffering> offerings = courseDAO.getOfferingsByFaculty(empId);

        JComboBox<String> courseComboBox = new JComboBox<>();
        for (CourseOffering offering : offerings) {
            courseComboBox.addItem(offering.getCourseId() + " - " + offering.getCourseCode() +
                    " | " + offering.getSemester() + " " + offering.getBatchYear());
        }
        courseComboBox.setMaximumSize(new Dimension(500, 30));

        JButton loadStudentsButton = new JButton("Load Students");
        loadStudentsButton.setFont(new Font("Arial", Font.BOLD, 13));
        loadStudentsButton.setBackground(new Color(52, 152, 219));
        loadStudentsButton.setForeground(Color.WHITE);
        loadStudentsButton.setFocusPainted(false);

        formPanel.add(courseLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        formPanel.add(courseComboBox);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        formPanel.add(loadStudentsButton);

        JPanel studentsGradesPanel = new JPanel();
        studentsGradesPanel.setLayout(new BoxLayout(studentsGradesPanel, BoxLayout.Y_AXIS));
        studentsGradesPanel.setBackground(Color.WHITE);

        loadStudentsButton.addActionListener(e -> {
            if (courseComboBox.getSelectedItem() != null) {
                String selected = courseComboBox.getSelectedItem().toString();
                int courseId = Integer.parseInt(selected.split(" - ")[0]);
                String[] parts = selected.split(" \\| ")[1].split(" ");
                String semester = parts[0];
                int batchYear = Integer.parseInt(parts[1]);

                studentsGradesPanel.removeAll();

                List<Enrollment> enrollments = enrollmentDAO.getEnrollmentsByCourse(courseId, semester, batchYear);
                Course course = courseDAO.getCourseById(courseId);

                JLabel studentsTitle = new JLabel("Enter Grades for Students:");
                studentsTitle.setFont(new Font("Arial", Font.BOLD, 16));
                studentsGradesPanel.add(studentsTitle);
                studentsGradesPanel.add(Box.createRigidArea(new Dimension(0, 10)));

                JTextField[] marksFields = new JTextField[enrollments.size()];

                for (int i = 0; i < enrollments.size(); i++) {
                    Enrollment enrollment = enrollments.get(i);
                    JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
                    row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
                    row.setBackground(new Color(245, 245, 245));

                    JLabel nameLabel = new JLabel(enrollment.getStudentName() + " (ID: " + enrollment.getStdId() + ")");
                    nameLabel.setPreferredSize(new Dimension(250, 25));

                    JLabel marksLabel = new JLabel("Marks (out of 100):");
                    marksFields[i] = new JTextField(10);

                    row.add(nameLabel);
                    row.add(marksLabel);
                    row.add(marksFields[i]);

                    studentsGradesPanel.add(row);
                    studentsGradesPanel.add(Box.createRigidArea(new Dimension(0, 5)));
                }

                JButton submitButton = new JButton("Submit Grades");
                submitButton.setFont(new Font("Arial", Font.BOLD, 14));
                submitButton.setBackground(new Color(46, 204, 113));
                submitButton.setForeground(Color.WHITE);
                submitButton.setFocusPainted(false);

                submitButton.addActionListener(evt -> {
                    try {
                        for (int i = 0; i < enrollments.size(); i++) {
                            if (!marksFields[i].getText().trim().isEmpty()) {
                                BigDecimal marks = new BigDecimal(marksFields[i].getText());
                                BigDecimal totalMarks = new BigDecimal(100);

                                gradeDAO.addGrade(enrollments.get(i).getStdId(), courseId, semester,
                                        batchYear, marks, totalMarks, course.getCredits(), empId);
                            }
                        }

                        JOptionPane.showMessageDialog(FacultyDashboard.this,
                                "Grades submitted successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                        studentsGradesPanel.removeAll();
                        studentsGradesPanel.revalidate();
                        studentsGradesPanel.repaint();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(FacultyDashboard.this,
                                "Error submitting grades: " + ex.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                });

                studentsGradesPanel.add(Box.createRigidArea(new Dimension(0, 15)));
                studentsGradesPanel.add(submitButton);

                studentsGradesPanel.revalidate();
                studentsGradesPanel.repaint();
            }
        });

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(studentsGradesPanel), BorderLayout.CENTER);

        gradesPanel.add(mainPanel, BorderLayout.CENTER);
        contentPanel.add(gradesPanel);
    }

    private void loadPostAnnouncementPanel() {
        JPanel announcementPanel = new JPanel();
        announcementPanel.setLayout(new BoxLayout(announcementPanel, BoxLayout.Y_AXIS));
        announcementPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Post New Announcement");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        announcementPanel.add(titleLabel);
        announcementPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Title
        JLabel titleFieldLabel = new JLabel("Title:");
        titleFieldLabel.setFont(new Font("Arial", Font.BOLD, 14));
        JTextField titleField = new JTextField();
        titleField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        // Content
        JLabel contentLabel = new JLabel("Content:");
        contentLabel.setFont(new Font("Arial", Font.BOLD, 14));
        JTextArea contentArea = new JTextArea(5, 40);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        // Type
        JLabel typeLabel = new JLabel("Type:");
        typeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        String[] types = { "General", "Academic", "Event" };
        JComboBox<String> typeComboBox = new JComboBox<>(types);
        typeComboBox.setMaximumSize(new Dimension(200, 30));

        // Target Audience
        JLabel audienceLabel = new JLabel("Target Audience:");
        audienceLabel.setFont(new Font("Arial", Font.BOLD, 14));
        String[] audiences = { "Students", "Employees", "All" };
        JComboBox<String> audienceComboBox = new JComboBox<>(audiences);
        audienceComboBox.setMaximumSize(new Dimension(200, 30));

        // Batch Year (optional)
        JLabel batchLabel = new JLabel("Batch Year (optional, leave 0 for all):");
        batchLabel.setFont(new Font("Arial", Font.BOLD, 14));
        JTextField batchField = new JTextField("0");
        batchField.setMaximumSize(new Dimension(200, 30));

        // Expiry Date
        JLabel expiryLabel = new JLabel("Expiry Date (YYYY-MM-DD):");
        expiryLabel.setFont(new Font("Arial", Font.BOLD, 14));
        JTextField expiryField = new JTextField(LocalDate.now().plusMonths(1).toString());
        expiryField.setMaximumSize(new Dimension(200, 30));

        // Submit Button
        JButton submitButton = new JButton("Post Announcement");
        submitButton.setFont(new Font("Arial", Font.BOLD, 14));
        submitButton.setBackground(new Color(46, 204, 113));
        submitButton.setForeground(Color.WHITE);
        submitButton.setFocusPainted(false);
        submitButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        submitButton.addActionListener(e -> {
            try {
                String title = titleField.getText().trim();
                String content = contentArea.getText().trim();
                String type = typeComboBox.getSelectedItem().toString();
                String audience = audienceComboBox.getSelectedItem().toString();
                int batchYear = Integer.parseInt(batchField.getText());
                Date expiryDate = Date.valueOf(expiryField.getText());
                int empId = SessionManager.getInstance().getUserId();
                int deptId = SessionManager.getInstance().getDeptId();

                if (title.isEmpty() || content.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Title and content are required!", "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (announcementDAO.createAnnouncement(title, content, type, audience, batchYear, deptId, empId,
                        expiryDate)) {
                    JOptionPane.showMessageDialog(this, "Announcement posted successfully!", "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    titleField.setText("");
                    contentArea.setText("");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to post announcement!", "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        announcementPanel.add(titleFieldLabel);
        announcementPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        announcementPanel.add(titleField);
        announcementPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        announcementPanel.add(contentLabel);
        announcementPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        announcementPanel.add(contentScroll);
        announcementPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        announcementPanel.add(typeLabel);
        announcementPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        announcementPanel.add(typeComboBox);
        announcementPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        announcementPanel.add(audienceLabel);
        announcementPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        announcementPanel.add(audienceComboBox);
        announcementPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        announcementPanel.add(batchLabel);
        announcementPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        announcementPanel.add(batchField);
        announcementPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        announcementPanel.add(expiryLabel);
        announcementPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        announcementPanel.add(expiryField);
        announcementPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        announcementPanel.add(submitButton);

        contentPanel.add(new JScrollPane(announcementPanel), BorderLayout.CENTER);
    }

    private void loadSchedulePanel() {
        JPanel schedulePanel = new JPanel(new BorderLayout());
        schedulePanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("My Class Schedule");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        schedulePanel.add(titleLabel, BorderLayout.NORTH);

        int empId = SessionManager.getInstance().getUserId();
        List<ClassSchedule> schedules = scheduleDAO.getScheduleByFaculty(empId);

        String[] columnNames = { "Day", "Time", "Course Code", "Course Name", "Room", "Type" };
        Object[][] data = new Object[schedules.size()][6];

        for (int i = 0; i < schedules.size(); i++) {
            ClassSchedule schedule = schedules.get(i);
            data[i][0] = schedule.getDayOfWeek();
            data[i][1] = schedule.getStartTime() + " - " + schedule.getEndTime();
            data[i][2] = schedule.getCourseCode();
            data[i][3] = schedule.getCourseName();
            data[i][4] = schedule.getRoomNumber();
            data[i][5] = schedule.getClassType();
        }

        JTable table = new JTable(data, columnNames);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        // Center align table headers
        ((javax.swing.table.DefaultTableCellRenderer) table.getTableHeader().getDefaultRenderer())
                .setHorizontalAlignment(SwingConstants.CENTER);

        // Center align table data
        javax.swing.table.DefaultTableCellRenderer centerRenderer = new javax.swing.table.DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        schedulePanel.add(scrollPane, BorderLayout.CENTER);

        contentPanel.add(schedulePanel);
    }

    private void loadMyCoursesPanel() {
        JPanel coursesPanel = new JPanel(new BorderLayout());
        coursesPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("My Courses");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        coursesPanel.add(titleLabel, BorderLayout.NORTH);

        int empId = SessionManager.getInstance().getUserId();
        List<CourseOffering> offerings = courseDAO.getOfferingsByFaculty(empId);

        String[] columnNames = { "Course Code", "Course Name", "Semester", "Year", "Section", "Students",
                "Max Students" };
        Object[][] data = new Object[offerings.size()][7];

        for (int i = 0; i < offerings.size(); i++) {
            CourseOffering offering = offerings.get(i);
            data[i][0] = offering.getCourseCode();
            data[i][1] = offering.getCourseName();
            data[i][2] = offering.getSemester();
            data[i][3] = offering.getBatchYear();
            data[i][4] = offering.getSecCode();
            data[i][5] = offering.getCurrentStudents();
            data[i][6] = offering.getMaxStudents();
        }

        JTable table = new JTable(data, columnNames);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(table);
        coursesPanel.add(scrollPane, BorderLayout.CENTER);

        contentPanel.add(coursesPanel);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            SessionManager.getInstance().clearSession();
            this.dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
