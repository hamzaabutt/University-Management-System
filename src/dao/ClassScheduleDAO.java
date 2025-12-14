package dao;

import models.ClassSchedule;
import utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ClassSchedule Data Access Object
 * Handles all database operations related to class schedules
 */
public class ClassScheduleDAO {
    private Connection connection;

    public ClassScheduleDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Get schedule by faculty
     */
    public List<ClassSchedule> getScheduleByFaculty(int empId) {
        List<ClassSchedule> schedules = new ArrayList<>();
        String query = "SELECT cs.*, c.courseCode, c.courseName, c.credits " +
                "FROM class_schedule cs " +
                "JOIN course_offering co ON cs.OfferingID = co.OfferingID " +
                "JOIN course c ON co.CourseID = c.courseID " +
                "WHERE co.empID = ? " +
                "ORDER BY FIELD(cs.DayOfWeek, 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'), cs.StartTime";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, empId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                ClassSchedule schedule = extractScheduleFromResultSet(rs);
                schedule.setCourseCode(rs.getString("courseCode"));
                schedule.setCourseName(rs.getString("courseName"));
                schedule.setCredits(rs.getInt("credits"));
                schedules.add(schedule);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return schedules;
    }

    /**
     * Get schedule by student
     */
    public List<ClassSchedule> getScheduleByStudent(int stdId) {
        List<ClassSchedule> schedules = new ArrayList<>();
        String query = "SELECT DISTINCT cs.*, c.courseCode, c.courseName, c.credits, " +
                "CONCAT(e.FirstName, ' ', e.LastName) as facultyName " +
                "FROM class_schedule cs " +
                "JOIN course_offering co ON cs.OfferingID = co.OfferingID " +
                "JOIN course c ON co.CourseID = c.courseID " +
                "JOIN enrollment en ON en.CourseID = co.CourseID AND en.SecCode = co.SecCode AND en.Semester = co.Semester "
                +
                "JOIN employee_personal_data e ON co.empID = e.empID " +
                "WHERE en.StdID = ? AND en.Status = 'Enrolled' " +
                "ORDER BY FIELD(cs.DayOfWeek, 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'), cs.StartTime";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                ClassSchedule schedule = extractScheduleFromResultSet(rs);
                schedule.setCourseCode(rs.getString("courseCode"));
                schedule.setCourseName(rs.getString("courseName"));
                schedule.setCredits(rs.getInt("credits"));
                schedule.setFacultyName(rs.getString("facultyName"));
                schedules.add(schedule);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return schedules;
    }

    /**
     * Get schedule by day for faculty
     */
    public List<ClassSchedule> getScheduleByDay(int empId, String dayOfWeek) {
        List<ClassSchedule> schedules = new ArrayList<>();
        String query = "SELECT cs.*, c.courseCode, c.courseName, c.credits " +
                "FROM class_schedule cs " +
                "JOIN course_offering co ON cs.OfferingID = co.OfferingID " +
                "JOIN course c ON co.CourseID = c.courseID " +
                "WHERE co.empID = ? AND cs.DayOfWeek = ? " +
                "ORDER BY cs.StartTime";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, empId);
            stmt.setString(2, dayOfWeek);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                ClassSchedule schedule = extractScheduleFromResultSet(rs);
                schedule.setCourseCode(rs.getString("courseCode"));
                schedule.setCourseName(rs.getString("courseName"));
                schedule.setCredits(rs.getInt("credits"));
                schedules.add(schedule);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return schedules;
    }

    /**
     * Get today's schedule for student
     */
    public List<ClassSchedule> getTodayScheduleForStudent(int stdId, String dayOfWeek) {
        List<ClassSchedule> schedules = new ArrayList<>();
        String query = "SELECT DISTINCT cs.*, c.courseCode, c.courseName, c.credits, " +
                "CONCAT(e.FirstName, ' ', e.LastName) as facultyName " +
                "FROM class_schedule cs " +
                "JOIN course_offering co ON cs.OfferingID = co.OfferingID " +
                "JOIN course c ON co.CourseID = c.courseID " +
                "JOIN enrollment en ON en.CourseID = co.CourseID AND en.SecCode = co.SecCode AND en.Semester = co.Semester "
                +
                "JOIN employee_personal_data e ON co.empID = e.empID " +
                "WHERE en.StdID = ? AND en.Status = 'Enrolled' AND cs.DayOfWeek = ? " +
                "ORDER BY cs.StartTime";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            stmt.setString(2, dayOfWeek);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                ClassSchedule schedule = extractScheduleFromResultSet(rs);
                schedule.setCourseCode(rs.getString("courseCode"));
                schedule.setCourseName(rs.getString("courseName"));
                schedule.setCredits(rs.getInt("credits"));
                schedule.setFacultyName(rs.getString("facultyName"));
                schedules.add(schedule);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return schedules;
    }

    /**
     * Helper method to extract ClassSchedule object from ResultSet
     */
    private ClassSchedule extractScheduleFromResultSet(ResultSet rs) throws SQLException {
        ClassSchedule schedule = new ClassSchedule();
        schedule.setScheduleId(rs.getInt("ScheduleID"));
        schedule.setOfferingId(rs.getInt("OfferingID"));
        schedule.setDayOfWeek(rs.getString("DayOfWeek"));
        schedule.setStartTime(rs.getTime("StartTime"));
        schedule.setEndTime(rs.getTime("EndTime"));
        schedule.setRoomNumber(rs.getString("RoomNumber"));
        schedule.setClassType(rs.getString("ClassType"));
        return schedule;
    }
}
