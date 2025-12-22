package dao;

import models.Grade;
import utils.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    // Add this method to validate grade entry date
/**
 * Validate if grade can be entered before course completion (trg_validate_grade_entry_date trigger)
 * Returns: true if allowed, false if course not completed yet
 */
public boolean validateGradeEntryDate(int courseId, String semester) {
    String query = "SELECT MAX(AttendanceDate) as lastAttendance " +
                   "FROM attendance " +
                   "WHERE CourseID = ? AND Semester = ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, courseId);
        stmt.setString(2, semester);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            Date lastAttendance = rs.getDate("lastAttendance");
            // If no attendance records, assume course hasn't started
            if (lastAttendance == null) {
                return false; // No attendance recorded yet
            }
            
            // Check if today is after the last attendance date (course completed)
            Date today = new Date(System.currentTimeMillis());
            return today.after(lastAttendance);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}

/**
 * Add grade with date validation (trg_validate_grade_entry_date)
 */
public boolean addGradeWithValidation(int stdId, int courseId, String semester, int academicYear,
        BigDecimal marksObtained, BigDecimal totalMarks, int credits, int empId) {
    
    // First validate if grade entry is allowed
    if (!validateGradeEntryDate(courseId, semester)) {
        System.err.println("Cannot enter grades before course completion!");
        return false;
    }
    
    // If validation passes, add the grade
    return addGrade(stdId, courseId, semester, academicYear, marksObtained, totalMarks, credits, empId);
}
/**
 * Get grade by ID
 */
public Grade getGradeById(int gradeId) {
    Grade grade = null;
    String query = "SELECT g.*, c.courseCode, c.courseName " +
                   "FROM grades g " +
                   "JOIN course c ON g.CourseID = c.courseID " +
                   "WHERE g.GradeID = ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, gradeId);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            grade = extractGradeFromResultSet(rs);
            grade.setCourseCode(rs.getString("courseCode"));
            grade.setCourseName(rs.getString("courseName"));
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return grade;
}

/**
 * Check if student has passed a specific course
 */
public boolean hasPassedCourse(int stdId, int courseId) {
    String query = "SELECT COUNT(*) as count FROM grades " +
                   "WHERE StdID = ? AND CourseID = ? AND Status = 'Pass'";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, stdId);
        stmt.setInt(2, courseId);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            return rs.getInt("count") > 0;
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}

/**
 * Get student's failed courses
 */
public List<Grade> getFailedCourses(int stdId) {
    List<Grade> grades = new ArrayList<>();
    String query = "SELECT g.*, c.courseCode, c.courseName " +
                   "FROM grades g " +
                   "JOIN course c ON g.CourseID = c.courseID " +
                   "WHERE g.StdID = ? AND g.Status = 'Fail' " +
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
 * Batch update grades for a course (for faculty use)
 */
public int batchUpdateGrades(int courseId, String semester, int academicYear, 
                             Map<Integer, BigDecimal> studentMarks) {
    int updated = 0;
    String query = "UPDATE grades SET MarksObtained = ?, " +
                   "Status = CASE WHEN (?/TotalMarks)*100 >= 60 THEN 'Pass' ELSE 'Fail' END " +
                   "WHERE CourseID = ? AND Semester = ? AND AcademicYear = ? AND StdID = ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        for (Map.Entry<Integer, BigDecimal> entry : studentMarks.entrySet()) {
            stmt.setBigDecimal(1, entry.getValue());
            stmt.setBigDecimal(2, entry.getValue());
            stmt.setInt(3, courseId);
            stmt.setString(4, semester);
            stmt.setInt(5, academicYear);
            stmt.setInt(6, entry.getKey());
            
            updated += stmt.executeUpdate();
            stmt.clearParameters();
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return updated;
}

/**
 * Get course prerequisites completion status for a student
 */
public Map<Integer, Boolean> getPrerequisitesStatus(int stdId, int courseId) {
    Map<Integer, Boolean> prereqStatus = new HashMap<>();
    String query = "SELECT cp.prereqID, " +
                   "CASE WHEN EXISTS (SELECT 1 FROM grades g WHERE g.StdID = ? " +
                   "AND g.CourseID = cp.prereqID AND g.Status = 'Pass') THEN 1 ELSE 0 END as passed " +
                   "FROM course_prerequisite cp " +
                   "WHERE cp.courseID = ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, stdId);
        stmt.setInt(2, courseId);
        ResultSet rs = stmt.executeQuery();
        
        while (rs.next()) {
            int prereqId = rs.getInt("prereqID");
            boolean passed = rs.getInt("passed") == 1;
            prereqStatus.put(prereqId, passed);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return prereqStatus;
}
/**
 * Submit final grades with transaction support
 */
public boolean submitFinalGradesWithTransaction(int courseId, String semester, 
        int academicYear, Map<Integer, BigDecimal> studentMarks, int empId) {
    
    Connection conn = null;
    try {
        conn = DatabaseConnection.getInstance().getConnection();
        conn.setAutoCommit(false); // Start transaction
        
        // First, validate all marks
        for (Map.Entry<Integer, BigDecimal> entry : studentMarks.entrySet()) {
            if (entry.getValue().compareTo(BigDecimal.ZERO) < 0) {
                conn.rollback();
                return false; // Invalid negative marks
            }
            
            // Validate grade entry date for each student
            String validateQuery = "SELECT MAX(AttendanceDate) FROM attendance " +
                                   "WHERE CourseID = ? AND Semester = ?";
            try (PreparedStatement validateStmt = conn.prepareStatement(validateQuery)) {
                validateStmt.setInt(1, courseId);
                validateStmt.setString(2, semester);
                ResultSet rs = validateStmt.executeQuery();
                
                if (rs.next()) {
                    Date lastAttendance = rs.getDate(1);
                    Date today = new Date(System.currentTimeMillis());
                    
                    if (lastAttendance != null && today.before(lastAttendance)) {
                        conn.rollback();
                        return false; // Cannot enter grades before course completion
                    }
                }
            }
        }
        
        // Insert/Update grades
        String gradeQuery = "INSERT INTO grades (StdID, CourseID, Semester, AcademicYear, " +
                           "MarksObtained, TotalMarks, Credits, empID) " +
                           "VALUES (?, ?, ?, ?, ?, 100, " +
                           "(SELECT Credits FROM course WHERE courseID = ?), ?) " +
                           "ON DUPLICATE KEY UPDATE MarksObtained = ?";
        
        try (PreparedStatement gradeStmt = conn.prepareStatement(gradeQuery)) {
            for (Map.Entry<Integer, BigDecimal> entry : studentMarks.entrySet()) {
                gradeStmt.setInt(1, entry.getKey()); // StdID
                gradeStmt.setInt(2, courseId);
                gradeStmt.setString(3, semester);
                gradeStmt.setInt(4, academicYear);
                gradeStmt.setBigDecimal(5, entry.getValue()); // MarksObtained
                gradeStmt.setInt(6, courseId); // For Credits subquery
                gradeStmt.setInt(7, empId);
                gradeStmt.setBigDecimal(8, entry.getValue()); // For UPDATE
                
                gradeStmt.executeUpdate();
                gradeStmt.clearParameters();
            }
        }
        
        conn.commit(); // Commit transaction
        return true;
        
    } catch (SQLException e) {
        try {
            if (conn != null) conn.rollback();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        e.printStackTrace();
        return false;
    } finally {
        try {
            if (conn != null) conn.setAutoCommit(true);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
}
