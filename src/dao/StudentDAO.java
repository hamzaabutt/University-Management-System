package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import models.Enrollment;
import models.Student;
import utils.DatabaseConnection;

/**
 * Student Data Access Object
 * Handles all database operations related to students
 */
public class StudentDAO {
    private Connection connection;

    public StudentDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Get student by ID
     */
    public Student getStudentById(int stdId) {
        Student student = null;
        String query = "SELECT * FROM student_personal_data WHERE StdID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                student = extractStudentFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return student;
    }

    /**
     * Authenticate student login
     */
    public Student authenticate(int stdId, String password) {
        Student student = null;
        String query = "SELECT * FROM student_personal_data WHERE StdID = ? AND password = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                student = extractStudentFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return student;
    }

    /**
     * Update student contact information
     */
    public boolean updateStudent(int stdId, String contactNo, String email, String address) {
        String query = "UPDATE student_personal_data SET contactNo = ?, Email = ?, Address = ? WHERE StdID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, contactNo);
            stmt.setString(2, email);
            stmt.setString(3, address);
            stmt.setInt(4, stdId);

            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get all enrolled courses for a student
     */
    public List<Enrollment> getEnrolledCourses(int stdId) {
        List<Enrollment> enrollments = new ArrayList<>();
        String query = "SELECT e.*, c.courseCode, c.courseName, c.credits " +
                "FROM enrollment e " +
                "JOIN course c ON e.CourseID = c.courseID " +
                "WHERE e.StdID = ? AND e.Status = 'Enrolled' " +
                "ORDER BY e.Semester DESC";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Enrollment enrollment = new Enrollment();
                enrollment.setEnrollmentId(rs.getInt("EnrollmentID"));
                enrollment.setStdId(rs.getInt("StdID"));
                enrollment.setCourseId(rs.getInt("CourseID"));
                enrollment.setSemester(rs.getString("Semester"));
                enrollment.setBatchYear(rs.getInt("BatchYear"));
                enrollment.setSecCode(rs.getString("SecCode"));
                enrollment.setEnrollmentDate(rs.getDate("EnrollmentDate"));
                enrollment.setStatus(rs.getString("Status"));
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
     * Get all students (for staff use)
     */
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String query = "SELECT * FROM student_personal_data ORDER BY StdID";

        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                students.add(extractStudentFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return students;
    }

    /**
     * Get students by department
     */
    public List<Student> getStudentsByDepartment(int deptId) {
        List<Student> students = new ArrayList<>();
        String query = "SELECT * FROM student_personal_data WHERE DeptID = ? ORDER BY StdID";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, deptId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                students.add(extractStudentFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return students;
    }

    /**
     * Helper method to extract Student object from ResultSet
     */
    private Student extractStudentFromResultSet(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setStdId(rs.getInt("StdID"));
        student.setFirstName(rs.getString("FirstName"));
        student.setLastName(rs.getString("LastName"));
        student.setContactNo(rs.getString("contactNo"));
        student.setEmail(rs.getString("Email"));
        student.setAddress(rs.getString("Address"));
        student.setGender(rs.getString("Gender"));
        student.setDateOfBirth(rs.getDate("DateOfBirth"));
        student.setEnrollmentDate(rs.getDate("EnrollmentDate"));
        student.setDeptId(rs.getInt("DeptID"));
        student.setBatchYear(rs.getInt("BatchYear"));
        student.setSecCode(rs.getString("SecCode"));
        student.setPassword(rs.getString("password"));
        return student;
    }
}
