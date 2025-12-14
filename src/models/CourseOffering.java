package models;

/**
 * CourseOffering Model Class
 * Represents the course_offering table
 */
public class CourseOffering {
    private int offeringId;
    private int courseId;
    private int empId;
    private String semester;
    private int batchYear;
    private String secCode;
    private int maxStudents;
    private int currentStudents;

    // Additional fields for joined data
    private String courseName;
    private String courseCode;
    private String facultyName;

    // Constructors
    public CourseOffering() {
    }

    public CourseOffering(int offeringId, int courseId, int empId, String semester,
            int batchYear, String secCode, int maxStudents, int currentStudents) {
        this.offeringId = offeringId;
        this.courseId = courseId;
        this.empId = empId;
        this.semester = semester;
        this.batchYear = batchYear;
        this.secCode = secCode;
        this.maxStudents = maxStudents;
        this.currentStudents = currentStudents;
    }

    // Getters and Setters
    public int getOfferingId() {
        return offeringId;
    }

    public void setOfferingId(int offeringId) {
        this.offeringId = offeringId;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public int getEmpId() {
        return empId;
    }

    public void setEmpId(int empId) {
        this.empId = empId;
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

    public int getMaxStudents() {
        return maxStudents;
    }

    public void setMaxStudents(int maxStudents) {
        this.maxStudents = maxStudents;
    }

    public int getCurrentStudents() {
        return currentStudents;
    }

    public void setCurrentStudents(int currentStudents) {
        this.currentStudents = currentStudents;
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

    public String getFacultyName() {
        return facultyName;
    }

    public void setFacultyName(String facultyName) {
        this.facultyName = facultyName;
    }

    public int getAvailableSeats() {
        return maxStudents - currentStudents;
    }

    public boolean isFull() {
        return currentStudents >= maxStudents;
    }

    @Override
    public String toString() {
        return courseCode + " - " + semester + " " + batchYear + " (Section " + secCode + ")";
    }
}
