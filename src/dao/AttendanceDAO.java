package dao;

import models.Attendance;
import utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * Attendance Data Access Object
 * Handles all database operations related to attendance
 */
public class AttendanceDAO {
    private Connection connection;

    public AttendanceDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Mark attendance for a student
     */
    public boolean markAttendance(int stdId, int courseId, String semester, Date attendanceDate,
            String status, String remarks) {
        String query = "INSERT INTO attendance (StdID, CourseID, Semester, AttendanceDate, Status, Remarks) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            stmt.setInt(2, courseId);
            stmt.setString(3, semester);
            stmt.setDate(4, attendanceDate);
            stmt.setString(5, status);
            stmt.setString(6, remarks);

            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get attendance records by course
     */
    public List<Attendance> getAttendanceByCourse(int courseId, String semester) {
        List<Attendance> attendances = new ArrayList<>();
        String query = "SELECT a.*, s.FirstName, s.LastName, c.courseCode, c.courseName " +
                "FROM attendance a " +
                "JOIN student_personal_data s ON a.StdID = s.StdID " +
                "JOIN course c ON a.CourseID = c.courseID " +
                "WHERE a.CourseID = ? AND a.Semester = ? " +
                "ORDER BY a.AttendanceDate DESC, s.FirstName";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, courseId);
            stmt.setString(2, semester);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Attendance attendance = extractAttendanceFromResultSet(rs);
                attendance.setStudentName(rs.getString("FirstName") + " " + rs.getString("LastName"));
                attendance.setCourseCode(rs.getString("courseCode"));
                attendance.setCourseName(rs.getString("courseName"));
                attendances.add(attendance);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return attendances;
    }

    /**
     * Get attendance records by student
     */
    public List<Attendance> getAttendanceByStudent(int stdId) {
        List<Attendance> attendances = new ArrayList<>();
        String query = "SELECT a.*, c.courseCode, c.courseName " +
                "FROM attendance a " +
                "JOIN course c ON a.CourseID = c.courseID " +
                "WHERE a.StdID = ? " +
                "ORDER BY a.AttendanceDate DESC";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Attendance attendance = extractAttendanceFromResultSet(rs);
                attendance.setCourseCode(rs.getString("courseCode"));
                attendance.setCourseName(rs.getString("courseName"));
                attendances.add(attendance);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return attendances;
    }

    /**
     * Get attendance by student and course
     */
    public List<Attendance> getAttendanceByStudentAndCourse(int stdId, int courseId) {
        List<Attendance> attendances = new ArrayList<>();
        String query = "SELECT a.*, c.courseCode, c.courseName " +
                "FROM attendance a " +
                "JOIN course c ON a.CourseID = c.courseID " +
                "WHERE a.StdID = ? AND a.CourseID = ? " +
                "ORDER BY a.AttendanceDate DESC";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            stmt.setInt(2, courseId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Attendance attendance = extractAttendanceFromResultSet(rs);
                attendance.setCourseCode(rs.getString("courseCode"));
                attendance.setCourseName(rs.getString("courseName"));
                attendances.add(attendance);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return attendances;
    }

    /**
     * Calculate attendance percentage for a student in a specific course
     */
    public Map<String, Object> calculateAttendancePercentage(int stdId, int courseId) {
        Map<String, Object> stats = new HashMap<>();
        String query = "SELECT " +
                "COUNT(*) as total, " +
                "SUM(CASE WHEN Status = 'Present' THEN 1 ELSE 0 END) as present, " +
                "SUM(CASE WHEN Status = 'Absent' THEN 1 ELSE 0 END) as absent, " +
                "SUM(CASE WHEN Status = 'Leave' THEN 1 ELSE 0 END) as leaves " +
                "FROM attendance " +
                "WHERE StdID = ? AND CourseID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            stmt.setInt(2, courseId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int total = rs.getInt("total");
                int present = rs.getInt("present");
                int absent = rs.getInt("absent");
                int leaves = rs.getInt("leaves");

                double percentage = total > 0 ? (double) present / total * 100 : 0;

                stats.put("total", total);
                stats.put("present", present);
                stats.put("absent", absent);
                stats.put("leaves", leaves);
                stats.put("percentage", percentage);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return stats;
    }

    /**
     * Get overall attendance percentage for a student
     */
    public double getOverallAttendancePercentage(int stdId) {
        double percentage = 0.0;
        String query = "SELECT " +
                "COUNT(*) as total, " +
                "SUM(CASE WHEN Status = 'Present' THEN 1 ELSE 0 END) as present " +
                "FROM attendance " +
                "WHERE StdID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int total = rs.getInt("total");
                int present = rs.getInt("present");

                if (total > 0) {
                    percentage = (double) present / total * 100;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return percentage;
    }

    /**
     * Helper method to extract Attendance object from ResultSet
     */
    private Attendance extractAttendanceFromResultSet(ResultSet rs) throws SQLException {
        Attendance attendance = new Attendance();
        attendance.setAttendanceId(rs.getInt("AttendanceID"));
        attendance.setStdId(rs.getInt("StdID"));
        attendance.setCourseId(rs.getInt("CourseID"));
        attendance.setSemester(rs.getString("Semester"));
        attendance.setAttendanceDate(rs.getDate("AttendanceDate"));
        attendance.setStatus(rs.getString("Status"));
        attendance.setRemarks(rs.getString("Remarks"));
        return attendance;
    }
}
