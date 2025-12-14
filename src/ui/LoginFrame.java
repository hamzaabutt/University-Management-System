package ui;

import dao.*;
import models.*;
import utils.DatabaseConnection;
import utils.SessionManager;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class LoginFrame extends JFrame {
    private JComboBox<String> roleComboBox;
    private JTextField idField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private BufferedImage backgroundImage;

    public LoginFrame() {
        setTitle("University Management System - Login");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Load background image
        try {
            backgroundImage = ImageIO.read(new File("src/ui/background.png"));
        } catch (Exception e) {
            System.out.println("Background image not found, using gradient instead");
        }

        initializeComponents();
    }

    private void initializeComponents() {
        // Main panel with background image
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                if (backgroundImage != null) {
                    // Draw background image
                    g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                    // Add dark overlay for better contrast
                    g2d.setColor(new Color(0, 0, 0, 60));
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                } else {
                    // Fallback gradient background
                    GradientPaint gp = new GradientPaint(0, 0, new Color(67, 97, 238),
                            0, getHeight(), new Color(109, 213, 237));
                    g2d.setPaint(gp);
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        mainPanel.setLayout(null);

        // Modern login panel with glassmorphism effect
        JPanel loginPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Glassmorphism background
                g2d.setColor(new Color(255, 255, 255, 180));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                // Border
                g2d.setColor(new Color(255, 255, 255, 100));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 20, 20);
            }
        };
        loginPanel.setOpaque(false);
        loginPanel.setLayout(null);
        loginPanel.setBounds(300, 100, 300, 330);

        // Title with icon/logo styling
        JLabel titleLabel = new JLabel("UMS");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
        titleLabel.setForeground(new Color(41, 128, 185));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBounds(0, 20, 300, 50);
        loginPanel.add(titleLabel);

        // Subtitle
        JLabel subtitleLabel = new JLabel("University Management System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(70, 70, 70));
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        subtitleLabel.setBounds(0, 70, 300, 20);
        loginPanel.add(subtitleLabel);

        // Role selection with modern styling
        JLabel roleLabel = new JLabel("Login as");
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        roleLabel.setForeground(new Color(80, 80, 80));
        roleLabel.setBounds(40, 110, 220, 15);
        loginPanel.add(roleLabel);

        String[] roles = { "Student", "Faculty", "Staff" };
        roleComboBox = new JComboBox<>(roles);
        roleComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        roleComboBox.setBackground(Color.WHITE);
        roleComboBox.setForeground(new Color(50, 50, 50));
        roleComboBox.setBounds(40, 128, 220, 35);
        roleComboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        loginPanel.add(roleComboBox);

        // Username field
        JLabel idLabel = new JLabel("Username");
        idLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        idLabel.setForeground(new Color(80, 80, 80));
        idLabel.setBounds(40, 175, 220, 15);
        loginPanel.add(idLabel);

        idField = new JTextField();
        idField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        idField.setBackground(Color.WHITE);
        idField.setForeground(new Color(50, 50, 50));
        idField.setBounds(40, 193, 220, 35);
        idField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        loginPanel.add(idField);

        // Password field
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        passwordLabel.setForeground(new Color(80, 80, 80));
        passwordLabel.setBounds(40, 240, 220, 15);
        loginPanel.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passwordField.setBackground(Color.WHITE);
        passwordField.setForeground(new Color(50, 50, 50));
        passwordField.setBounds(40, 258, 220, 35);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        passwordField.addActionListener(e -> handleLogin());
        loginPanel.add(passwordField);

        // Modern login button
        loginButton = new JButton("Login");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setBackground(new Color(41, 128, 185));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);

        // Nimbus specific: Override the painter
        loginButton.putClientProperty("Nimbus.Overrides", new javax.swing.UIDefaults());
        loginButton.putClientProperty("Nimbus.Overrides.InheritDefaults", Boolean.TRUE);
        loginButton.putClientProperty("Nimbus.Overrides", createNimbusDefaults());

        loginButton.setBounds(40, 305, 220, 38);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(e -> handleLogin());

        // Hover effect
        loginButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                loginButton.setBackground(new Color(52, 152, 219));
            }

            public void mouseExited(MouseEvent e) {
                loginButton.setBackground(new Color(41, 128, 185));
            }
        });
        loginPanel.add(loginButton);

        mainPanel.add(loginPanel);

        // Footer text
        JLabel footerLabel = new JLabel("Developed by NUST ICT P&D Dte");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerLabel.setForeground(new Color(245, 245, 245));
        footerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        footerLabel.setBounds(0, 480, 900, 20);
        mainPanel.add(footerLabel);

        add(mainPanel);
    }

    private UIDefaults createNimbusDefaults() {
        UIDefaults defaults = new UIDefaults();
        defaults.put("Button.background", new Color(41, 128, 185));
        defaults.put("Button[Enabled].backgroundPainter", null);
        defaults.put("Button[Focused].backgroundPainter", null);
        defaults.put("Button[MouseOver].backgroundPainter", null);
        defaults.put("Button[Pressed].backgroundPainter", null);
        return defaults;
    }

    private void handleLogin() {
        String role = (String) roleComboBox.getSelectedItem();
        String idText = idField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (idText.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both ID and password!",
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int id = Integer.parseInt(idText);

            if ("Student".equals(role)) {
                authenticateStudent(id, password);
            } else if ("Faculty".equals(role) || "Staff".equals(role)) {
                authenticateEmployee(id, password, role);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "ID must be a valid number!",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void authenticateStudent(int stdId, String password) {
        StudentDAO studentDAO = new StudentDAO();
        Student student = studentDAO.authenticate(stdId, password);

        if (student != null) {
            // Set session
            SessionManager.getInstance().setStudentSession(
                    student.getStdId(),
                    student.getFirstName(),
                    student.getLastName(),
                    student.getEmail(),
                    student.getDeptId());

            // Close login frame and open student dashboard
            this.dispose();
            SwingUtilities.invokeLater(() -> {
                new StudentDashboard().setVisible(true);
            });
        } else {
            JOptionPane.showMessageDialog(this,
                    "Invalid student ID or password!",
                    "Authentication Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void authenticateEmployee(int empId, String password, String expectedRole) {
        EmployeeDAO employeeDAO = new EmployeeDAO();
        Employee employee = employeeDAO.authenticate(empId, password);

        if (employee != null) {
            // Check if role matches
            if (!employee.getEmployeeType().equals(expectedRole)) {
                JOptionPane.showMessageDialog(this,
                        "This ID belongs to a " + employee.getEmployeeType() + ", not a " + expectedRole + "!",
                        "Role Mismatch",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Set session
            SessionManager.getInstance().setEmployeeSession(
                    employee.getEmpId(),
                    employee.getFirstName(),
                    employee.getLastName(),
                    employee.getEmail(),
                    employee.getEmployeeType(),
                    employee.getDeptId());

            // Close login frame and open appropriate dashboard
            this.dispose();
            SwingUtilities.invokeLater(() -> {
                if ("Faculty".equals(expectedRole)) {
                    new FacultyDashboard().setVisible(true);
                } else {
                    new StaffDashboard().setVisible(true);
                }
            });
        } else {
            JOptionPane.showMessageDialog(this,
                    "Invalid employee ID or password!",
                    "Authentication Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Set Nimbus Look and Feel
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // If Nimbus is not available, fall back to system look and feel
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        // Test database connection
        try {
            DatabaseConnection.getInstance().getConnection();
            System.out.println("Database connection successful!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Database connection failed! Please check your connection settings.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return;
        }

        // Launch login frame
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
