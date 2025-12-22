package dao;

import models.Fee;
import utils.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import javax.swing.*;
import java.awt.*;

/**
 * Fee Data Access Object
 * Handles all database operations related to fees and payments
 */
public class FeeDAO {
    private Connection connection;

    public FeeDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Add a new fee invoice
     */
    public boolean addFee(int stdId, String feeType, BigDecimal amount, Date dueDate) {
        String query = "INSERT INTO fees (StdID, feeType, amount, DueDate, PaidAmount, Status) " +
                "VALUES (?, ?, ?, ?, 0.00, 'Pending')";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            stmt.setString(2, feeType);
            stmt.setBigDecimal(3, amount);
            stmt.setDate(4, dueDate);

            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Update fee payment status
     */
    public boolean updateFeeStatus(int feeId, BigDecimal paidAmount, String status) {
        String query = "UPDATE fees SET PaidAmount = ?, Status = ?, PaymentDate = CURDATE() WHERE feeID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setBigDecimal(1, paidAmount);
            stmt.setString(2, status);
            stmt.setInt(3, feeId);

            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Submit fee payment
     */
    public boolean submitPayment(int feeId, BigDecimal paymentAmount) {
        String query = "UPDATE fees SET PaidAmount = PaidAmount + ?, " +
                "Status = CASE WHEN (PaidAmount + ?) >= amount THEN 'Paid' ELSE 'Pending' END, " +
                "PaymentDate = CURDATE() " +
                "WHERE feeID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setBigDecimal(1, paymentAmount);
            stmt.setBigDecimal(2, paymentAmount);
            stmt.setInt(3, feeId);

            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get all fees for a student
     */
    public List<Fee> getFeesByStudent(int stdId) {
        List<Fee> fees = new ArrayList<>();
        String query = "SELECT * FROM fees WHERE StdID = ? ORDER BY DueDate DESC";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                fees.add(extractFeeFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return fees;
    }

    /**
     * Get pending fees for a student
     */
    public List<Fee> getPendingFees(int stdId) {
        List<Fee> fees = new ArrayList<>();
        String query = "SELECT * FROM fees WHERE StdID = ? AND Status = 'Pending' ORDER BY DueDate";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                fees.add(extractFeeFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return fees;
    }

    /**
     * Get all fees (for staff use)
     */
    public List<Fee> getAllFees() {
        List<Fee> fees = new ArrayList<>();
        String query = "SELECT f.*, s.FirstName, s.LastName " +
                "FROM fees f " +
                "JOIN student_personal_data s ON f.StdID = s.StdID " +
                "ORDER BY f.DueDate DESC";

        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                Fee fee = extractFeeFromResultSet(rs);
                fee.setStudentName(rs.getString("FirstName") + " " + rs.getString("LastName"));
                fees.add(fee);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return fees;
    }

    /**
     * Get fee by ID
     */
    public Fee getFeeById(int feeId) {
        Fee fee = null;
        String query = "SELECT * FROM fees WHERE feeID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, feeId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                fee = extractFeeFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return fee;
    }

    /**
     * Helper method to extract Fee object from ResultSet
     */
    private Fee extractFeeFromResultSet(ResultSet rs) throws SQLException {
        Fee fee = new Fee();
        fee.setFeeId(rs.getInt("feeID"));
        fee.setStdId(rs.getInt("StdID"));
        fee.setFeeType(rs.getString("feeType"));
        fee.setAmount(rs.getBigDecimal("amount"));
        fee.setDueDate(rs.getDate("DueDate"));
        fee.setPaidAmount(rs.getBigDecimal("PaidAmount"));
        fee.setPaymentDate(rs.getDate("PaymentDate"));
        fee.setStatus(rs.getString("Status"));
        fee.setCreatedDate(rs.getTimestamp("CreatedDate"));
        return fee;
    }

    /**
     * Update overdue fees automatically (trg_update_fee_status_due trigger)
     */
    public int updateOverdueFees() {
        String query = "UPDATE fees SET Status = 'Overdue' " +
                       "WHERE DueDate < CURDATE() AND Status <> 'Paid'";
        
        try (Statement stmt = connection.createStatement()) {
            int updated = stmt.executeUpdate(query);
            System.out.println("Updated " + updated + " fees to 'Overdue' status");
            return updated;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * Get overdue fees for a student
     */
    public List<Fee> getOverdueFees(int stdId) {
        List<Fee> fees = new ArrayList<>();
        String query = "SELECT * FROM fees " +
                       "WHERE StdID = ? AND Status = 'Overdue' " +
                       "ORDER BY DueDate";
        
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                fees.add(extractFeeFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fees;
    }

    /**
     * Complete course registration with fee calculation (sp_CourseRegistrationWithFees procedure)
     * Returns: [totalFee, resultMessage]
     */
    public Object[] registerCoursesWithFee(int stdId, String courseIds, String semester) {
        String sql = "{CALL sp_CourseRegistrationWithFees(?, ?, ?, ?, ?)}";
        Object[] result = new Object[2]; // [totalFee, resultMessage]
        
        try (CallableStatement stmt = connection.prepareCall(sql)) {
            stmt.setInt(1, stdId);
            stmt.setString(2, courseIds);
            stmt.setString(3, semester);
            stmt.registerOutParameter(4, java.sql.Types.DECIMAL);
            stmt.registerOutParameter(5, java.sql.Types.VARCHAR);
            
            stmt.execute();
            
            result[0] = stmt.getBigDecimal(4);  // totalFee
            result[1] = stmt.getString(5);      // resultMessage
            
        } catch (SQLException e) {
            result[0] = BigDecimal.ZERO;
            result[1] = "Registration failed: " + e.getMessage();
            e.printStackTrace();
        }
        
        return result;
    }

    /**
     * Process fee payment with transaction support
     */
    public boolean processFeePaymentWithTransaction(int feeId, BigDecimal paymentAmount) {
        String checkQuery = "SELECT amount, PaidAmount FROM fees WHERE feeID = ? FOR UPDATE";
        String updateQuery = "UPDATE fees SET PaidAmount = PaidAmount + ?, " +
                        "PaymentDate = CURDATE(), " +
                        "Status = CASE WHEN (PaidAmount + ?) >= amount THEN 'Paid' ELSE Status END " +
                        "WHERE feeID = ?";
        
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false); // Start transaction
            
            // 1. Check current fee status (with lock)
            BigDecimal totalAmount = BigDecimal.ZERO;
            BigDecimal currentPaid = BigDecimal.ZERO;
            
            try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                checkStmt.setInt(1, feeId);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next()) {
                    totalAmount = rs.getBigDecimal("amount");
                    currentPaid = rs.getBigDecimal("PaidAmount");
                }
            }
            
            // 2. Validate payment amount
            if (currentPaid.add(paymentAmount).compareTo(totalAmount) > 0) {
                conn.rollback();
                return false; // Payment exceeds total
            }
            
            // 3. Update payment
            try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                updateStmt.setBigDecimal(1, paymentAmount);
                updateStmt.setBigDecimal(2, paymentAmount);
                updateStmt.setInt(3, feeId);
                
                int rows = updateStmt.executeUpdate();
                
                if (rows > 0) {
                    // 4. Create payment record
                    String paymentQuery = "INSERT INTO payment_transactions (feeID, amount, paymentDate) " +
                                         "VALUES (?, ?, CURDATE())";
                    try (PreparedStatement paymentStmt = conn.prepareStatement(paymentQuery)) {
                        paymentStmt.setInt(1, feeId);
                        paymentStmt.setBigDecimal(2, paymentAmount);
                        paymentStmt.executeUpdate();
                    }
                    
                    conn.commit(); // Commit transaction
                    return true;
                } else {
                    conn.rollback();
                    return false;
                }
            }
            
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Register courses with fee calculation - user-friendly version
     * Returns a map with detailed results
     */
    public Map<String, Object> registerCoursesWithFeeDetailed(int stdId, String courseIds, String semester) {
        Map<String, Object> result = new HashMap<>();
        
        Object[] procedureResult = registerCoursesWithFee(stdId, courseIds, semester);
        
        BigDecimal totalFee = (BigDecimal) procedureResult[0];
        String message = (String) procedureResult[1];
        
        result.put("success", message.contains("successful") || !message.contains("failed"));
        result.put("totalFee", totalFee);
        result.put("message", message);
        result.put("studentId", stdId);
        result.put("semester", semester);
        result.put("courseCount", courseIds.split(",").length);
        
        // Parse course IDs for display
        String[] courses = courseIds.split(",");
        result.put("courses", courses);
        
        return result;
    }

    /**
     * Calculate estimated fee without registration (for preview)
     */
    public Map<String, Object> calculateEstimatedFee(int stdId, String courseIds) {
        Map<String, Object> estimate = new HashMap<>();
        
        try {
            // Parse course IDs
            String[] courses = courseIds.split(",");
            BigDecimal totalCredits = BigDecimal.ZERO;
            BigDecimal feePerCredit = new BigDecimal("5000"); // Default fee per credit
            
            String creditsQuery = "SELECT SUM(Credits) as totalCredits FROM course WHERE courseID IN (";
            for (int i = 0; i < courses.length; i++) {
                creditsQuery += "?";
                if (i < courses.length - 1) creditsQuery += ",";
            }
            creditsQuery += ")";
            
            try (PreparedStatement stmt = connection.prepareStatement(creditsQuery)) {
                for (int i = 0; i < courses.length; i++) {
                    stmt.setInt(i + 1, Integer.parseInt(courses[i].trim()));
                }
                
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    totalCredits = rs.getBigDecimal("totalCredits");
                    if (totalCredits == null) totalCredits = BigDecimal.ZERO;
                }
            }
            
            BigDecimal estimatedFee = totalCredits.multiply(feePerCredit);
            
            estimate.put("success", true);
            estimate.put("estimatedFee", estimatedFee);
            estimate.put("totalCredits", totalCredits);
            estimate.put("feePerCredit", feePerCredit);
            estimate.put("courseCount", courses.length);
            
        } catch (SQLException | NumberFormatException e) {
            estimate.put("success", false);
            estimate.put("error", "Invalid course IDs: " + e.getMessage());
        }
        
        return estimate;
    }

    /**
     * Get course details for fee calculation
     */
    public List<Map<String, Object>> getCourseDetailsForFee(String courseIds) {
        List<Map<String, Object>> courseDetails = new ArrayList<>();
        
        try {
            String[] courses = courseIds.split(",");
            String query = "SELECT courseID, courseCode, courseName, Credits, DeptID FROM course WHERE courseID IN (";
            for (int i = 0; i < courses.length; i++) {
                query += "?";
                if (i < courses.length - 1) query += ",";
            }
            query += ")";
            
            try (PreparedStatement stmt = connection.prepareStatement(query)) {
                for (int i = 0; i < courses.length; i++) {
                    stmt.setInt(i + 1, Integer.parseInt(courses[i].trim()));
                }
                
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    Map<String, Object> course = new HashMap<>();
                    course.put("courseId", rs.getInt("courseID"));
                    course.put("courseCode", rs.getString("courseCode"));
                    course.put("courseName", rs.getString("courseName"));
                    course.put("credits", rs.getInt("Credits"));
                    course.put("deptId", rs.getInt("DeptID"));
                    courseDetails.add(course);
                }
            }
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
        }
        
        return courseDetails;
    }

    /**
     * Process course registration from GUI
     */
    public boolean processCourseRegistrationFromGUI(int stdId, String courseIds, String semester, 
                                                    JFrame parentFrame) {
        try {
            // Show confirmation dialog
            StringBuilder message = new StringBuilder();
            message.append("Course Registration Confirmation\n");
            message.append("===============================\n");
            message.append("Student ID: ").append(stdId).append("\n");
            message.append("Semester: ").append(semester).append("\n");
            message.append("Courses: ").append(courseIds).append("\n\n");
            
            // Calculate estimated fee first
            Map<String, Object> estimate = calculateEstimatedFee(stdId, courseIds);
            if ((boolean) estimate.get("success")) {
                message.append("Estimated Fee: $").append(estimate.get("estimatedFee")).append("\n");
                message.append("Total Credits: ").append(estimate.get("totalCredits")).append("\n");
            }
            
            message.append("\nDo you want to proceed with registration?");
            
            int confirm = JOptionPane.showConfirmDialog(parentFrame, 
                message.toString(), 
                "Confirm Registration", 
                JOptionPane.YES_NO_OPTION);
            
            if (confirm != JOptionPane.YES_OPTION) {
                return false;
            }
            
            // Process registration
            Map<String, Object> result = registerCoursesWithFeeDetailed(stdId, courseIds, semester);
            
            boolean success = (boolean) result.get("success");
            String resultMessage = (String) result.get("message");
            BigDecimal totalFee = (BigDecimal) result.get("totalFee");
            
            // Show result
            StringBuilder resultMsg = new StringBuilder();
            resultMsg.append("Registration Result\n");
            resultMsg.append("===================\n");
            resultMsg.append(resultMessage).append("\n");
            
            if (success) {
                resultMsg.append("\nTotal Fee: $").append(totalFee).append("\n");
                resultMsg.append("Student ID: ").append(stdId).append("\n");
                resultMsg.append("Semester: ").append(semester).append("\n");
                
                // Show receipt button
                Object[] options = {"OK", "View Receipt"};
                int choice = JOptionPane.showOptionDialog(parentFrame,
                    resultMsg.toString(),
                    "Registration Successful",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[0]);
                
                if (choice == 1) {
                    // Generate receipt
                    generateRegistrationReceipt(stdId, courseIds, semester, totalFee);
                }
            } else {
                JOptionPane.showMessageDialog(parentFrame,
                    resultMsg.toString(),
                    "Registration Failed",
                    JOptionPane.ERROR_MESSAGE);
            }
            
            return success;
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parentFrame,
                "Registration error: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /**
     * Generate registration receipt
     */
    private void generateRegistrationReceipt(int stdId, String courseIds, String semester, BigDecimal totalFee) {
        try {
            StringBuilder receipt = new StringBuilder();
            receipt.append("UNIVERSITY MANAGEMENT SYSTEM\n");
            receipt.append("============================\n");
            receipt.append("COURSE REGISTRATION RECEIPT\n");
            receipt.append("============================\n\n");
            
            // Student info
            String studentQuery = "SELECT FirstName, LastName FROM student_personal_data WHERE StdID = ?";
            try (PreparedStatement stmt = connection.prepareStatement(studentQuery)) {
                stmt.setInt(1, stdId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    receipt.append("Student: ").append(rs.getString("FirstName"))
                           .append(" ").append(rs.getString("LastName")).append("\n");
                }
            }
            
            receipt.append("Student ID: ").append(stdId).append("\n");
            receipt.append("Semester: ").append(semester).append("\n");
            receipt.append("Registration Date: ").append(new java.util.Date()).append("\n");
            receipt.append("-".repeat(40)).append("\n");
            
            // Course details
            receipt.append("REGISTERED COURSES:\n");
            receipt.append("-".repeat(40)).append("\n");
            
            List<Map<String, Object>> courses = getCourseDetailsForFee(courseIds);
            for (Map<String, Object> course : courses) {
                receipt.append(String.format("%-10s %-25s %-5s credits\n",
                    course.get("courseCode"),
                    ((String) course.get("courseName")).length() > 25 ?
                        ((String) course.get("courseName")).substring(0, 22) + "..." :
                        course.get("courseName"),
                    course.get("credits")));
            }
            
            receipt.append("-".repeat(40)).append("\n");
            receipt.append(String.format("%37s $%.2f\n", "TOTAL FEE:", totalFee));
            receipt.append("=".repeat(40)).append("\n");
            receipt.append("Thank you for your registration!\n");
            
            // Show receipt
            JTextArea textArea = new JTextArea(receipt.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(500, 400));
            
            JOptionPane.showMessageDialog(null,
                scrollPane,
                "Registration Receipt",
                JOptionPane.INFORMATION_MESSAGE);
                
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}