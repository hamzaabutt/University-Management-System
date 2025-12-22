package dao;

import models.Enrollment;
import utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
    /**
 * Complete student enrollment (sp_CompleteStudentEnrollment procedure)
 */
public String completeStudentEnrollment(int stdId, int offeringId) {
    String result = "";
    String sql = "{CALL sp_CompleteStudentEnrollment(?, ?, ?)}";
    
    try (CallableStatement stmt = connection.prepareCall(sql)) {
        stmt.setInt(1, stdId);
        stmt.setInt(2, offeringId);
        stmt.registerOutParameter(3, java.sql.Types.VARCHAR);
        
        stmt.execute();
        result = stmt.getString(3);
        
    } catch (SQLException e) {
        result = "Enrollment failed: " + e.getMessage();
        
        // Handle specific trigger errors
        String errorMsg = e.getMessage();
        if (errorMsg.contains("Section has reached maximum capacity")) {
            result = "Enrollment failed: Section is full.";
        } else if (errorMsg.contains("Prerequisites not met")) {
            result = "Enrollment failed: Prerequisites not satisfied.";
        } else if (errorMsg.contains("Duplicate enrollment")) {
            result = "Enrollment failed: Already enrolled in this course.";
        } else if (errorMsg.contains("Student does not exist")) {
            result = "Enrollment failed: Invalid student ID.";
        } else if (errorMsg.contains("Course offering does not exist")) {
            result = "Enrollment failed: Invalid course offering ID.";
        }
        
        e.printStackTrace();
    }
    
    return result;
}
/**
 * Check if student is already enrolled in a course
 */
public boolean isAlreadyEnrolled(int stdId, int courseId, String semester, int batchYear) {
    String query = "SELECT COUNT(*) as count FROM enrollment " +
                   "WHERE StdID = ? AND CourseID = ? AND Semester = ? " +
                   "AND BatchYear = ? AND Status = 'Enrolled'";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, stdId);
        stmt.setInt(2, courseId);
        stmt.setString(3, semester);
        stmt.setInt(4, batchYear);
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
 * Get course offering enrollment count
 */
public int getCourseEnrollmentCount(int courseId, String semester, int batchYear, String secCode) {
    String query = "SELECT COUNT(*) as count FROM enrollment " +
                   "WHERE CourseID = ? AND Semester = ? " +
                   "AND BatchYear = ? AND SecCode = ? AND Status = 'Enrolled'";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, courseId);
        stmt.setString(2, semester);
        stmt.setInt(3, batchYear);
        stmt.setString(4, secCode);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            return rs.getInt("count");
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return 0;
}

/**
 * Check course prerequisites for a student
 */
public Map<Integer, Boolean> checkPrerequisites(int stdId, int courseId) {
    Map<Integer, Boolean> prereqStatus = new java.util.HashMap<>();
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
 * Get enrollment by ID
 */
public Enrollment getEnrollmentById(int enrollmentId) {
    Enrollment enrollment = null;
    String query = "SELECT e.*, c.courseCode, c.courseName, s.FirstName, s.LastName " +
                   "FROM enrollment e " +
                   "JOIN course c ON e.CourseID = c.courseID " +
                   "JOIN student_personal_data s ON e.StdID = s.StdID " +
                   "WHERE e.EnrollmentID = ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, enrollmentId);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            enrollment = extractEnrollmentFromResultSet(rs);
            enrollment.setCourseCode(rs.getString("courseCode"));
            enrollment.setCourseName(rs.getString("courseName"));
            enrollment.setStudentName(rs.getString("FirstName") + " " + rs.getString("LastName"));
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return enrollment;
}

/**
 * Update enrollment status
 */
public boolean updateEnrollmentStatus(int enrollmentId, String status, String remarks) {
    String query = "UPDATE enrollment SET Status = ? WHERE EnrollmentID = ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setString(1, status);
        stmt.setInt(2, enrollmentId);
        
        int rows = stmt.executeUpdate();
        
        // Log the status change if needed
        if (rows > 0 && remarks != null && !remarks.isEmpty()) {
            logEnrollmentStatusChange(enrollmentId, status, remarks);
        }
        
        return rows > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

/**
 * Log enrollment status changes
 */
private void logEnrollmentStatusChange(int enrollmentId, String newStatus, String remarks) {
    String query = "INSERT INTO enrollment_log (enrollmentID, newStatus, remarks, changedDate) " +
                   "VALUES (?, ?, ?, NOW())";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, enrollmentId);
        stmt.setString(2, newStatus);
        stmt.setString(3, remarks);
        stmt.executeUpdate();
    } catch (SQLException e) {
        // Log error but don't fail the main operation
        System.err.println("Failed to log enrollment status change: " + e.getMessage());
    }
}
/**
 * Enroll student with transaction and validation
 */
public boolean enrollStudentWithTransaction(int stdId, int courseId, String semester,
        int batchYear, String secCode, int offeringId) {
    
    Connection conn = null;
    try {
        conn = DatabaseConnection.getInstance().getConnection();
        conn.setAutoCommit(false); // Start transaction
        
        // 1. Check if student exists
        String checkStudentQuery = "SELECT StdID FROM student_personal_data WHERE StdID = ?";
        try (PreparedStatement checkStudentStmt = conn.prepareStatement(checkStudentQuery)) {
            checkStudentStmt.setInt(1, stdId);
            ResultSet rs = checkStudentStmt.executeQuery();
            if (!rs.next()) {
                conn.rollback();
                return false; // Student doesn't exist
            }
        }
        
        // 2. Check if already enrolled
        String checkEnrollmentQuery = "SELECT EnrollmentID FROM enrollment " +
                                     "WHERE StdID = ? AND CourseID = ? AND Semester = ? " +
                                     "AND BatchYear = ? AND Status = 'Enrolled'";
        try (PreparedStatement checkEnrollmentStmt = conn.prepareStatement(checkEnrollmentQuery)) {
            checkEnrollmentStmt.setInt(1, stdId);
            checkEnrollmentStmt.setInt(2, courseId);
            checkEnrollmentStmt.setString(3, semester);
            checkEnrollmentStmt.setInt(4, batchYear);
            ResultSet rs = checkEnrollmentStmt.executeQuery();
            if (rs.next()) {
                conn.rollback();
                return false; // Already enrolled
            }
        }
        
        // 3. Check course offering capacity
        String capacityQuery = "SELECT MaxStudents, CurrentStudents FROM course_offering " +
                              "WHERE OfferingID = ? FOR UPDATE";
        int maxStudents = 0;
        int currentStudents = 0;
        
        try (PreparedStatement capacityStmt = conn.prepareStatement(capacityQuery)) {
            capacityStmt.setInt(1, offeringId);
            ResultSet rs = capacityStmt.executeQuery();
            if (rs.next()) {
                maxStudents = rs.getInt("MaxStudents");
                currentStudents = rs.getInt("CurrentStudents");
            } else {
                conn.rollback();
                return false; // Offering doesn't exist
            }
        }
        
        if (currentStudents >= maxStudents) {
            conn.rollback();
            return false; // Section full
        }
        
        // 4. Check prerequisites
        String prereqQuery = "SELECT COUNT(*) as missing FROM course_prerequisite cp " +
                            "WHERE cp.courseID = ? AND NOT EXISTS (" +
                            "SELECT 1 FROM grades g WHERE g.StdID = ? " +
                            "AND g.CourseID = cp.prereqID AND g.Status = 'Pass')";
        
        try (PreparedStatement prereqStmt = conn.prepareStatement(prereqQuery)) {
            prereqStmt.setInt(1, courseId);
            prereqStmt.setInt(2, stdId);
            ResultSet rs = prereqStmt.executeQuery();
            if (rs.next() && rs.getInt("missing") > 0) {
                conn.rollback();
                return false; // Prerequisites not met
            }
        }
        
        // 5. Create enrollment
        String enrollmentQuery = "INSERT INTO enrollment (StdID, CourseID, Semester, " +
                                "BatchYear, SecCode, EnrollmentDate, Status) " +
                                "VALUES (?, ?, ?, ?, ?, CURDATE(), 'Enrolled')";
        
        try (PreparedStatement enrollmentStmt = conn.prepareStatement(enrollmentQuery)) {
            enrollmentStmt.setInt(1, stdId);
            enrollmentStmt.setInt(2, courseId);
            enrollmentStmt.setString(3, semester);
            enrollmentStmt.setInt(4, batchYear);
            enrollmentStmt.setString(5, secCode);
            
            int rows = enrollmentStmt.executeUpdate();
            if (rows == 0) {
                conn.rollback();
                return false;
            }
        }
        
        // 6. Update course offering current students count
        String updateOfferingQuery = "UPDATE course_offering SET CurrentStudents = CurrentStudents + 1 " +
                                    "WHERE OfferingID = ?";
        
        try (PreparedStatement updateStmt = conn.prepareStatement(updateOfferingQuery)) {
            updateStmt.setInt(1, offeringId);
            updateStmt.executeUpdate();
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

/**
 * Batch enroll multiple students in a course with transaction
 */
public boolean batchEnrollStudentsWithTransaction(int courseId, String semester,
        int batchYear, String secCode, List<Integer> studentIds) {
    
    Connection conn = null;
    try {
        conn = DatabaseConnection.getInstance().getConnection();
        conn.setAutoCommit(false);
        
        // Check course capacity first
        String capacityQuery = "SELECT MaxStudents, CurrentStudents FROM course_offering co " +
                              "WHERE co.CourseID = ? AND co.Semester = ? " +
                              "AND co.BatchYear = ? AND co.SecCode = ? FOR UPDATE";
        
        int maxStudents = 0;
        int currentStudents = 0;
        
        try (PreparedStatement capacityStmt = conn.prepareStatement(capacityQuery)) {
            capacityStmt.setInt(1, courseId);
            capacityStmt.setString(2, semester);
            capacityStmt.setInt(3, batchYear);
            capacityStmt.setString(4, secCode);
            ResultSet rs = capacityStmt.executeQuery();
            
            if (rs.next()) {
                maxStudents = rs.getInt("MaxStudents");
                currentStudents = rs.getInt("CurrentStudents");
            } else {
                conn.rollback();
                return false; // Course offering doesn't exist
            }
        }
        
        // Check if batch will exceed capacity
        if (currentStudents + studentIds.size() > maxStudents) {
            conn.rollback();
            return false; // Would exceed capacity
        }
        
        // Batch enroll students
        String enrollmentQuery = "INSERT INTO enrollment (StdID, CourseID, Semester, " +
                                "BatchYear, SecCode, EnrollmentDate, Status) " +
                                "VALUES (?, ?, ?, ?, ?, CURDATE(), 'Enrolled') " +
                                "ON DUPLICATE KEY UPDATE Status = 'Enrolled'";
        
        try (PreparedStatement enrollmentStmt = conn.prepareStatement(enrollmentQuery)) {
            for (int studentId : studentIds) {
                enrollmentStmt.setInt(1, studentId);
                enrollmentStmt.setInt(2, courseId);
                enrollmentStmt.setString(3, semester);
                enrollmentStmt.setInt(4, batchYear);
                enrollmentStmt.setString(5, secCode);
                enrollmentStmt.addBatch();
            }
            
            int[] results = enrollmentStmt.executeBatch();
            
            // Check all inserts were successful
            for (int result : results) {
                if (result == PreparedStatement.EXECUTE_FAILED) {
                    conn.rollback();
                    return false;
                }
            }
        }
        
        // Update course offering count
        String updateQuery = "UPDATE course_offering SET CurrentStudents = CurrentStudents + ? " +
                            "WHERE CourseID = ? AND Semester = ? " +
                            "AND BatchYear = ? AND SecCode = ?";
        
        try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
            updateStmt.setInt(1, studentIds.size());
            updateStmt.setInt(2, courseId);
            updateStmt.setString(3, semester);
            updateStmt.setInt(4, batchYear);
            updateStmt.setString(5, secCode);
            updateStmt.executeUpdate();
        }
        
        conn.commit();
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
