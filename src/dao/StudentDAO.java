package dao;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
    /**
 * Check if section has capacity for new student (trg_check_section_capacity trigger)
 * Returns: true if capacity available, false if full
 */
public boolean checkSectionCapacity(String secCode, int batchYear) {
    String query = "SELECT s.capacity, COUNT(spd.StdID) as current_count " +
                   "FROM section s " +
                   "LEFT JOIN student_personal_data spd " +
                   "ON s.SecCode = spd.SecCode AND s.BatchYear = spd.BatchYear " +
                   "WHERE s.SecCode = ? AND s.BatchYear = ? " +
                   "GROUP BY s.SecCode, s.capacity";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setString(1, secCode);
        stmt.setInt(2, batchYear);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            int capacity = rs.getInt("capacity");
            int currentCount = rs.getInt("current_count");
            return currentCount < capacity;
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}

/**
 * Add student with section capacity validation
 */
public boolean addStudentWithCapacityCheck(Student student) {
    // First check section capacity
    if (!checkSectionCapacity(student.getSecCode(), student.getBatchYear())) {
        System.err.println("Section " + student.getSecCode() + " has reached maximum capacity!");
        return false;
    }
    
    // If capacity available, add student
    return addStudent(student);
}
/**
 * Transfer student to new section (sp_TransferStudentSection procedure)
 */
public String transferStudentSection(int stdId, String fromSection, String toSection, int batchYear) {
    String result = "";
    String sql = "{CALL sp_TransferStudentSection(?, ?, ?, ?, ?)}";
    
    try (CallableStatement stmt = connection.prepareCall(sql)) {
        stmt.setInt(1, stdId);
        stmt.setString(2, fromSection);
        stmt.setString(3, toSection);
        stmt.setInt(4, batchYear);
        stmt.registerOutParameter(5, java.sql.Types.VARCHAR);
        
        stmt.execute();
        result = stmt.getString(5);
        
    } catch (SQLException e) {
        result = "Transfer failed: " + e.getMessage();
        e.printStackTrace();
    }
    
    return result;
}
/**
 * Add a new student
 */
public boolean addStudent(Student student) {
    String query = "INSERT INTO student_personal_data " +
                   "(StdID, FirstName, LastName, contactNo, Email, Address, " +
                   "Gender, DateOfBirth, EnrollmentDate, DeptID, BatchYear, SecCode, password) " +
                   "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, student.getStdId());
        stmt.setString(2, student.getFirstName());
        stmt.setString(3, student.getLastName());
        stmt.setString(4, student.getContactNo());
        stmt.setString(5, student.getEmail());
        stmt.setString(6, student.getAddress());
        stmt.setString(7, student.getGender());
        stmt.setDate(8, new java.sql.Date(student.getDateOfBirth().getTime()));
        stmt.setDate(9, new java.sql.Date(student.getEnrollmentDate().getTime()));
        stmt.setInt(10, student.getDeptId());
        stmt.setInt(11, student.getBatchYear());
        stmt.setString(12, student.getSecCode());
        stmt.setString(13, student.getPassword());
        
        int rows = stmt.executeUpdate();
        return rows > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

/**
 * Delete student by ID
 */
public boolean deleteStudent(int stdId) {
    String query = "DELETE FROM student_personal_data WHERE StdID = ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, stdId);
        int rows = stmt.executeUpdate();
        return rows > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

/**
 * Get students by section
 */
public List<Student> getStudentsBySection(String secCode, int batchYear) {
    List<Student> students = new ArrayList<>();
    String query = "SELECT * FROM student_personal_data " +
                   "WHERE SecCode = ? AND BatchYear = ? " +
                   "ORDER BY FirstName";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setString(1, secCode);
        stmt.setInt(2, batchYear);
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
 * Get section information
 */
public Map<String, Object> getSectionInfo(String secCode, int batchYear) {
    Map<String, Object> sectionInfo = new java.util.HashMap<>();
    String query = "SELECT s.*, COUNT(spd.StdID) as student_count " +
                   "FROM section s " +
                   "LEFT JOIN student_personal_data spd " +
                   "ON s.SecCode = spd.SecCode AND s.BatchYear = spd.BatchYear " +
                   "WHERE s.SecCode = ? AND s.BatchYear = ? " +
                   "GROUP BY s.SecCode, s.Section_Name, s.capacity, s.DeptID";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setString(1, secCode);
        stmt.setInt(2, batchYear);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            sectionInfo.put("secCode", rs.getString("SecCode"));
            sectionInfo.put("sectionName", rs.getString("Section_Name"));
            sectionInfo.put("capacity", rs.getInt("capacity"));
            sectionInfo.put("studentCount", rs.getInt("student_count"));
            sectionInfo.put("availableSeats", rs.getInt("capacity") - rs.getInt("student_count"));
            sectionInfo.put("deptId", rs.getInt("DeptID"));
            sectionInfo.put("batchYear", rs.getInt("BatchYear"));
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return sectionInfo;
}

/**
 * Update student section
 */
public boolean updateStudentSection(int stdId, String newSecCode) {
    String query = "UPDATE student_personal_data SET SecCode = ? WHERE StdID = ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setString(1, newSecCode);
        stmt.setInt(2, stdId);
        
        int rows = stmt.executeUpdate();
        return rows > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

/**
 * Check if student can be transferred to new section
 */
public Map<String, Object> checkTransferEligibility(int stdId, String targetSection, int batchYear) {
    Map<String, Object> result = new java.util.HashMap<>();
    
    // Get current student info
    Student student = getStudentById(stdId);
    if (student == null) {
        result.put("eligible", false);
        result.put("message", "Student not found");
        return result;
    }
    
    // Check if target section exists and has capacity
    Map<String, Object> targetSectionInfo = getSectionInfo(targetSection, batchYear);
    if (targetSectionInfo.isEmpty()) {
        result.put("eligible", false);
        result.put("message", "Target section does not exist");
        return result;
    }
    
    int availableSeats = (int) targetSectionInfo.get("availableSeats");
    if (availableSeats <= 0) {
        result.put("eligible", false);
        result.put("message", "Target section is full");
        return result;
    }
    
    // Check if student is already in target section
    if (student.getSecCode().equals(targetSection)) {
        result.put("eligible", false);
        result.put("message", "Student is already in this section");
        return result;
    }
    
    result.put("eligible", true);
    result.put("message", "Transfer eligible");
    result.put("studentName", student.getFullName());
    result.put("currentSection", student.getSecCode());
    result.put("targetSection", targetSection);
    result.put("availableSeats", availableSeats);
    
    return result;
}
/**
 * Batch add students with transaction support
 */
public boolean batchAddStudentsWithTransaction(List<Student> students) {
    Connection conn = null;
    try {
        conn = DatabaseConnection.getInstance().getConnection();
        conn.setAutoCommit(false); // Start transaction
        
        String query = "INSERT INTO student_personal_data " +
                      "(StdID, FirstName, LastName, contactNo, Email, Address, " +
                      "Gender, DateOfBirth, EnrollmentDate, DeptID, BatchYear, SecCode, password) " +
                      "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            for (Student student : students) {
                // Check section capacity for each student
                String capacityQuery = "SELECT s.capacity, COUNT(spd.StdID) as current_count " +
                                     "FROM section s " +
                                     "LEFT JOIN student_personal_data spd " +
                                     "ON s.SecCode = spd.SecCode AND s.BatchYear = spd.BatchYear " +
                                     "WHERE s.SecCode = ? AND s.BatchYear = ? " +
                                     "GROUP BY s.SecCode, s.capacity";
                
                try (PreparedStatement capacityStmt = conn.prepareStatement(capacityQuery)) {
                    capacityStmt.setString(1, student.getSecCode());
                    capacityStmt.setInt(2, student.getBatchYear());
                    ResultSet rs = capacityStmt.executeQuery();
                    
                    if (rs.next()) {
                        int capacity = rs.getInt("capacity");
                        int currentCount = rs.getInt("current_count");
                        
                        if (currentCount >= capacity) {
                            conn.rollback();
                            return false; // Section full
                        }
                    } else {
                        conn.rollback();
                        return false; // Section not found
                    }
                }
                
                // Insert student
                stmt.setInt(1, student.getStdId());
                stmt.setString(2, student.getFirstName());
                stmt.setString(3, student.getLastName());
                stmt.setString(4, student.getContactNo());
                stmt.setString(5, student.getEmail());
                stmt.setString(6, student.getAddress());
                stmt.setString(7, student.getGender());
                stmt.setDate(8, new java.sql.Date(student.getDateOfBirth().getTime()));
                stmt.setDate(9, new java.sql.Date(student.getEnrollmentDate().getTime()));
                stmt.setInt(10, student.getDeptId());
                stmt.setInt(11, student.getBatchYear());
                stmt.setString(12, student.getSecCode());
                stmt.setString(13, student.getPassword());
                
                stmt.addBatch();
                stmt.clearParameters();
            }
            
            // Execute batch
            int[] results = stmt.executeBatch();
            
            // Check if all inserts were successful
            for (int result : results) {
                if (result == PreparedStatement.EXECUTE_FAILED) {
                    conn.rollback();
                    return false;
                }
            }
            
            conn.commit(); // Commit transaction
            return true;
            
        }
        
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
 * Generate comprehensive student report (sp_GenerateStudentReport procedure)
 * Returns a map containing all report sections
 */
public Map<String, Object> generateStudentReport(int stdId) {
    Map<String, Object> report = new java.util.HashMap<>();
    
    // Call the stored procedure using multiple result sets
    String sql = "{CALL sp_GenerateStudentReport(?)}";
    
    try (CallableStatement stmt = connection.prepareCall(sql)) {
        stmt.setInt(1, stdId);
        
        boolean hasResults = stmt.execute();
        int resultSetCount = 0;
        
        while (hasResults) {
            ResultSet rs = stmt.getResultSet();
            
            switch (resultSetCount) {
                case 0: // Student personal info
                    report.put("studentInfo", extractStudentInfo(rs));
                    break;
                    
                case 1: // Current enrollments
                    report.put("currentEnrollments", extractEnrollments(rs));
                    break;
                    
                case 2: // Academic performance summary
                    report.put("academicPerformance", extractAcademicPerformance(rs));
                    break;
                    
                case 3: // Fee status
                    report.put("feeStatus", extractFeeStatus(rs));
                    break;
            }
            
            resultSetCount++;
            hasResults = stmt.getMoreResults();
        }
        
    } catch (SQLException e) {
        System.err.println("Error generating student report: " + e.getMessage());
        e.printStackTrace();
    }
    
    return report;
}

/**
 * Generate student report with individual queries (alternative if stored procedure doesn't work)
 */
public Map<String, Object> generateStudentReportAlternative(int stdId) {
    Map<String, Object> report = new java.util.HashMap<>();
    
    try {
        // 1. Student personal info
        report.put("studentInfo", getStudentPersonalInfo(stdId));
        
        // 2. Current enrollments
        report.put("currentEnrollments", getCurrentEnrollments(stdId));
        
        // 3. Academic performance summary
        report.put("academicPerformance", getAcademicPerformance(stdId));
        
        // 4. Fee status
        report.put("feeStatus", getFeeStatus(stdId));
        
    } catch (SQLException e) {
        System.err.println("Error generating student report: " + e.getMessage());
        e.printStackTrace();
    }
    
    return report;
}

/**
 * Helper method to extract student info from result set
 */
private Map<String, Object> extractStudentInfo(ResultSet rs) throws SQLException {
    Map<String, Object> studentInfo = new java.util.HashMap<>();
    
    if (rs.next()) {
        studentInfo.put("stdId", rs.getInt("StdID"));
        studentInfo.put("studentName", rs.getString("StudentName"));
        studentInfo.put("email", rs.getString("Email"));
        studentInfo.put("deptName", rs.getString("DeptName"));
        studentInfo.put("batchYear", rs.getInt("BatchYear"));
        studentInfo.put("sectionName", rs.getString("Section_Name"));
    }
    
    return studentInfo;
}

/**
 * Helper method to extract enrollments from result set
 */
private List<Map<String, Object>> extractEnrollments(ResultSet rs) throws SQLException {
    List<Map<String, Object>> enrollments = new ArrayList<>();
    
    while (rs.next()) {
        Map<String, Object> enrollment = new java.util.HashMap<>();
        enrollment.put("courseCode", rs.getString("courseCode"));
        enrollment.put("courseName", rs.getString("courseName"));
        enrollment.put("semester", rs.getString("Semester"));
        enrollment.put("enrollmentDate", rs.getDate("EnrollmentDate"));
        enrollment.put("status", rs.getString("Status"));
        enrollments.add(enrollment);
    }
    
    return enrollments;
}

/**
 * Helper method to extract academic performance from result set
 */
private List<Map<String, Object>> extractAcademicPerformance(ResultSet rs) throws SQLException {
    List<Map<String, Object>> performance = new ArrayList<>();
    
    while (rs.next()) {
        Map<String, Object> semester = new java.util.HashMap<>();
        semester.put("semester", rs.getString("Semester"));
        semester.put("coursesTaken", rs.getInt("CoursesTaken"));
        semester.put("totalCredits", rs.getInt("TotalCredits"));
        semester.put("gpa", rs.getDouble("GPA"));
        semester.put("passed", rs.getInt("Passed"));
        semester.put("failed", rs.getInt("Failed"));
        performance.add(semester);
    }
    
    return performance;
}

/**
 * Helper method to extract fee status from result set
 */
private List<Map<String, Object>> extractFeeStatus(ResultSet rs) throws SQLException {
    List<Map<String, Object>> feeStatus = new ArrayList<>();
    
    while (rs.next()) {
        Map<String, Object> fee = new java.util.HashMap<>();
        fee.put("feeType", rs.getString("feeType"));
        fee.put("totalAmount", rs.getBigDecimal("TotalAmount"));
        fee.put("paidAmount", rs.getBigDecimal("PaidAmount"));
        fee.put("dueAmount", rs.getBigDecimal("DueAmount"));
        fee.put("pending", rs.getInt("Pending"));
        fee.put("overdue", rs.getInt("Overdue"));
        feeStatus.add(fee);
    }
    
    return feeStatus;
}

/**
 * Alternative implementation: Get student personal info
 */
private Map<String, Object> getStudentPersonalInfo(int stdId) throws SQLException {
    Map<String, Object> studentInfo = new java.util.HashMap<>();
    
    String query = "SELECT spd.StdID, " +
                   "CONCAT(spd.FirstName, ' ', spd.LastName) AS StudentName, " +
                   "spd.Email, d.DeptName, spd.BatchYear, s.Section_Name " +
                   "FROM student_personal_data spd " +
                   "JOIN department d ON spd.DeptID = d.DeptID " +
                   "JOIN section s ON spd.SecCode = s.SecCode " +
                   "WHERE spd.StdID = ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, stdId);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            studentInfo.put("stdId", rs.getInt("StdID"));
            studentInfo.put("studentName", rs.getString("StudentName"));
            studentInfo.put("email", rs.getString("Email"));
            studentInfo.put("deptName", rs.getString("DeptName"));
            studentInfo.put("batchYear", rs.getInt("BatchYear"));
            studentInfo.put("sectionName", rs.getString("Section_Name"));
        }
    }
    
    return studentInfo;
}

/**
 * Alternative implementation: Get current enrollments
 */
private List<Map<String, Object>> getCurrentEnrollments(int stdId) throws SQLException {
    List<Map<String, Object>> enrollments = new ArrayList<>();
    
    String query = "SELECT c.courseCode, c.courseName, e.Semester, " +
                   "e.EnrollmentDate, e.Status " +
                   "FROM enrollment e " +
                   "JOIN course c ON e.CourseID = c.courseID " +
                   "WHERE e.StdID = ? AND e.Status = 'Enrolled'";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, stdId);
        ResultSet rs = stmt.executeQuery();
        
        while (rs.next()) {
            Map<String, Object> enrollment = new java.util.HashMap<>();
            enrollment.put("courseCode", rs.getString("courseCode"));
            enrollment.put("courseName", rs.getString("courseName"));
            enrollment.put("semester", rs.getString("Semester"));
            enrollment.put("enrollmentDate", rs.getDate("EnrollmentDate"));
            enrollment.put("status", rs.getString("Status"));
            enrollments.add(enrollment);
        }
    }
    
    return enrollments;
}

/**
 * Alternative implementation: Get academic performance
 */
private List<Map<String, Object>> getAcademicPerformance(int stdId) throws SQLException {
    List<Map<String, Object>> performance = new ArrayList<>();
    
    String query = "SELECT Semester, COUNT(*) AS CoursesTaken, SUM(Credits) AS TotalCredits, " +
                   "ROUND(SUM(GradePoint * Credits) / SUM(Credits), 2) AS GPA, " +
                   "SUM(CASE WHEN Status = 'Pass' THEN 1 ELSE 0 END) AS Passed, " +
                   "SUM(CASE WHEN Status = 'Fail' THEN 1 ELSE 0 END) AS Failed " +
                   "FROM grades WHERE StdID = ? " +
                   "GROUP BY Semester ORDER BY Semester DESC";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, stdId);
        ResultSet rs = stmt.executeQuery();
        
        while (rs.next()) {
            Map<String, Object> semester = new java.util.HashMap<>();
            semester.put("semester", rs.getString("Semester"));
            semester.put("coursesTaken", rs.getInt("CoursesTaken"));
            semester.put("totalCredits", rs.getInt("TotalCredits"));
            semester.put("gpa", rs.getDouble("GPA"));
            semester.put("passed", rs.getInt("Passed"));
            semester.put("failed", rs.getInt("Failed"));
            performance.add(semester);
        }
    }
    
    return performance;
}

/**
 * Alternative implementation: Get fee status
 */
private List<Map<String, Object>> getFeeStatus(int stdId) throws SQLException {
    List<Map<String, Object>> feeStatus = new ArrayList<>();
    
    String query = "SELECT feeType, SUM(amount) AS TotalAmount, " +
                   "SUM(PaidAmount) AS PaidAmount, " +
                   "SUM(amount - PaidAmount) AS DueAmount, " +
                   "COUNT(CASE WHEN Status = 'Pending' THEN 1 END) AS Pending, " +
                   "COUNT(CASE WHEN Status = 'Overdue' THEN 1 END) AS Overdue " +
                   "FROM fees WHERE StdID = ? GROUP BY feeType";
    
    try (PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setInt(1, stdId);
        ResultSet rs = stmt.executeQuery();
        
        while (rs.next()) {
            Map<String, Object> fee = new java.util.HashMap<>();
            fee.put("feeType", rs.getString("feeType"));
            fee.put("totalAmount", rs.getBigDecimal("TotalAmount"));
            fee.put("paidAmount", rs.getBigDecimal("PaidAmount"));
            fee.put("dueAmount", rs.getBigDecimal("DueAmount"));
            fee.put("pending", rs.getInt("Pending"));
            fee.put("overdue", rs.getInt("Overdue"));
            feeStatus.add(fee);
        }
    }
    
    return feeStatus;
}

/**
 * Generate formatted student report as HTML
 */
public String generateStudentReportHTML(int stdId) {
    Map<String, Object> report = generateStudentReport(stdId);
    if (report.isEmpty()) {
        report = generateStudentReportAlternative(stdId);
    }
    
    StringBuilder html = new StringBuilder();
    
    html.append("""
        <html>
        <head>
            <style>
                body { font-family: Arial, sans-serif; margin: 20px; }
                .header { background-color: #4CAF50; color: white; padding: 15px; text-align: center; }
                .section { margin: 20px 0; border: 1px solid #ddd; padding: 15px; }
                .section-title { background-color: #f1f1f1; padding: 10px; font-weight: bold; }
                table { width: 100%; border-collapse: collapse; margin-top: 10px; }
                th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
                th { background-color: #4CAF50; color: white; }
                .total-row { font-weight: bold; background-color: #f9f9f9; }
                .overdue { color: red; font-weight: bold; }
                .paid { color: green; }
                .pending { color: orange; }
            </style>
        </head>
        <body>
    """);
    
    // Student Info Section
    Map<String, Object> studentInfo = (Map<String, Object>) report.get("studentInfo");
    if (studentInfo != null) {
        html.append("<div class='header'>")
            .append("<h1>Student Academic Report</h1>")
            .append("<h2>").append(studentInfo.get("studentName")).append("</h2>")
            .append("<p>ID: ").append(studentInfo.get("stdId")).append(" | ")
            .append("Department: ").append(studentInfo.get("deptName")).append(" | ")
            .append("Batch: ").append(studentInfo.get("batchYear")).append(" | ")
            .append("Section: ").append(studentInfo.get("sectionName")).append("</p>")
            .append("</div>");
    }
    
    // Current Enrollments Section
    List<Map<String, Object>> enrollments = (List<Map<String, Object>>) report.get("currentEnrollments");
    if (enrollments != null && !enrollments.isEmpty()) {
        html.append("<div class='section'>")
            .append("<div class='section-title'>Current Enrollments</div>")
            .append("<table>")
            .append("<tr><th>Course Code</th><th>Course Name</th><th>Semester</th><th>Enrollment Date</th><th>Status</th></tr>");
        
        for (Map<String, Object> enrollment : enrollments) {
            html.append("<tr>")
                .append("<td>").append(enrollment.get("courseCode")).append("</td>")
                .append("<td>").append(enrollment.get("courseName")).append("</td>")
                .append("<td>").append(enrollment.get("semester")).append("</td>")
                .append("<td>").append(enrollment.get("enrollmentDate")).append("</td>")
                .append("<td>").append(enrollment.get("status")).append("</td>")
                .append("</tr>");
        }
        
        html.append("</table></div>");
    }
    
    // Academic Performance Section
    List<Map<String, Object>> performance = (List<Map<String, Object>>) report.get("academicPerformance");
    if (performance != null && !performance.isEmpty()) {
        html.append("<div class='section'>")
            .append("<div class='section-title'>Academic Performance</div>")
            .append("<table>")
            .append("<tr><th>Semester</th><th>Courses Taken</th><th>Total Credits</th><th>GPA</th><th>Passed</th><th>Failed</th></tr>");
        
        double totalGPA = 0;
        int totalSemesters = 0;
        
        for (Map<String, Object> semester : performance) {
            html.append("<tr>")
                .append("<td>").append(semester.get("semester")).append("</td>")
                .append("<td>").append(semester.get("coursesTaken")).append("</td>")
                .append("<td>").append(semester.get("totalCredits")).append("</td>")
                .append("<td>").append(semester.get("gpa")).append("</td>")
                .append("<td>").append(semester.get("passed")).append("</td>")
                .append("<td>").append(semester.get("failed")).append("</td>")
                .append("</tr>");
            
            totalGPA += (double) semester.get("gpa");
            totalSemesters++;
        }
        
        // Calculate CGPA
        double cgpa = totalSemesters > 0 ? totalGPA / totalSemesters : 0;
        html.append("<tr class='total-row'>")
            .append("<td colspan='3'><strong>CGPA (Cumulative)</strong></td>")
            .append("<td><strong>").append(String.format("%.2f", cgpa)).append("</strong></td>")
            .append("<td colspan='2'></td>")
            .append("</tr></table></div>");
    }
    
    // Fee Status Section
    List<Map<String, Object>> feeStatus = (List<Map<String, Object>>) report.get("feeStatus");
    if (feeStatus != null && !feeStatus.isEmpty()) {
        html.append("<div class='section'>")
            .append("<div class='section-title'>Fee Status Summary</div>")
            .append("<table>")
            .append("<tr><th>Fee Type</th><th>Total Amount</th><th>Paid Amount</th><th>Due Amount</th><th>Pending</th><th>Overdue</th></tr>");
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;
        BigDecimal totalDue = BigDecimal.ZERO;
        int totalPending = 0;
        int totalOverdue = 0;
        
        for (Map<String, Object> fee : feeStatus) {
            html.append("<tr>")
                .append("<td>").append(fee.get("feeType")).append("</td>")
                .append("<td>").append(fee.get("totalAmount")).append("</td>")
                .append("<td>").append(fee.get("paidAmount")).append("</td>")
                .append("<td>");
            
            BigDecimal dueAmount = (BigDecimal) fee.get("dueAmount");
            if (dueAmount.compareTo(BigDecimal.ZERO) > 0) {
                html.append("<span class='overdue'>").append(dueAmount).append("</span>");
            } else {
                html.append(dueAmount);
            }
            
            html.append("</td><td>").append(fee.get("pending")).append("</td>")
                .append("<td>").append(fee.get("overdue")).append("</td>")
                .append("</tr>");
            
            totalAmount = totalAmount.add((BigDecimal) fee.get("totalAmount"));
            totalPaid = totalPaid.add((BigDecimal) fee.get("paidAmount"));
            totalDue = totalDue.add(dueAmount);
            totalPending += (int) fee.get("pending");
            totalOverdue += (int) fee.get("overdue");
        }
        
        html.append("<tr class='total-row'>")
            .append("<td><strong>Total</strong></td>")
            .append("<td><strong>").append(totalAmount).append("</strong></td>")
            .append("<td><strong>").append(totalPaid).append("</strong></td>")
            .append("<td><strong>");
        
        if (totalDue.compareTo(BigDecimal.ZERO) > 0) {
            html.append("<span class='overdue'>").append(totalDue).append("</span>");
        } else {
            html.append(totalDue);
        }
        
        html.append("</strong></td>")
            .append("<td><strong>").append(totalPending).append("</strong></td>")
            .append("<td><strong>").append(totalOverdue).append("</strong></td>")
            .append("</tr></table></div>");
    }
    
    html.append("</body></html>");
    
    return html.toString();
}

/**
 * Generate student report as text (for console/printing)
 */
public String generateStudentReportText(int stdId) {
    Map<String, Object> report = generateStudentReport(stdId);
    if (report.isEmpty()) {
        report = generateStudentReportAlternative(stdId);
    }
    
    StringBuilder text = new StringBuilder();
    
    // Student Info
    Map<String, Object> studentInfo = (Map<String, Object>) report.get("studentInfo");
    if (studentInfo != null) {
        text.append("=".repeat(60)).append("\n");
        text.append("STUDENT ACADEMIC REPORT\n");
        text.append("=".repeat(60)).append("\n");
        text.append("Student Name: ").append(studentInfo.get("studentName")).append("\n");
        text.append("Student ID: ").append(studentInfo.get("stdId")).append("\n");
        text.append("Department: ").append(studentInfo.get("deptName")).append("\n");
        text.append("Batch Year: ").append(studentInfo.get("batchYear")).append("\n");
        text.append("Section: ").append(studentInfo.get("sectionName")).append("\n");
        text.append("-".repeat(60)).append("\n");
    }
    
    // Current Enrollments
    List<Map<String, Object>> enrollments = (List<Map<String, Object>>) report.get("currentEnrollments");
    if (enrollments != null && !enrollments.isEmpty()) {
        text.append("\nCURRENT ENROLLMENTS:\n");
        text.append("-".repeat(60)).append("\n");
        text.append(String.format("%-12s %-25s %-10s %-12s %s\n", 
            "Course Code", "Course Name", "Semester", "Enroll Date", "Status"));
        text.append("-".repeat(60)).append("\n");
        
        for (Map<String, Object> enrollment : enrollments) {
            text.append(String.format("%-12s %-25s %-10s %-12s %s\n",
                enrollment.get("courseCode"),
                ((String) enrollment.get("courseName")).length() > 25 ? 
                    ((String) enrollment.get("courseName")).substring(0, 22) + "..." : 
                    enrollment.get("courseName"),
                enrollment.get("semester"),
                enrollment.get("enrollmentDate"),
                enrollment.get("status")));
        }
    }
    
    // Academic Performance
    List<Map<String, Object>> performance = (List<Map<String, Object>>) report.get("academicPerformance");
    if (performance != null && !performance.isEmpty()) {
        text.append("\n\nACADEMIC PERFORMANCE:\n");
        text.append("-".repeat(60)).append("\n");
        text.append(String.format("%-10s %-15s %-12s %-8s %-8s %s\n", 
            "Semester", "Courses Taken", "Total Credits", "GPA", "Passed", "Failed"));
        text.append("-".repeat(60)).append("\n");
        
        double totalGPA = 0;
        int totalSemesters = 0;
        
        for (Map<String, Object> semester : performance) {
            text.append(String.format("%-10s %-15s %-12s %-8.2f %-8s %s\n",
                semester.get("semester"),
                semester.get("coursesTaken"),
                semester.get("totalCredits"),
                semester.get("gpa"),
                semester.get("passed"),
                semester.get("failed")));
            
            totalGPA += (double) semester.get("gpa");
            totalSemesters++;
        }
        
        double cgpa = totalSemesters > 0 ? totalGPA / totalSemesters : 0;
        text.append("-".repeat(60)).append("\n");
        text.append(String.format("%-37s CGPA: %.2f\n", "Cumulative GPA:", cgpa));
    }
    
    // Fee Status
    List<Map<String, Object>> feeStatus = (List<Map<String, Object>>) report.get("feeStatus");
    if (feeStatus != null && !feeStatus.isEmpty()) {
        text.append("\n\nFEE STATUS SUMMARY:\n");
        text.append("-".repeat(60)).append("\n");
        text.append(String.format("%-15s %-12s %-12s %-12s %-8s %s\n", 
            "Fee Type", "Total", "Paid", "Due", "Pending", "Overdue"));
        text.append("-".repeat(60)).append("\n");
        
        for (Map<String, Object> fee : feeStatus) {
            BigDecimal dueAmount = (BigDecimal) fee.get("dueAmount");
            String dueStr = dueAmount.compareTo(BigDecimal.ZERO) > 0 ? 
                          "**" + dueAmount + "**" : dueAmount.toString();
            
            text.append(String.format("%-15s %-12s %-12s %-12s %-8s %s\n",
                fee.get("feeType"),
                fee.get("totalAmount"),
                fee.get("paidAmount"),
                dueStr,
                fee.get("pending"),
                fee.get("overdue")));
        }
    }
    
    text.append("\n").append("=".repeat(60)).append("\n");
    text.append("Report Generated on: ").append(new java.util.Date()).append("\n");
    text.append("=".repeat(60));
    
    return text.toString();
}

}
