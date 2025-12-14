package models;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

/**
 * Fee Model Class
 * Represents the fees table
 */
public class Fee {
    private int feeId;
    private int stdId;
    private String feeType; // "Admission", "Tuition", "Exam", "Other"
    private BigDecimal amount;
    private Date dueDate;
    private BigDecimal paidAmount;
    private Date paymentDate;
    private String status; // "Paid", "Pending", "Overdue"
    private Timestamp createdDate;

    // Additional fields for joined data
    private String studentName;

    // Constructors
    public Fee() {
    }

    public Fee(int feeId, int stdId, String feeType, BigDecimal amount, Date dueDate,
            BigDecimal paidAmount, Date paymentDate, String status, Timestamp createdDate) {
        this.feeId = feeId;
        this.stdId = stdId;
        this.feeType = feeType;
        this.amount = amount;
        this.dueDate = dueDate;
        this.paidAmount = paidAmount;
        this.paymentDate = paymentDate;
        this.status = status;
        this.createdDate = createdDate;
    }

    // Getters and Setters
    public int getFeeId() {
        return feeId;
    }

    public void setFeeId(int feeId) {
        this.feeId = feeId;
    }

    public int getStdId() {
        return stdId;
    }

    public void setStdId(int stdId) {
        this.stdId = stdId;
    }

    public String getFeeType() {
        return feeType;
    }

    public void setFeeType(String feeType) {
        this.feeType = feeType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
    }

    public Date getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(Date paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Timestamp createdDate) {
        this.createdDate = createdDate;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public BigDecimal getRemainingAmount() {
        if (paidAmount == null)
            return amount;
        return amount.subtract(paidAmount);
    }

    public boolean isPaid() {
        return "Paid".equals(status);
    }

    public boolean isPending() {
        return "Pending".equals(status);
    }

    @Override
    public String toString() {
        return "Fee{type=" + feeType + ", amount=" + amount + ", status=" + status + "}";
    }
}
