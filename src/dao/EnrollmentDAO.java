package dao;

import models.Enrollment;
import utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Enrollment Data Access Object
 * Handles all database operations related to student enrollments
 */
public class EnrollmentDAO {
    private Connection connection;

    public EnrollmentDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Enroll a student in a course
     */
    public boolean enrollStudent(int stdId, int courseId, String semester,
            int batchYear, String secCode) {
        String query = "INSERT INTO enrollment (StdID, CourseID, Semester, BatchYear, SecCode, " +
                "EnrollmentDate, Status) VALUES (?, ?, ?, ?, ?, CURDATE(), 'Enrolled')";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            stmt.setInt(2, courseId);
            stmt.setString(3, semester);
            stmt.setInt(4, batchYear);
            stmt.setString(5, secCode);

            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Drop a course
     */
    public boolean dropCourse(int enrollmentId) {
        String query = "UPDATE enrollment SET Status = 'Dropped' WHERE EnrollmentID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, enrollmentId);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get enrollments by student
     */
    public List<Enrollment> getEnrollmentsByStudent(int stdId) {
        List<Enrollment> enrollments = new ArrayList<>();
        String query = "SELECT e.*, c.courseCode, c.courseName, c.credits " +
                "FROM enrollment e " +
                "JOIN course c ON e.CourseID = c.courseID " +
                "WHERE e.StdID = ? " +
                "ORDER BY e.Semester DESC, e.BatchYear DESC";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Enrollment enrollment = extractEnrollmentFromResultSet(rs);
                enrollment.setCourseCode(rs.getString("courseCode"));
                enrollment.setCourseName(rs.getString("courseName"));
                enrollment.setCredits(rs.getInt("credits"));
                enrollments.add(enrollment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return enrollments;
    }

    /**
     * Get enrollments by course
     */
    public List<Enrollment> getEnrollmentsByCourse(int courseId, String semester, int batchYear) {
        List<Enrollment> enrollments = new ArrayList<>();
        String query = "SELECT e.*, s.FirstName, s.LastName, c.courseCode, c.courseName " +
                "FROM enrollment e " +
                "JOIN student_personal_data s ON e.StdID = s.StdID " +
                "JOIN course c ON e.CourseID = c.courseID " +
                "WHERE e.CourseID = ? AND e.Semester = ? AND e.BatchYear = ? " +
                "AND e.Status = 'Enrolled' " +
                "ORDER BY s.FirstName";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, courseId);
            stmt.setString(2, semester);
            stmt.setInt(3, batchYear);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Enrollment enrollment = extractEnrollmentFromResultSet(rs);
                enrollment.setStudentName(rs.getString("FirstName") + " " + rs.getString("LastName"));
                enrollment.setCourseCode(rs.getString("courseCode"));
                enrollment.setCourseName(rs.getString("courseName"));
                enrollments.add(enrollment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return enrollments;
    }

    /**
     * Get active enrollments by student (currently enrolled courses)
     */
    public List<Enrollment> getActiveEnrollments(int stdId) {
        List<Enrollment> enrollments = new ArrayList<>();
        String query = "SELECT e.*, c.courseCode, c.courseName, c.credits " +
                "FROM enrollment e " +
                "JOIN course c ON e.CourseID = c.courseID " +
                "WHERE e.StdID = ? AND e.Status = 'Enrolled' " +
                "ORDER BY c.courseCode";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Enrollment enrollment = extractEnrollmentFromResultSet(rs);
                enrollment.setCourseCode(rs.getString("courseCode"));
                enrollment.setCourseName(rs.getString("courseName"));
                enrollment.setCredits(rs.getInt("credits"));
                enrollments.add(enrollment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return enrollments;
    }

    /**
     * Helper method to extract Enrollment object from ResultSet
     */
    private Enrollment extractEnrollmentFromResultSet(ResultSet rs) throws SQLException {
        Enrollment enrollment = new Enrollment();
        enrollment.setEnrollmentId(rs.getInt("EnrollmentID"));
        enrollment.setStdId(rs.getInt("StdID"));
        enrollment.setCourseId(rs.getInt("CourseID"));
        enrollment.setSemester(rs.getString("Semester"));
        enrollment.setBatchYear(rs.getInt("BatchYear"));
        enrollment.setSecCode(rs.getString("SecCode"));
        enrollment.setEnrollmentDate(rs.getDate("EnrollmentDate"));
        enrollment.setStatus(rs.getString("Status"));
        return enrollment;
    }
}
