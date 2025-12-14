package dao;

import models.Employee;
import utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Employee Data Access Object
 * Handles all database operations related to employees (Faculty and Staff)
 */
public class EmployeeDAO {
    private Connection connection;

    public EmployeeDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Get employee by ID
     */
    public Employee getEmployeeById(int empId) {
        Employee employee = null;
        String query = "SELECT * FROM employee_personal_data WHERE empID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, empId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                employee = extractEmployeeFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return employee;
    }

    /**
     * Authenticate employee login
     */
    public Employee authenticate(int empId, String password) {
        Employee employee = null;
        String query = "SELECT * FROM employee_personal_data WHERE empID = ? AND password = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, empId);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                employee = extractEmployeeFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return employee;
    }

    /**
     * Update employee contact information
     */
    public boolean updateEmployee(int empId, String contactNo, String email, String address) {
        String query = "UPDATE employee_personal_data SET contactNo = ?, Email = ?, Address = ? WHERE empID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, contactNo);
            stmt.setString(2, email);
            stmt.setString(3, address);
            stmt.setInt(4, empId);

            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get all employees
     */
    public List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        String query = "SELECT * FROM employee_personal_data ORDER BY empID";

        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                employees.add(extractEmployeeFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return employees;
    }

    /**
     * Get all faculty members
     */
    public List<Employee> getAllFaculty() {
        List<Employee> faculty = new ArrayList<>();
        String query = "SELECT * FROM employee_personal_data WHERE EmployeeType = 'Faculty' ORDER BY empID";

        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                faculty.add(extractEmployeeFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return faculty;
    }

    /**
     * Get faculty by department
     */
    public List<Employee> getFacultyByDept(int deptId) {
        List<Employee> faculty = new ArrayList<>();
        String query = "SELECT * FROM employee_personal_data WHERE EmployeeType = 'Faculty' AND DeptID = ? ORDER BY empID";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, deptId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                faculty.add(extractEmployeeFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return faculty;
    }

    /**
     * Helper method to extract Employee object from ResultSet
     */
    private Employee extractEmployeeFromResultSet(ResultSet rs) throws SQLException {
        Employee employee = new Employee();
        employee.setEmpId(rs.getInt("empID"));
        employee.setFirstName(rs.getString("FirstName"));
        employee.setLastName(rs.getString("LastName"));
        employee.setContactNo(rs.getString("contactNo"));
        employee.setEmail(rs.getString("Email"));
        employee.setAddress(rs.getString("Address"));
        employee.setGender(rs.getString("Gender"));
        employee.setDateOfBirth(rs.getDate("DateOfBirth"));
        employee.setStartingDate(rs.getDate("StartingDate"));
        employee.setEmployeeType(rs.getString("EmployeeType"));
        employee.setEmployeePosition(rs.getString("EmployeePosition"));
        employee.setDeptId(rs.getInt("DeptID"));
        employee.setCreatedAt(rs.getTimestamp("CreatedAt"));
        employee.setPassword(rs.getString("password"));
        return employee;
    }
}
