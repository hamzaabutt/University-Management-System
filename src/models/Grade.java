package models;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;

/**
 * Grade Model Class
 * Represents the grades table
 */
public class Grade {
    private int gradeId;
    private int stdId;
    private int courseId;
    private String semester;
    private int academicYear;
    private BigDecimal marksObtained;
    private BigDecimal totalMarks;
    private BigDecimal gradePoint;
    private String gradeLetter;
    private int credits;
    private String status; // "Pass" or "Fail"
    private int empId;
    private Timestamp createdAt;

    // Additional fields for joined data
    private String studentName;
    private String courseName;
    private String courseCode;

    // Constructors
    public Grade() {
    }

    public Grade(int gradeId, int stdId, int courseId, String semester, int academicYear,
            BigDecimal marksObtained, BigDecimal totalMarks, BigDecimal gradePoint,
            String gradeLetter, int credits, String status, int empId, Timestamp createdAt) {
        this.gradeId = gradeId;
        this.stdId = stdId;
        this.courseId = courseId;
        this.semester = semester;
        this.academicYear = academicYear;
        this.marksObtained = marksObtained;
        this.totalMarks = totalMarks;
        this.gradePoint = gradePoint;
        this.gradeLetter = gradeLetter;
        this.credits = credits;
        this.status = status;
        this.empId = empId;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getGradeId() {
        return gradeId;
    }

    public void setGradeId(int gradeId) {
        this.gradeId = gradeId;
    }

    public int getStdId() {
        return stdId;
    }

    public void setStdId(int stdId) {
        this.stdId = stdId;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public int getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(int academicYear) {
        this.academicYear = academicYear;
    }

    public BigDecimal getMarksObtained() {
        return marksObtained;
    }

    public void setMarksObtained(BigDecimal marksObtained) {
        this.marksObtained = marksObtained;
    }

    public BigDecimal getTotalMarks() {
        return totalMarks;
    }

    public void setTotalMarks(BigDecimal totalMarks) {
        this.totalMarks = totalMarks;
    }

    public BigDecimal getGradePoint() {
        return gradePoint;
    }

    public void setGradePoint(BigDecimal gradePoint) {
        this.gradePoint = gradePoint;
    }

    public String getGradeLetter() {
        return gradeLetter;
    }

    public void setGradeLetter(String gradeLetter) {
        this.gradeLetter = gradeLetter;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getEmpId() {
        return empId;
    }

    public void setEmpId(int empId) {
        this.empId = empId;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public double getPercentage() {
        if (totalMarks == null || marksObtained == null) return 0;
        if (totalMarks.compareTo(BigDecimal.ZERO) == 0) return 0;
        return marksObtained.divide(totalMarks, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100)).doubleValue();
    }

    public boolean isPassed() {
        return "Pass".equals(status);
    }

    @Override
    public String toString() {
        return "Grade{course=" + courseCode + ", marks=" + marksObtained + "/" + totalMarks +
                ", grade=" + gradeLetter + "}";
    }
}
