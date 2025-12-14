package models;

import java.sql.Date;

/**
 * Enrollment Model Class
 * Represents the enrollment table
 */
public class Enrollment {
    private int enrollmentId;
    private int stdId;
    private int courseId;
    private String semester;
    private int batchYear;
    private String secCode;
    private Date enrollmentDate;
    private String status; // "Enrolled", "Completed", "Dropped"

    // Additional fields for joined data
    private String studentName;
    private String courseName;
    private String courseCode;
    private int credits;

    // Constructors
    public Enrollment() {
    }

    public Enrollment(int enrollmentId, int stdId, int courseId, String semester,
            int batchYear, String secCode, Date enrollmentDate, String status) {
        this.enrollmentId = enrollmentId;
        this.stdId = stdId;
        this.courseId = courseId;
        this.semester = semester;
        this.batchYear = batchYear;
        this.secCode = secCode;
        this.enrollmentDate = enrollmentDate;
        this.status = status;
    }

    // Getters and Setters
    public int getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(int enrollmentId) {
        this.enrollmentId = enrollmentId;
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

    public int getBatchYear() {
        return batchYear;
    }

    public void setBatchYear(int batchYear) {
        this.batchYear = batchYear;
    }

    public String getSecCode() {
        return secCode;
    }

    public void setSecCode(String secCode) {
        this.secCode = secCode;
    }

    public Date getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(Date enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public boolean isEnrolled() {
        return "Enrolled".equals(status);
    }

    public boolean isCompleted() {
        return "Completed".equals(status);
    }

    public boolean isDropped() {
        return "Dropped".equals(status);
    }

    @Override
    public String toString() {
        return "Enrollment{course=" + courseCode + ", semester=" + semester +
                " " + batchYear + ", status=" + status + "}";
    }
}
