package models;

import java.sql.Date;

/**
 * Attendance Model Class
 * Represents the attendance table
 */
public class Attendance {
    private int attendanceId;
    private int stdId;
    private int courseId;
    private String semester;
    private Date attendanceDate;
    private String status; // "Present", "Absent", "Leave"
    private String remarks;

    // Additional fields for joined data
    private String studentName;
    private String courseName;
    private String courseCode;

    // Constructors
    public Attendance() {
    }

    public Attendance(int attendanceId, int stdId, int courseId, String semester,
            Date attendanceDate, String status, String remarks) {
        this.attendanceId = attendanceId;
        this.stdId = stdId;
        this.courseId = courseId;
        this.semester = semester;
        this.attendanceDate = attendanceDate;
        this.status = status;
        this.remarks = remarks;
    }

    // Getters and Setters
    public int getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(int attendanceId) {
        this.attendanceId = attendanceId;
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

    public Date getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(Date attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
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

    public boolean isPresent() {
        return "Present".equals(status);
    }

    @Override
    public String toString() {
        return "Attendance{date=" + attendanceDate + ", status=" + status + "}";
    }
}
