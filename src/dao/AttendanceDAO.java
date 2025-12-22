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
    /**
 * Batch process attendance for all students in a course (sp_BatchProcessAttendance procedure)
 */
public boolean batchProcessAttendance(int courseId, String semester, Date attendanceDate, 
                                      String status) {
    String sql = "{CALL sp_BatchProcessAttendance(?, ?, ?, ?)}";
    
    try (CallableStatement stmt = connection.prepareCall(sql)) {
        stmt.setInt(1, courseId);
        stmt.setString(2, semester);
        stmt.setDate(3, attendanceDate);
        stmt.setString(4, status);
        
        boolean hasResults = stmt.execute();
        
        // Check if procedure returned success message
        if (hasResults) {
            ResultSet rs = stmt.getResultSet();
            if (rs.next()) {
                String result = rs.getString(1);
                return result.contains("successfully");
            }
        }
        return true;
        
    } catch (SQLException e) {
        System.err.println("Batch attendance processing failed: " + e.getMessage());
        e.printStackTrace();
        return false;
    }
}

/**
 * Batch mark attendance for all enrolled students in a course
 * Alternative to stored procedure
 */
public boolean batchMarkAttendance(int courseId, String semester, Date attendanceDate, 
                                   String status, String remarks) {
    String query = "INSERT INTO attendance (StdID, CourseID, Semester, AttendanceDate, Status, Remarks) " +
                  "SELECT e.StdID, ?, ?, ?, ?, ? " +
                  "FROM enrollment e " +
                  "WHERE e.CourseID = ? AND e.Semester = ? AND e.Status = 'Enrolled' " +
                  "ON DUPLICATE KEY UPDATE Status = VALUES(Status), Remarks = VALUES(Remarks)";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, courseId);
        stmt.setString(2, semester);
        stmt.setDate(3, attendanceDate);
        stmt.setString(4, status);
        stmt.setString(5, remarks);
        stmt.setInt(6, courseId);
        stmt.setString(7, semester);
        
        int rows = stmt.executeUpdate();
        return rows > 0;
    } catch (SQLException e) {
        System.err.println("Batch attendance marking failed: " + e.getMessage());
        e.printStackTrace();
        return false;
    }
}
/**
 * Check if attendance already exists for a student on a specific date
 */
public boolean attendanceExists(int stdId, int courseId, Date attendanceDate) {
    String query = "SELECT COUNT(*) as count FROM attendance " +
                   "WHERE StdID = ? AND CourseID = ? AND AttendanceDate = ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, stdId);
        stmt.setInt(2, courseId);
        stmt.setDate(3, attendanceDate);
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
 * Update attendance record
 */
public boolean updateAttendance(int attendanceId, String status, String remarks) {
    String query = "UPDATE attendance SET Status = ?, Remarks = ? WHERE AttendanceID = ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setString(1, status);
        stmt.setString(2, remarks);
        stmt.setInt(3, attendanceId);
        
        int rows = stmt.executeUpdate();
        return rows > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

/**
 * Get attendance by ID
 */
public Attendance getAttendanceById(int attendanceId) {
    Attendance attendance = null;
    String query = "SELECT a.*, s.FirstName, s.LastName, c.courseCode, c.courseName " +
                   "FROM attendance a " +
                   "JOIN student_personal_data s ON a.StdID = s.StdID " +
                   "JOIN course c ON a.CourseID = c.courseID " +
                   "WHERE a.AttendanceID = ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, attendanceId);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            attendance = extractAttendanceFromResultSet(rs);
            attendance.setStudentName(rs.getString("FirstName") + " " + rs.getString("LastName"));
            attendance.setCourseCode(rs.getString("courseCode"));
            attendance.setCourseName(rs.getString("courseName"));
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return attendance;
}

/**
 * Get attendance summary by course for a specific date
 */
public List<Map<String, Object>> getAttendanceSummaryByDate(int courseId, String semester, Date date) {
    List<Map<String, Object>> summary = new ArrayList<>();
    String query = "SELECT a.Status, COUNT(*) as count " +
                   "FROM attendance a " +
                   "WHERE a.CourseID = ? AND a.Semester = ? AND a.AttendanceDate = ? " +
                   "GROUP BY a.Status";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, courseId);
        stmt.setString(2, semester);
        stmt.setDate(3, date);
        ResultSet rs = stmt.executeQuery();
        
        while (rs.next()) {
            Map<String, Object> row = new HashMap<>();
            row.put("status", rs.getString("Status"));
            row.put("count", rs.getInt("count"));
            summary.add(row);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return summary;
}

/**
 * Get students with low attendance (below threshold)
 */
public List<Map<String, Object>> getStudentsWithLowAttendance(int courseId, String semester, 
                                                              double thresholdPercentage) {
    List<Map<String, Object>> lowAttendanceStudents = new ArrayList<>();
    String query = "SELECT s.StdID, s.FirstName, s.LastName, " +
                   "COUNT(CASE WHEN a.Status = 'Present' THEN 1 END) as present_count, " +
                   "COUNT(*) as total_count, " +
                   "(COUNT(CASE WHEN a.Status = 'Present' THEN 1 END) * 100.0 / COUNT(*)) as percentage " +
                   "FROM enrollment e " +
                   "JOIN student_personal_data s ON e.StdID = s.StdID " +
                   "LEFT JOIN attendance a ON e.StdID = a.StdID AND e.CourseID = a.CourseID " +
                   "AND e.Semester = a.Semester " +
                   "WHERE e.CourseID = ? AND e.Semester = ? AND e.Status = 'Enrolled' " +
                   "GROUP BY s.StdID, s.FirstName, s.LastName " +
                   "HAVING percentage < ? OR total_count = 0 " +
                   "ORDER BY percentage ASC";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, courseId);
        stmt.setString(2, semester);
        stmt.setDouble(3, thresholdPercentage);
        ResultSet rs = stmt.executeQuery();
        
        while (rs.next()) {
            Map<String, Object> student = new HashMap<>();
            student.put("stdId", rs.getInt("StdID"));
            student.put("name", rs.getString("FirstName") + " " + rs.getString("LastName"));
            student.put("presentCount", rs.getInt("present_count"));
            student.put("totalCount", rs.getInt("total_count"));
            student.put("percentage", rs.getDouble("percentage"));
            lowAttendanceStudents.add(student);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return lowAttendanceStudents;
}

/**
 * Delete attendance record
 */
public boolean deleteAttendance(int attendanceId) {
    String query = "DELETE FROM attendance WHERE AttendanceID = ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, attendanceId);
        int rows = stmt.executeUpdate();
        return rows > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

/**
 * Get attendance records for a specific date range
 */
public List<Attendance> getAttendanceByDateRange(int courseId, String semester, 
                                                 Date startDate, Date endDate) {
    List<Attendance> attendances = new ArrayList<>();
    String query = "SELECT a.*, s.FirstName, s.LastName, c.courseCode, c.courseName " +
                   "FROM attendance a " +
                   "JOIN student_personal_data s ON a.StdID = s.StdID " +
                   "JOIN course c ON a.CourseID = c.courseID " +
                   "WHERE a.CourseID = ? AND a.Semester = ? " +
                   "AND a.AttendanceDate BETWEEN ? AND ? " +
                   "ORDER BY a.AttendanceDate, s.FirstName";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, courseId);
        stmt.setString(2, semester);
        stmt.setDate(3, startDate);
        stmt.setDate(4, endDate);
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
 * Batch mark attendance with transaction support
 */
public boolean batchMarkAttendanceWithTransaction(int courseId, String semester, 
                                                  Date attendanceDate, String defaultStatus) {
    
    Connection conn = null;
    try {
        conn = DatabaseConnection.getInstance().getConnection();
        conn.setAutoCommit(false); // Start transaction
        
        // Get all enrolled students for the course
        String enrolledStudentsQuery = "SELECT e.StdID FROM enrollment e " +
                                      "WHERE e.CourseID = ? AND e.Semester = ? " +
                                      "AND e.Status = 'Enrolled'";
        
        List<Integer> studentIds = new ArrayList<>();
        try (PreparedStatement studentsStmt = conn.prepareStatement(enrolledStudentsQuery)) {
            studentsStmt.setInt(1, courseId);
            studentsStmt.setString(2, semester);
            ResultSet rs = studentsStmt.executeQuery();
            
            while (rs.next()) {
                studentIds.add(rs.getInt("StdID"));
            }
        }
        
        if (studentIds.isEmpty()) {
            conn.rollback();
            return false; // No enrolled students
        }
        
        // Batch insert attendance records
        String attendanceQuery = "INSERT INTO attendance (StdID, CourseID, Semester, " +
                                "AttendanceDate, Status, Remarks) " +
                                "VALUES (?, ?, ?, ?, ?, 'Batch marked') " +
                                "ON DUPLICATE KEY UPDATE Status = VALUES(Status), " +
                                "Remarks = CONCAT(Remarks, '; Updated via batch')";
        
        int successCount = 0;
        try (PreparedStatement attendanceStmt = conn.prepareStatement(attendanceQuery)) {
            for (int studentId : studentIds) {
                // Check if attendance already exists
                String checkQuery = "SELECT AttendanceID FROM attendance " +
                                   "WHERE StdID = ? AND CourseID = ? " +
                                   "AND Semester = ? AND AttendanceDate = ?";
                
                boolean alreadyMarked = false;
                try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                    checkStmt.setInt(1, studentId);
                    checkStmt.setInt(2, courseId);
                    checkStmt.setString(3, semester);
                    checkStmt.setDate(4, attendanceDate);
                    ResultSet rs = checkStmt.executeQuery();
                    alreadyMarked = rs.next();
                }
                
                // If already marked, skip or update
                if (!alreadyMarked) {
                    attendanceStmt.setInt(1, studentId);
                    attendanceStmt.setInt(2, courseId);
                    attendanceStmt.setString(3, semester);
                    attendanceStmt.setDate(4, attendanceDate);
                    attendanceStmt.setString(5, defaultStatus);
                    
                    attendanceStmt.addBatch();
                    successCount++;
                }
            }
            
            if (successCount > 0) {
                int[] results = attendanceStmt.executeBatch();
                
                // Check all inserts were successful
                for (int result : results) {
                    if (result == PreparedStatement.EXECUTE_FAILED) {
                        conn.rollback();
                        return false;
                    }
                }
            }
        }
        
        // Log batch operation
        String logQuery = "INSERT INTO attendance_batch_log (courseID, semester, attendanceDate, " +
                         "markedCount, markedBy, markedDate) " +
                         "VALUES (?, ?, ?, ?, 'System', NOW())";
        
        try (PreparedStatement logStmt = conn.prepareStatement(logQuery)) {
            logStmt.setInt(1, courseId);
            logStmt.setString(2, semester);
            logStmt.setDate(3, attendanceDate);
            logStmt.setInt(4, successCount);
            logStmt.executeUpdate();
        }
        
        conn.commit(); // Commit transaction
        return successCount > 0;
        
    } catch (SQLException e) {
        try {
            if (conn != null) conn.rollback();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        System.err.println("Batch attendance transaction failed: " + e.getMessage());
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
 * Mark attendance for individual student with validation
 */
public boolean markAttendanceWithValidation(int stdId, int courseId, String semester,
        Date attendanceDate, String status, String remarks) {
    
    Connection conn = null;
    try {
        conn = DatabaseConnection.getInstance().getConnection();
        conn.setAutoCommit(false);
        
        // 1. Check if student is enrolled in the course
        String enrollmentQuery = "SELECT EnrollmentID FROM enrollment " +
                                "WHERE StdID = ? AND CourseID = ? AND Semester = ? " +
                                "AND Status = 'Enrolled'";
        
        try (PreparedStatement enrollmentStmt = conn.prepareStatement(enrollmentQuery)) {
            enrollmentStmt.setInt(1, stdId);
            enrollmentStmt.setInt(2, courseId);
            enrollmentStmt.setString(3, semester);
            ResultSet rs = enrollmentStmt.executeQuery();
            
            if (!rs.next()) {
                conn.rollback();
                return false; // Student not enrolled
            }
        }
        
        // 2. Check if attendance already exists for this date
        String checkQuery = "SELECT AttendanceID FROM attendance " +
                           "WHERE StdID = ? AND CourseID = ? " +
                           "AND Semester = ? AND AttendanceDate = ?";
        
        boolean alreadyExists = false;
        int existingAttendanceId = 0;
        
        try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
            checkStmt.setInt(1, stdId);
            checkStmt.setInt(2, courseId);
            checkStmt.setString(3, semester);
            checkStmt.setDate(4, attendanceDate);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                alreadyExists = true;
                existingAttendanceId = rs.getInt("AttendanceID");
            }
        }
        
        // 3. Insert or update attendance
        if (alreadyExists) {
            // Update existing attendance
            String updateQuery = "UPDATE attendance SET Status = ?, Remarks = ? " +
                               "WHERE AttendanceID = ?";
            
            try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                updateStmt.setString(1, status);
                updateStmt.setString(2, remarks);
                updateStmt.setInt(3, existingAttendanceId);
                
                int rows = updateStmt.executeUpdate();
                if (rows == 0) {
                    conn.rollback();
                    return false;
                }
            }
        } else {
            // Insert new attendance
            String insertQuery = "INSERT INTO attendance (StdID, CourseID, Semester, " +
                                "AttendanceDate, Status, Remarks) " +
                                "VALUES (?, ?, ?, ?, ?, ?)";
            
            try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                insertStmt.setInt(1, stdId);
                insertStmt.setInt(2, courseId);
                insertStmt.setString(3, semester);
                insertStmt.setDate(4, attendanceDate);
                insertStmt.setString(5, status);
                insertStmt.setString(6, remarks);
                
                int rows = insertStmt.executeUpdate();
                if (rows == 0) {
                    conn.rollback();
                    return false;
                }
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
        System.err.println("Attendance marking failed: " + e.getMessage());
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
