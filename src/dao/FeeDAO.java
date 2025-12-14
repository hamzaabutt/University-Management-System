package dao;

import models.Fee;
import utils.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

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
}
