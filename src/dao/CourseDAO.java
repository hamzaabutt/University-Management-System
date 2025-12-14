package dao;

import models.Course;
import models.CourseOffering;
import utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Course Data Access Object
 * Handles all database operations related to courses and course offerings
 */
public class CourseDAO {
    private Connection connection;

    public CourseDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Get all courses
     */
    public List<Course> getAllCourses() {
        List<Course> courses = new ArrayList<>();
        String query = "SELECT * FROM course ORDER BY courseCode";

        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                courses.add(extractCourseFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return courses;
    }

    /**
     * Get course by ID
     */
    public Course getCourseById(int courseId) {
        Course course = null;
        String query = "SELECT * FROM course WHERE courseID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, courseId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                course = extractCourseFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return course;
    }

    /**
     * Get courses by department
     */
    public List<Course> getCoursesByDept(int deptId) {
        List<Course> courses = new ArrayList<>();
        String query = "SELECT * FROM course WHERE DeptID = ? ORDER BY courseCode";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, deptId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                courses.add(extractCourseFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return courses;
    }

    /**
     * Get all course offerings
     */
    public List<CourseOffering> getAllOfferings() {
        List<CourseOffering> offerings = new ArrayList<>();
        String query = "SELECT co.*, c.courseCode, c.courseName, e.FirstName, e.LastName " +
                "FROM course_offering co " +
                "JOIN course c ON co.CourseID = c.courseID " +
                "JOIN employee_personal_data e ON co.empID = e.empID " +
                "ORDER BY co.OfferingID";

        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                CourseOffering offering = extractOfferingFromResultSet(rs);
                offering.setCourseCode(rs.getString("courseCode"));
                offering.setCourseName(rs.getString("courseName"));
                offering.setFacultyName(rs.getString("FirstName") + " " + rs.getString("LastName"));
                offerings.add(offering);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return offerings;
    }

    /**
     * Get course offerings by faculty
     */
    public List<CourseOffering> getOfferingsByFaculty(int empId) {
        List<CourseOffering> offerings = new ArrayList<>();
        String query = "SELECT co.*, c.courseCode, c.courseName " +
                "FROM course_offering co " +
                "JOIN course c ON co.CourseID = c.courseID " +
                "WHERE co.empID = ? " +
                "ORDER BY co.Semester DESC, c.courseCode";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, empId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                CourseOffering offering = extractOfferingFromResultSet(rs);
                offering.setCourseCode(rs.getString("courseCode"));
                offering.setCourseName(rs.getString("courseName"));
                offerings.add(offering);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return offerings;
    }

    /**
     * Get course offering by ID
     */
    public CourseOffering getOfferingById(int offeringId) {
        CourseOffering offering = null;
        String query = "SELECT co.*, c.courseCode, c.courseName, e.FirstName, e.LastName " +
                "FROM course_offering co " +
                "JOIN course c ON co.CourseID = c.courseID " +
                "JOIN employee_personal_data e ON co.empID = e.empID " +
                "WHERE co.OfferingID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, offeringId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                offering = extractOfferingFromResultSet(rs);
                offering.setCourseCode(rs.getString("courseCode"));
                offering.setCourseName(rs.getString("courseName"));
                offering.setFacultyName(rs.getString("FirstName") + " " + rs.getString("LastName"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return offering;
    }

    /**
     * Helper method to extract Course object from ResultSet
     */
    private Course extractCourseFromResultSet(ResultSet rs) throws SQLException {
        Course course = new Course();
        course.setCourseId(rs.getInt("courseID"));
        course.setCourseCode(rs.getString("courseCode"));
        course.setCourseName(rs.getString("courseName"));
        course.setCredits(rs.getInt("credits"));
        course.setDeptId(rs.getInt("DeptID"));
        return course;
    }

    /**
     * Helper method to extract CourseOffering object from ResultSet
     */
    private CourseOffering extractOfferingFromResultSet(ResultSet rs) throws SQLException {
        CourseOffering offering = new CourseOffering();
        offering.setOfferingId(rs.getInt("OfferingID"));
        offering.setCourseId(rs.getInt("CourseID"));
        offering.setEmpId(rs.getInt("empID"));
        offering.setSemester(rs.getString("Semester"));
        offering.setBatchYear(rs.getInt("BatchYear"));
        offering.setSecCode(rs.getString("SecCode"));
        offering.setMaxStudents(rs.getInt("MaxStudents"));
        offering.setCurrentStudents(rs.getInt("CurrentStudents"));
        return offering;
    }
}
