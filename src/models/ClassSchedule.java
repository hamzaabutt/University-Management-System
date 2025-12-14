package models;

import java.sql.Time;

/**
 * ClassSchedule Model Class
 * Represents the class_schedule table
 */
public class ClassSchedule {
    private int scheduleId;
    private int offeringId;
    private String dayOfWeek;
    private Time startTime;
    private Time endTime;
    private String roomNumber;
    private String classType; // "Lecture" or "Lab"

    // Additional fields for joined data
    private String courseName;
    private String courseCode;
    private String facultyName;
    private int credits;

    // Constructors
    public ClassSchedule() {
    }

    public ClassSchedule(int scheduleId, int offeringId, String dayOfWeek, Time startTime,
            Time endTime, String roomNumber, String classType) {
        this.scheduleId = scheduleId;
        this.offeringId = offeringId;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.roomNumber = roomNumber;
        this.classType = classType;
    }

    // Getters and Setters
    public int getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(int scheduleId) {
        this.scheduleId = scheduleId;
    }

    public int getOfferingId() {
        return offeringId;
    }

    public void setOfferingId(int offeringId) {
        this.offeringId = offeringId;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public Time getStartTime() {
        return startTime;
    }

    public void setStartTime(Time startTime) {
        this.startTime = startTime;
    }

    public Time getEndTime() {
        return endTime;
    }

    public void setEndTime(Time endTime) {
        this.endTime = endTime;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getClassType() {
        return classType;
    }

    public void setClassType(String classType) {
        this.classType = classType;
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

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    @Override
    public String toString() {
        return dayOfWeek + " " + startTime + "-" + endTime + " | " + courseCode + " | Room: " + roomNumber;
    }
}
