package ui;

import dao.*;
import models.*;
import utils.SessionManager;
import ui.LoginFrame;

import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.*;

/**
 * Student Dashboard
 * Main interface for student users
 */
public class StudentDashboard extends JFrame {
    private JPanel contentPanel;
    private JLabel studentNameLabel;
    private JLabel studentIdLabel;

    private StudentDAO studentDAO;
    private AttendanceDAO attendanceDAO;
    private GradeDAO gradeDAO;
    private FeeDAO feeDAO;
    private AnnouncementDAO announcementDAO;
    private ClassScheduleDAO scheduleDAO;
    private EnrollmentDAO enrollmentDAO;

    public StudentDashboard() {
        // Initialize DAOs
        studentDAO = new StudentDAO();
        attendanceDAO = new AttendanceDAO();
        gradeDAO = new GradeDAO();
        feeDAO = new FeeDAO();
        announcementDAO = new AnnouncementDAO();
        scheduleDAO = new ClassScheduleDAO();
        enrollmentDAO = new EnrollmentDAO();

        setTitle("Student Dashboard - University Management System");
        setSize(1100, 600); // Increased width
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initializeComponents();
        loadDashboardData();
    }

    private void initializeComponents() {
        // Main container
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(142, 68, 173)); // Changed to purple
        headerPanel.setPreferredSize(new Dimension(getWidth(), 70));
        headerPanel.setLayout(new BorderLayout());

        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        userInfoPanel.setOpaque(false);

        studentNameLabel = new JLabel("Student: " + SessionManager.getInstance().getUserName());
        studentNameLabel.setFont(new Font("Arial", Font.BOLD, 18));
        studentNameLabel.setForeground(Color.WHITE);
        userInfoPanel.add(studentNameLabel);

        studentIdLabel = new JLabel("ID: " + SessionManager.getInstance().getUserId());
        studentIdLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        studentIdLabel.setForeground(Color.WHITE);
        userInfoPanel.add(studentIdLabel);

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
        navigationPanel.setLayout(new GridLayout(9, 1, 0, 5));
        navigationPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));

        String[] menuItems = {
                "Dashboard",
                "Profile",
                "Attendance",
                "Marks/Grades",
                "CGPA",
                "Announcements",
                "Fee Invoices",
                "Class Schedule"
        };

        for (String item : menuItems) {
            JButton menuButton = createMenuButton(item);
            navigationPanel.add(menuButton);
        }

        mainPanel.add(navigationPanel, BorderLayout.WEST);

        // Content Panel
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Minimal padding

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        add(mainPanel);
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
                button.setBackground(new Color(41, 128, 185));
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
                loadDashboardData();
                break;
            case "Profile":
                loadProfilePanel();
                break;
            case "Attendance":
                loadAttendancePanel();
                break;
            case "Marks/Grades":
                loadMarksPanel();
                break;
            case "CGPA":
                loadCGPAPanel();
                break;
            case "Announcements":
                loadAnnouncementsPanel();
                break;
            case "Fee Invoices":
                loadFeeInvoicesPanel();
                break;
            case "Class Schedule":
                loadSchedulePanel();
                break;
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void loadDashboardData() {
        JPanel dashboardPanel = new JPanel();
    dashboardPanel.setLayout(new BoxLayout(dashboardPanel, BoxLayout.Y_AXIS));
    dashboardPanel.setBackground(Color.WHITE);

    // Add Registration Section
    JPanel registerPanel = new JPanel();
    registerPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
    registerPanel.setBackground(Color.WHITE);

    JLabel registerLabel = new JLabel("Course Registration:");
    JTextField courseIdsField = new JTextField(15);
    courseIdsField.setToolTipText("Enter course IDs separated by commas (e.g., 3001,3002,3003)");
    
    JTextField semesterField = new JTextField(10);
    semesterField.setToolTipText("Enter semester (e.g., Fall 2024)");
    
    JButton registerButton = new JButton("Register & Calculate Fee");

    registerButton.addActionListener(e -> {
        try {
            int stdId = SessionManager.getInstance().getUserId();
            String courseIds = courseIdsField.getText().trim();
            String semester = semesterField.getText().trim();
            
            if (courseIds.isEmpty() || semester.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter course IDs and semester.", 
                    "Input Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Use FeeDAO's methods
            FeeDAO feeDAO = new FeeDAO();
            
            // First show fee estimate
            Map<String, Object> estimate = feeDAO.calculateEstimatedFee(stdId, courseIds);
            
            if ((boolean) estimate.get("success")) {
                BigDecimal estimatedFee = (BigDecimal) estimate.get("estimatedFee");
                
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Estimated Fee: $" + estimatedFee + 
                    "\nTotal Credits: " + estimate.get("totalCredits") +
                    "\n\nProceed with registration?",
                    "Fee Estimate",
                    JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    // Process registration
                    Object[] result = feeDAO.registerCoursesWithFee(stdId, courseIds, semester);
                    
                    BigDecimal totalFee = (BigDecimal) result[0];
                    String message = (String) result[1];
                    
                    if (message.contains("successful")) {
                        JOptionPane.showMessageDialog(this,
                            message + "\nTotal Fee: $" + totalFee,
                            "Registration Successful",
                            JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this,
                            message,
                            "Registration Failed",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this,
                    "Error calculating fee: " + estimate.get("error"),
                    "Calculation Error",
                    JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Registration error: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    });

    registerPanel.add(registerLabel);
    registerPanel.add(new JLabel("Course IDs:"));
    registerPanel.add(courseIdsField);
    registerPanel.add(new JLabel("Semester:"));
    registerPanel.add(semesterField);
    registerPanel.add(registerButton);

    dashboardPanel.add(Box.createRigidArea(new Dimension(0, 20)));
    dashboardPanel.add(registerPanel);
    dashboardPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        dashboardPanel.setLayout(new BoxLayout(dashboardPanel, BoxLayout.Y_AXIS));
        dashboardPanel.setBackground(Color.WHITE);
        

        // Title
        JLabel titleLabel = new JLabel("Dashboard Overview");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0)); // No border
        dashboardPanel.add(titleLabel);
        dashboardPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        int stdId = SessionManager.getInstance().getUserId();

        // Stats Panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        statsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        statsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        

        // Overall Attendance
        double attendancePercentage = attendanceDAO.getOverallAttendancePercentage(stdId);
        JPanel attendanceCard = createStatCard("Overall Attendance",
                String.format("%.1f%%", attendancePercentage), new Color(46, 204, 113));
        statsPanel.add(attendanceCard);

        // Current Semester GPA
        double gpa = gradeDAO.calculateGPA(stdId, "Fall", 2021); // You may want to get current semester dynamically
        JPanel gpaCard = createStatCard("Current Semester GPA",
                String.format("%.2f", gpa), new Color(52, 152, 219));
        statsPanel.add(gpaCard);

        // CGPA
        double cgpa = gradeDAO.calculateCGPA(stdId);
        JPanel cgpaCard = createStatCard("CGPA",
                String.format("%.2f", cgpa), new Color(155, 89, 182));
        statsPanel.add(cgpaCard);

        dashboardPanel.add(statsPanel);
        dashboardPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // Today's Schedule
        JLabel scheduleTitle = new JLabel("Today's Classes");
        scheduleTitle.setFont(new Font("Arial", Font.BOLD, 18));
        scheduleTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        dashboardPanel.add(scheduleTitle);
        dashboardPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        String dayOfWeek = LocalDate.now().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        List<ClassSchedule> todaySchedule = scheduleDAO.getTodayScheduleForStudent(stdId, dayOfWeek);

        JPanel scheduleListPanel = new JPanel();
        scheduleListPanel.setLayout(new BoxLayout(scheduleListPanel, BoxLayout.Y_AXIS));
        scheduleListPanel.setBackground(Color.WHITE);
        scheduleListPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (todaySchedule.isEmpty()) {
            JLabel noClassLabel = new JLabel("No classes scheduled for today.");
            noClassLabel.setForeground(Color.GRAY);
            scheduleListPanel.add(noClassLabel);
        } else {
            for (ClassSchedule schedule : todaySchedule) {
                JPanel classPanel = createClassCard(schedule);
                scheduleListPanel.add(classPanel);
                scheduleListPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }

        dashboardPanel.add(scheduleListPanel);

        contentPanel.add(new JScrollPane(dashboardPanel), BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 32));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createVerticalGlue());
        card.add(valueLabel);

        return card;
    }

    private JPanel createClassCard(ClassSchedule schedule) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(236, 240, 241));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55)); // Reduced from 70

        JLabel courseLabel = new JLabel(schedule.getCourseCode() + " - " + schedule.getCourseName());
        courseLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel timeLabel = new JLabel(schedule.getStartTime() + " - " + schedule.getEndTime() +
                " | Room: " + schedule.getRoomNumber());
        timeLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        timeLabel.setForeground(Color.GRAY);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(courseLabel);
        textPanel.add(timeLabel);

        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }

    private void loadProfilePanel() {
        JPanel profilePanel = new JPanel();
        profilePanel.setLayout(new BoxLayout(profilePanel, BoxLayout.Y_AXIS));
        profilePanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Student Profile");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT); // Centered
        profilePanel.add(titleLabel);
        profilePanel.add(Box.createRigidArea(new Dimension(0, 20)));

        int stdId = SessionManager.getInstance().getUserId();
        Student student = studentDAO.getStudentById(stdId);

        if (student != null) {
            String[][] profileData = {
                    { "Student ID", String.valueOf(student.getStdId()) },
                    { "Name", student.getFullName() },
                    { "Email", student.getEmail() },
                    { "Contact No", student.getContactNo() },
                    { "Address", student.getAddress() },
                    { "Gender", student.getGender() },
                    { "Date of Birth", student.getDateOfBirth().toString() },
                    { "Enrollment Date", student.getEnrollmentDate().toString() },
                    { "Batch Year", String.valueOf(student.getBatchYear()) },
                    { "Section", student.getSecCode() }
            };

            JPanel fieldsPanel = new JPanel(new GridLayout(profileData.length, 2, 10, 10));
            fieldsPanel.setBackground(Color.WHITE);
            fieldsPanel.setMaximumSize(new Dimension(700, profileData.length * 40));

            for (String[] row : profileData) {
                JLabel label = new JLabel(row[0] + ":");
                label.setFont(new Font("Arial", Font.BOLD, 14));

                JLabel value = new JLabel(row[1]);
                value.setFont(new Font("Arial", Font.PLAIN, 14));

                fieldsPanel.add(label);
                fieldsPanel.add(value);
            }

            profilePanel.add(fieldsPanel);
        }

        contentPanel.add(new JScrollPane(profilePanel), BorderLayout.CENTER);
    }

    private void loadAttendancePanel() {
        JPanel attendancePanel = new JPanel(new BorderLayout());
        attendancePanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Attendance Records");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        attendancePanel.add(titleLabel, BorderLayout.NORTH);

        int stdId = SessionManager.getInstance().getUserId();
        List<Enrollment> enrollments = enrollmentDAO.getActiveEnrollments(stdId);

        JPanel coursesPanel = new JPanel();
        coursesPanel.setLayout(new BoxLayout(coursesPanel, BoxLayout.Y_AXIS));
        coursesPanel.setBackground(Color.WHITE);

        for (Enrollment enrollment : enrollments) {
            Map<String, Object> stats = attendanceDAO.calculateAttendancePercentage(stdId, enrollment.getCourseId());

            JPanel courseCard = new JPanel(new BorderLayout());
            courseCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80)); // Reduced from 100
            courseCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                    BorderFactory.createEmptyBorder(12, 12, 12, 12)));
            courseCard.setBackground(new Color(245, 245, 245));

            JLabel courseLabel = new JLabel(enrollment.getCourseCode() + " - " + enrollment.getCourseName());
            courseLabel.setFont(new Font("Arial", Font.BOLD, 16));

            int total = (int) stats.getOrDefault("total", 0);
            int present = (int) stats.getOrDefault("present", 0);
            int absent = (int) stats.getOrDefault("absent", 0);
            double percentage = (double) stats.getOrDefault("percentage", 0.0);

            JLabel statsLabel = new JLabel(String.format(
                    "Present: %d | Absent: %d | Total: %d | Percentage: %.1f%%",
                    present, absent, total, percentage));
            statsLabel.setFont(new Font("Arial", Font.PLAIN, 14));

            JPanel textPanel = new JPanel();
            textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
            textPanel.setOpaque(false);
            textPanel.add(courseLabel);
            textPanel.add(statsLabel);

            courseCard.add(textPanel, BorderLayout.CENTER);

            coursesPanel.add(courseCard);
            coursesPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        attendancePanel.add(new JScrollPane(coursesPanel), BorderLayout.CENTER);
        contentPanel.add(attendancePanel);
    }

    private void loadMarksPanel() {
        JPanel marksPanel = new JPanel(new BorderLayout());
        marksPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Marks & Grades");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        marksPanel.add(titleLabel, BorderLayout.NORTH);

        int stdId = SessionManager.getInstance().getUserId();
        List<Grade> grades = gradeDAO.getGradesByStudent(stdId);

        String[] columnNames = { "Course Code", "Course Name", "Marks Obtained", "Total Marks", "Percentage", "Grade",
                "Credits", "Status" };
        Object[][] data = new Object[grades.size()][8];

        for (int i = 0; i < grades.size(); i++) {
            Grade grade = grades.get(i);
            data[i][0] = grade.getCourseCode();
            data[i][1] = grade.getCourseName();
            data[i][2] = grade.getMarksObtained();
            data[i][3] = grade.getTotalMarks();
            data[i][4] = String.format("%.1f%%", grade.getPercentage());
            data[i][5] = grade.getGradeLetter();
            data[i][6] = grade.getCredits();
            data[i][7] = grade.getStatus();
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
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(table);
        marksPanel.add(scrollPane, BorderLayout.CENTER);

        contentPanel.add(marksPanel);
    }

    private void loadCGPAPanel() {
        JPanel cgpaPanel = new JPanel(new BorderLayout());
        cgpaPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("CGPA - Semester Wise");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        cgpaPanel.add(titleLabel, BorderLayout.NORTH);

        int stdId = SessionManager.getInstance().getUserId();
        List<Object[]> semesterGPAs = gradeDAO.getSemesterWiseGPA(stdId);
        double cgpa = gradeDAO.calculateCGPA(stdId);

        String[] columnNames = { "Semester", "Academic Year", "GPA", "Credits" };
        Object[][] data = new Object[semesterGPAs.size()][4];

        for (int i = 0; i < semesterGPAs.size(); i++) {
            data[i] = semesterGPAs.get(i);
        }

        JTable table = new JTable(data, columnNames);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setRowHeight(35);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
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

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(Color.WHITE);
        JLabel cgpaLabel = new JLabel("Overall CGPA: " + String.format("%.2f", cgpa));
        cgpaLabel.setFont(new Font("Arial", Font.BOLD, 20));
        cgpaLabel.setForeground(new Color(41, 128, 185));
        bottomPanel.add(cgpaLabel);

        cgpaPanel.add(scrollPane, BorderLayout.CENTER);
        cgpaPanel.add(bottomPanel, BorderLayout.SOUTH);

        contentPanel.add(cgpaPanel);
    }

    private void loadAnnouncementsPanel() {
        JPanel announcementsPanel = new JPanel(new BorderLayout());
        announcementsPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Announcements");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        announcementsPanel.add(titleLabel, BorderLayout.NORTH);

        Student student = studentDAO.getStudentById(SessionManager.getInstance().getUserId());
        List<Announcement> announcements = announcementDAO.getAnnouncementsByAudience(
                "Students", student.getDeptId(), student.getBatchYear());

        JPanel announcementsList = new JPanel();
        announcementsList.setLayout(new BoxLayout(announcementsList, BoxLayout.Y_AXIS));
        announcementsList.setBackground(Color.WHITE);

        for (Announcement announcement : announcements) {
            JPanel card = createAnnouncementCard(announcement);
            announcementsList.add(card);
            announcementsList.add(Box.createRigidArea(new Dimension(0, 15)));
        }

        announcementsPanel.add(new JScrollPane(announcementsList), BorderLayout.CENTER);
        contentPanel.add(announcementsPanel);
    }

    private JPanel createAnnouncementCard(Announcement announcement) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(52, 152, 219), 2),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        card.setBackground(new Color(245, 248, 250));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        JLabel titleLabel = new JLabel(announcement.getTitle());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel contentLabel = new JLabel("<html>" + announcement.getContent() + "</html>");
        contentLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        contentLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel metaLabel = new JLabel(
                "Type: " + announcement.getAnnouncementType() + " | Posted: " + announcement.getPostDate());
        metaLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        metaLabel.setForeground(Color.GRAY);
        metaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(contentLabel);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(metaLabel);

        return card;
    }
private void loadFeeInvoicesPanel() {
    JPanel feePanel = new JPanel(new BorderLayout());
    feePanel.setBackground(Color.WHITE);

    JLabel titleLabel = new JLabel("Fee Invoices");
    titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
    titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
    feePanel.add(titleLabel, BorderLayout.NORTH);

    int stdId = SessionManager.getInstance().getUserId();
    List<Fee> fees = feeDAO.getFeesByStudent(stdId);

    String[] columnNames = { "Fee ID", "Fee Type", "Amount", "Paid Amount", "Due Date", "Payment Date", "Status",
            "Action" };
    Object[][] data = new Object[fees.size()][8];

    for (int i = 0; i < fees.size(); i++) {
        Fee fee = fees.get(i);
        data[i][0] = fee.getFeeId();
        data[i][1] = fee.getFeeType();
        data[i][2] = fee.getAmount();
        data[i][3] = fee.getPaidAmount();
        data[i][4] = fee.getDueDate();
        data[i][5] = fee.getPaymentDate() != null ? fee.getPaymentDate() : "N/A";
        data[i][6] = fee.getStatus();
        data[i][7] = "Pay";
    }

    JTable table = new JTable(data, columnNames) {
        // Override to add color highlighting for overdue fees
        @Override
        public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
            Component c = super.prepareRenderer(renderer, row, column);
            
            // Get status from column 6 (Status column)
            String status = (String) getValueAt(row, 6);
            
            if ("Overdue".equals(status)) {
                c.setForeground(Color.RED);
                c.setFont(c.getFont().deriveFont(Font.BOLD));
            } else if ("Paid".equals(status)) {
                c.setForeground(new Color(0, 150, 0)); // Green
            } else if ("Pending".equals(status)) {
                c.setForeground(Color.ORANGE.darker());
            }
            
            return c;
        }
    };
    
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

    // Add button click handler for Pay button
    table.addMouseListener(new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
            int row = table.rowAtPoint(e.getPoint());
            int col = table.columnAtPoint(e.getPoint());

            if (col == 7 && row >= 0) { // Pay button column
                handleFeePayment(fees.get(row));
            }
        }
    });

    JScrollPane scrollPane = new JScrollPane(table);
    feePanel.add(scrollPane, BorderLayout.CENTER);

    contentPanel.add(feePanel);
}

    private void handleFeePayment(Fee fee) {
        if (fee.isPaid()) {
            JOptionPane.showMessageDialog(this, "This fee has already been paid!", "Payment Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String input = JOptionPane.showInputDialog(this,
                "Enter payment amount (Remaining: " + fee.getRemainingAmount() + "):",
                "Pay Fee",
                JOptionPane.QUESTION_MESSAGE);

        if (input != null && !input.trim().isEmpty()) {
            try {
                java.math.BigDecimal amount = new java.math.BigDecimal(input);

                if (feeDAO.submitPayment(fee.getFeeId(), amount)) {
                    JOptionPane.showMessageDialog(this, "Payment submitted successfully!", "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    loadFeeInvoicesPanel(); // Refresh
                } else {
                    JOptionPane.showMessageDialog(this, "Payment failed! Please try again.", "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadSchedulePanel() {
        JPanel schedulePanel = new JPanel(new BorderLayout());
        schedulePanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Class Schedule");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        schedulePanel.add(titleLabel, BorderLayout.NORTH);

        int stdId = SessionManager.getInstance().getUserId();
        List<ClassSchedule> schedules = scheduleDAO.getScheduleByStudent(stdId);

        String[] columnNames = { "Day", "Time", "Course Code", "Course Name", "Room", "Type", "Faculty" };
        Object[][] data = new Object[schedules.size()][7];

        for (int i = 0; i < schedules.size(); i++) {
            ClassSchedule schedule = schedules.get(i);
            data[i][0] = schedule.getDayOfWeek();
            data[i][1] = schedule.getStartTime() + " - " + schedule.getEndTime();
            data[i][2] = schedule.getCourseCode();
            data[i][3] = schedule.getCourseName();
            data[i][4] = schedule.getRoomNumber();
            data[i][5] = schedule.getClassType();
            data[i][6] = schedule.getFacultyName();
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
