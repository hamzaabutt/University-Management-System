package dao;

import models.Grade;
import utils.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Grade Data Access Object
 * Handles all database operations related to grades and GPA calculations
 */
public class GradeDAO {
    private Connection connection;

    public GradeDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Add a new grade
     */
    public boolean addGrade(int stdId, int courseId, String semester, int academicYear,
            BigDecimal marksObtained, BigDecimal totalMarks, int credits, int empId) {
        String query = "INSERT INTO grades (StdID, CourseID, Semester, AcademicYear, MarksObtained, " +
                "TotalMarks, Credits, empID) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            stmt.setInt(2, courseId);
            stmt.setString(3, semester);
            stmt.setInt(4, academicYear);
            stmt.setBigDecimal(5, marksObtained);
            stmt.setBigDecimal(6, totalMarks);
            stmt.setInt(7, credits);
            stmt.setInt(8, empId);

            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Update an existing grade
     */
    public boolean updateGrade(int gradeId, BigDecimal marksObtained, BigDecimal totalMarks) {
        String query = "UPDATE grades SET MarksObtained = ?, TotalMarks = ? WHERE GradeID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setBigDecimal(1, marksObtained);
            stmt.setBigDecimal(2, totalMarks);
            stmt.setInt(3, gradeId);

            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get grades by student
     */
    public List<Grade> getGradesByStudent(int stdId) {
        List<Grade> grades = new ArrayList<>();
        String query = "SELECT g.*, c.courseCode, c.courseName " +
                "FROM grades g " +
                "JOIN course c ON g.CourseID = c.courseID " +
                "WHERE g.StdID = ? " +
                "ORDER BY g.AcademicYear DESC, g.Semester DESC";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Grade grade = extractGradeFromResultSet(rs);
                grade.setCourseCode(rs.getString("courseCode"));
                grade.setCourseName(rs.getString("courseName"));
                grades.add(grade);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return grades;
    }

    /**
     * Get grades by course
     */
    public List<Grade> getGradesByCourse(int courseId, String semester, int academicYear) {
        List<Grade> grades = new ArrayList<>();
        String query = "SELECT g.*, s.FirstName, s.LastName, c.courseCode, c.courseName " +
                "FROM grades g " +
                "JOIN student_personal_data s ON g.StdID = s.StdID " +
                "JOIN course c ON g.CourseID = c.courseID " +
                "WHERE g.CourseID = ? AND g.Semester = ? AND g.AcademicYear = ? " +
                "ORDER BY s.FirstName";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, courseId);
            stmt.setString(2, semester);
            stmt.setInt(3, academicYear);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Grade grade = extractGradeFromResultSet(rs);
                grade.setStudentName(rs.getString("FirstName") + " " + rs.getString("LastName"));
                grade.setCourseCode(rs.getString("courseCode"));
                grade.setCourseName(rs.getString("courseName"));
                grades.add(grade);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return grades;
    }

    /**
     * Calculate GPA for a specific semester
     */
    public double calculateGPA(int stdId, String semester, int academicYear) {
        double gpa = 0.0;
        String query = "SELECT SUM(GradePoint * Credits) as totalPoints, SUM(Credits) as totalCredits " +
                "FROM grades " +
                "WHERE StdID = ? AND Semester = ? AND AcademicYear = ? AND Status = 'Pass'";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            stmt.setString(2, semester);
            stmt.setInt(3, academicYear);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                double totalPoints = rs.getDouble("totalPoints");
                int totalCredits = rs.getInt("totalCredits");

                if (totalCredits > 0) {
                    gpa = totalPoints / totalCredits;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return Math.round(gpa * 100.0) / 100.0;
    }

    /**
     * Calculate CGPA for all completed semesters
     */
    public double calculateCGPA(int stdId) {
        double cgpa = 0.0;
        String query = "SELECT SUM(GradePoint * Credits) as totalPoints, SUM(Credits) as totalCredits " +
                "FROM grades " +
                "WHERE StdID = ? AND Status = 'Pass'";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                double totalPoints = rs.getDouble("totalPoints");
                int totalCredits = rs.getInt("totalCredits");

                if (totalCredits > 0) {
                    cgpa = totalPoints / totalCredits;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return Math.round(cgpa * 100.0) / 100.0;
    }

    /**
     * Get semester-wise GPA for a student
     */
    public List<Object[]> getSemesterWiseGPA(int stdId) {
        List<Object[]> semesterGPAs = new ArrayList<>();
        String query = "SELECT Semester, AcademicYear, " +
                "SUM(GradePoint * Credits) / SUM(Credits) as GPA, " +
                "SUM(Credits) as TotalCredits " +
                "FROM grades " +
                "WHERE StdID = ? AND Status = 'Pass' " +
                "GROUP BY Semester, AcademicYear " +
                "ORDER BY AcademicYear DESC, Semester DESC";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, stdId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Object[] semesterGPA = new Object[4];
                semesterGPA[0] = rs.getString("Semester");
                semesterGPA[1] = rs.getInt("AcademicYear");
                semesterGPA[2] = Math.round(rs.getDouble("GPA") * 100.0) / 100.0;
                semesterGPA[3] = rs.getInt("TotalCredits");
                semesterGPAs.add(semesterGPA);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return semesterGPAs;
    }

    /**
     * Helper method to extract Grade object from ResultSet
     */
    private Grade extractGradeFromResultSet(ResultSet rs) throws SQLException {
        Grade grade = new Grade();
        grade.setGradeId(rs.getInt("GradeID"));
        grade.setStdId(rs.getInt("StdID"));
        grade.setCourseId(rs.getInt("CourseID"));
        grade.setSemester(rs.getString("Semester"));
        grade.setAcademicYear(rs.getInt("AcademicYear"));
        grade.setMarksObtained(rs.getBigDecimal("MarksObtained"));
        grade.setTotalMarks(rs.getBigDecimal("TotalMarks"));
        grade.setGradePoint(rs.getBigDecimal("GradePoint"));
        grade.setGradeLetter(rs.getString("GradeLetter"));
        grade.setCredits(rs.getInt("Credits"));
        grade.setStatus(rs.getString("Status"));
        grade.setEmpId(rs.getInt("empID"));
        grade.setCreatedAt(rs.getTimestamp("CreatedAt"));
        return grade;
    }
}
