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
 * Staff Dashboard
 * Main interface for staff users
 */
public class StaffDashboard extends JFrame {
    private JPanel contentPanel;

    private StudentDAO studentDAO;
    private EmployeeDAO employeeDAO;
    private FeeDAO feeDAO;
    private EnrollmentDAO enrollmentDAO;
    private CourseDAO courseDAO;

    public StaffDashboard() {
        // Initialize DAOs
        studentDAO = new StudentDAO();
        employeeDAO = new EmployeeDAO();
        feeDAO = new FeeDAO();
        enrollmentDAO = new EnrollmentDAO();
        courseDAO = new CourseDAO();

        setTitle("Staff Dashboard - University Management System");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initializeComponents();
    }

    private void initializeComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(230, 126, 34));
        headerPanel.setPreferredSize(new Dimension(getWidth(), 70));
        headerPanel.setLayout(new BorderLayout());

        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        userInfoPanel.setOpaque(false);

        JLabel nameLabel = new JLabel("Staff: " + SessionManager.getInstance().getUserName());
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
        navigationPanel.setLayout(new GridLayout(5, 1, 0, 5));
        navigationPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));

        String[] menuItems = {
                "Dashboard",
                "Upload Fee Invoice",
                "Update Fee Status",
                "Enroll Student",
                "Update Information"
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
                button.setBackground(new Color(230, 126, 34));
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
            case "Upload Fee Invoice":
                loadUploadFeePanel();
                break;
            case "Update Fee Status":
                loadUpdateFeePanel();
                break;
            case "Enroll Student":
                loadEnrollStudentPanel();
                break;
            case "Update Information":
                loadUpdateInfoPanel();
                break;
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void loadDashboard() {
        JPanel dashboardPanel = new JPanel();
        dashboardPanel.setLayout(new BoxLayout(dashboardPanel, BoxLayout.Y_AXIS));
        dashboardPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Staff Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dashboardPanel.add(titleLabel);
        dashboardPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        JLabel infoLabel = new JLabel("Welcome to the Staff Dashboard. Use the menu to access various functions.");
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        infoLabel.setForeground(Color.GRAY);
        infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dashboardPanel.add(infoLabel);
        dashboardPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // Quick statistics
        List<Student> students = studentDAO.getAllStudents();
        List<Fee> allFees = feeDAO.getAllFees();

        JPanel statsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        statsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        statsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel studentsCard = createStatCard("Total Students", String.valueOf(students.size()),
                new Color(52, 152, 219));
        JPanel feesCard = createStatCard("Total Fee Records", String.valueOf(allFees.size()), new Color(46, 204, 113));

        statsPanel.add(studentsCard);
        statsPanel.add(feesCard);

        dashboardPanel.add(statsPanel);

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

    private void loadUploadFeePanel() {
        JPanel feePanel = new JPanel();
        feePanel.setLayout(new BoxLayout(feePanel, BoxLayout.Y_AXIS));
        feePanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Upload Fee Invoice");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        feePanel.add(titleLabel);
        feePanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Student ID
        JLabel stdIdLabel = new JLabel("Student ID:");
        stdIdLabel.setFont(new Font("Arial", Font.BOLD, 14));
        JTextField stdIdField = new JTextField();
        stdIdField.setMaximumSize(new Dimension(300, 30));

        // Fee Type
        JLabel typeLabel = new JLabel("Fee Type:");
        typeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        String[] feeTypes = { "Admission", "Tuition", "Exam", "Other" };
        JComboBox<String> typeComboBox = new JComboBox<>(feeTypes);
        typeComboBox.setMaximumSize(new Dimension(300, 30));

        // Amount
        JLabel amountLabel = new JLabel("Amount:");
        amountLabel.setFont(new Font("Arial", Font.BOLD, 14));
        JTextField amountField = new JTextField();
        amountField.setMaximumSize(new Dimension(300, 30));

        // Due Date
        JLabel dueDateLabel = new JLabel("Due Date (YYYY-MM-DD):");
        dueDateLabel.setFont(new Font("Arial", Font.BOLD, 14));
        JTextField dueDateField = new JTextField(LocalDate.now().plusMonths(1).toString());
        dueDateField.setMaximumSize(new Dimension(300, 30));

        // Submit Button
        JButton submitButton = new JButton("Upload Fee Invoice");
        submitButton.setFont(new Font("Arial", Font.BOLD, 14));
        submitButton.setBackground(new Color(46, 204, 113));
        submitButton.setForeground(Color.WHITE);
        submitButton.setFocusPainted(false);
        submitButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        submitButton.addActionListener(e -> {
            try {
                int stdId = Integer.parseInt(stdIdField.getText());
                String feeType = typeComboBox.getSelectedItem().toString();
                BigDecimal amount = new BigDecimal(amountField.getText());
                Date dueDate = Date.valueOf(dueDateField.getText());

                if (feeDAO.addFee(stdId, feeType, amount, dueDate)) {
                    JOptionPane.showMessageDialog(this, "Fee invoice uploaded successfully!", "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    stdIdField.setText("");
                    amountField.setText("");
                    dueDateField.setText(LocalDate.now().plusMonths(1).toString());
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to upload fee invoice!", "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        feePanel.add(stdIdLabel);
        feePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        feePanel.add(stdIdField);
        feePanel.add(Box.createRigidArea(new Dimension(0, 15)));
        feePanel.add(typeLabel);
        feePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        feePanel.add(typeComboBox);
        feePanel.add(Box.createRigidArea(new Dimension(0, 15)));
        feePanel.add(amountLabel);
        feePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        feePanel.add(amountField);
        feePanel.add(Box.createRigidArea(new Dimension(0, 15)));
        feePanel.add(dueDateLabel);
        feePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        feePanel.add(dueDateField);
        feePanel.add(Box.createRigidArea(new Dimension(0, 20)));
        feePanel.add(submitButton);

        contentPanel.add(new JScrollPane(feePanel), BorderLayout.CENTER);
    }

    private void loadUpdateFeePanel() {
        JPanel updateFeePanel = new JPanel(new BorderLayout());
        updateFeePanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Update Fee Status");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        updateFeePanel.add(titleLabel, BorderLayout.NORTH);

        List<Fee> fees = feeDAO.getAllFees();

        String[] columnNames = { "Fee ID", "Student ID", "Student Name", "Fee Type", "Amount", "Paid Amount", "Status",
                "Due Date" };
        Object[][] data = new Object[fees.size()][8];

        for (int i = 0; i < fees.size(); i++) {
            Fee fee = fees.get(i);
            data[i][0] = fee.getFeeId();
            data[i][1] = fee.getStdId();
            data[i][2] = fee.getStudentName();
            data[i][3] = fee.getFeeType();
            data[i][4] = fee.getAmount();
            data[i][5] = fee.getPaidAmount();
            data[i][6] = fee.getStatus();
            data[i][7] = fee.getDueDate();
        }

        JTable table = new JTable(data, columnNames);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        // Center align table headers
        ((javax.swing.table.DefaultTableCellRenderer) table.getTableHeader().getDefaultRenderer())
                .setHorizontalAlignment(SwingConstants.CENTER);

        // Center align table data
        javax.swing.table.DefaultTableCellRenderer centerRenderer = new javax.swing.table.DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row >= 0) {
                        handleUpdateFee(fees.get(row));
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);

        JLabel instructionLabel = new JLabel("Double-click on a row to update fee status");
        instructionLabel.setFont(new Font("Arial", Font.ITALIC, 13));
        instructionLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(instructionLabel, BorderLayout.NORTH);

        updateFeePanel.add(scrollPane, BorderLayout.CENTER);
        updateFeePanel.add(bottomPanel, BorderLayout.SOUTH);

        contentPanel.add(updateFeePanel);
    }

    private void handleUpdateFee(Fee fee) {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));

        panel.add(new JLabel("Paid Amount:"));
        JTextField paidField = new JTextField(fee.getPaidAmount().toString());
        panel.add(paidField);

        panel.add(new JLabel("Status:"));
        String[] statuses = { "Paid", "Pending", "Overdue" };
        JComboBox<String> statusComboBox = new JComboBox<>(statuses);
        statusComboBox.setSelectedItem(fee.getStatus());
        panel.add(statusComboBox);

        int result = JOptionPane.showConfirmDialog(this, panel, "Update Fee Status",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                BigDecimal paidAmount = new BigDecimal(paidField.getText());
                String status = statusComboBox.getSelectedItem().toString();

                if (feeDAO.updateFeeStatus(fee.getFeeId(), paidAmount, status)) {
                    JOptionPane.showMessageDialog(this, "Fee status updated successfully!", "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    loadUpdateFeePanel(); // Refresh
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update fee status!", "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadEnrollStudentPanel() {
        JPanel enrollPanel = new JPanel();
        enrollPanel.setLayout(new BoxLayout(enrollPanel, BoxLayout.Y_AXIS));
        enrollPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Enroll Student in Course");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        enrollPanel.add(titleLabel);
        enrollPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Student ID
        JLabel stdIdLabel = new JLabel("Student ID:");
        stdIdLabel.setFont(new Font("Arial", Font.BOLD, 14));
        JTextField stdIdField = new JTextField();
        stdIdField.setMaximumSize(new Dimension(300, 30));

        // Course Offering
        JLabel courseLabel = new JLabel("Course Offering:");
        courseLabel.setFont(new Font("Arial", Font.BOLD, 14));

        List<CourseOffering> offerings = courseDAO.getAllOfferings();
        JComboBox<String> courseComboBox = new JComboBox<>();
        for (CourseOffering offering : offerings) {
            courseComboBox.addItem(offering.getCourseId() + " - " + offering.getCourseCode() +
                    " | " + offering.getSemester() + " " + offering.getBatchYear() +
                    " | Section " + offering.getSecCode());
        }
        courseComboBox.setMaximumSize(new Dimension(500, 30));

        // Submit Button
        JButton submitButton = new JButton("Enroll Student");
        submitButton.setFont(new Font("Arial", Font.BOLD, 14));
        submitButton.setBackground(new Color(52, 152, 219));
        submitButton.setForeground(Color.WHITE);
        submitButton.setFocusPainted(false);
        submitButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        submitButton.addActionListener(e -> {
            try {
                int stdId = Integer.parseInt(stdIdField.getText());

                String selected = courseComboBox.getSelectedItem().toString();
                String[] parts = selected.split(" \\| ");
                int courseId = Integer.parseInt(parts[0].split(" - ")[0]);
                String[] semesterParts = parts[1].split(" ");
                String semester = semesterParts[0];
                int batchYear = Integer.parseInt(semesterParts[1]);
                String secCode = parts[2].split(" ")[1];

                if (enrollmentDAO.enrollStudent(stdId, courseId, semester, batchYear, secCode)) {
                    JOptionPane.showMessageDialog(this, "Student enrolled successfully!", "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    stdIdField.setText("");
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to enroll student! Check prerequisites or course capacity.", "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        enrollPanel.add(stdIdLabel);
        enrollPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        enrollPanel.add(stdIdField);
        enrollPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        enrollPanel.add(courseLabel);
        enrollPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        enrollPanel.add(courseComboBox);
        enrollPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        enrollPanel.add(submitButton);

        contentPanel.add(new JScrollPane(enrollPanel), BorderLayout.CENTER);
    }

    private void loadUpdateInfoPanel() {
        JPanel updateInfoPanel = new JPanel();
        updateInfoPanel.setLayout(new BoxLayout(updateInfoPanel, BoxLayout.Y_AXIS));
        updateInfoPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Update Contact Information");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        updateInfoPanel.add(titleLabel);
        updateInfoPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // User Type Selection
        JLabel typeLabel = new JLabel("User Type:");
        typeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        String[] userTypes = { "Student", "Employee" };
        JComboBox<String> typeComboBox = new JComboBox<>(userTypes);
        typeComboBox.setMaximumSize(new Dimension(200, 30));

        // User ID
        JLabel idLabel = new JLabel("User ID:");
        idLabel.setFont(new Font("Arial", Font.BOLD, 14));
        JTextField idField = new JTextField();
        idField.setMaximumSize(new Dimension(200, 30));

        // Load Button
        JButton loadButton = new JButton("Load Information");
        loadButton.setFont(new Font("Arial", Font.BOLD, 13));
        loadButton.setBackground(new Color(52, 152, 219));
        loadButton.setForeground(Color.WHITE);
        loadButton.setFocusPainted(false);
        loadButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Contact fields (initially hidden)
        JLabel contactLabel = new JLabel("Contact No:");
        contactLabel.setFont(new Font("Arial", Font.BOLD, 14));
        JTextField contactField = new JTextField();
        contactField.setMaximumSize(new Dimension(300, 30));

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Arial", Font.BOLD, 14));
        JTextField emailField = new JTextField();
        emailField.setMaximumSize(new Dimension(300, 30));

        JLabel addressLabel = new JLabel("Address:");
        addressLabel.setFont(new Font("Arial", Font.BOLD, 14));
        JTextArea addressArea = new JTextArea(3, 30);
        addressArea.setLineWrap(true);
        JScrollPane addressScroll = new JScrollPane(addressArea);
        addressScroll.setMaximumSize(new Dimension(300, 80));

        JButton updateButton = new JButton("Update Information");
        updateButton.setFont(new Font("Arial", Font.BOLD, 14));
        updateButton.setBackground(new Color(46, 204, 113));
        updateButton.setForeground(Color.WHITE);
        updateButton.setFocusPainted(false);
        updateButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Initially hide contact fields
        contactLabel.setVisible(false);
        contactField.setVisible(false);
        emailLabel.setVisible(false);
        emailField.setVisible(false);
        addressLabel.setVisible(false);
        addressScroll.setVisible(false);
        updateButton.setVisible(false);

        loadButton.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText());
                String userType = typeComboBox.getSelectedItem().toString();

                if ("Student".equals(userType)) {
                    Student student = studentDAO.getStudentById(id);
                    if (student != null) {
                        contactField.setText(student.getContactNo());
                        emailField.setText(student.getEmail());
                        addressArea.setText(student.getAddress());

                        contactLabel.setVisible(true);
                        contactField.setVisible(true);
                        emailLabel.setVisible(true);
                        emailField.setVisible(true);
                        addressLabel.setVisible(true);
                        addressScroll.setVisible(true);
                        updateButton.setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(StaffDashboard.this, "Student not found!", "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    Employee employee = employeeDAO.getEmployeeById(id);
                    if (employee != null) {
                        contactField.setText(employee.getContactNo());
                        emailField.setText(employee.getEmail());
                        addressArea.setText(employee.getAddress());

                        contactLabel.setVisible(true);
                        contactField.setVisible(true);
                        emailLabel.setVisible(true);
                        emailField.setVisible(true);
                        addressLabel.setVisible(true);
                        addressScroll.setVisible(true);
                        updateButton.setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(StaffDashboard.this, "Employee not found!", "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }

                updateInfoPanel.revalidate();
                updateInfoPanel.repaint();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(StaffDashboard.this, "Error: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        updateButton.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText());
                String userType = typeComboBox.getSelectedItem().toString();
                String contact = contactField.getText();
                String email = emailField.getText();
                String address = addressArea.getText();

                boolean success = false;
                if ("Student".equals(userType)) {
                    success = studentDAO.updateStudent(id, contact, email, address);
                } else {
                    success = employeeDAO.updateEmployee(id, contact, email, address);
                }

                if (success) {
                    JOptionPane.showMessageDialog(StaffDashboard.this, "Information updated successfully!", "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(StaffDashboard.this, "Failed to update information!", "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(StaffDashboard.this, "Error: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        updateInfoPanel.add(typeLabel);
        updateInfoPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        updateInfoPanel.add(typeComboBox);
        updateInfoPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        updateInfoPanel.add(idLabel);
        updateInfoPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        updateInfoPanel.add(idField);
        updateInfoPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        updateInfoPanel.add(loadButton);
        updateInfoPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        updateInfoPanel.add(contactLabel);
        updateInfoPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        updateInfoPanel.add(contactField);
        updateInfoPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        updateInfoPanel.add(emailLabel);
        updateInfoPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        updateInfoPanel.add(emailField);
        updateInfoPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        updateInfoPanel.add(addressLabel);
        updateInfoPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        updateInfoPanel.add(addressScroll);
        updateInfoPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        updateInfoPanel.add(updateButton);

        contentPanel.add(new JScrollPane(updateInfoPanel), BorderLayout.CENTER);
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
