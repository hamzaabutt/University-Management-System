package models;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Employee Model Class
 * Represents the employee_personal_data table (Faculty and Staff)
 */
public class Employee {
    private int empId;
    private String firstName;
    private String lastName;
    private String contactNo;
    private String email;
    private String address;
    private String gender;
    private Date dateOfBirth;
    private Date startingDate;
    private String employeeType; // "Faculty" or "Staff"
    private String employeePosition;
    private int deptId;
    private Timestamp createdAt;
    private String password;

    // Constructors
    public Employee() {
    }

    public Employee(int empId, String firstName, String lastName, String contactNo, String email,
            String address, String gender, Date dateOfBirth, Date startingDate,
            String employeeType, String employeePosition, int deptId,
            Timestamp createdAt, String password) {
        this.empId = empId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.contactNo = contactNo;
        this.email = email;
        this.address = address;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.startingDate = startingDate;
        this.employeeType = employeeType;
        this.employeePosition = employeePosition;
        this.deptId = deptId;
        this.createdAt = createdAt;
        this.password = password;
    }

    // Getters and Setters
    public int getEmpId() {
        return empId;
    }

    public void setEmpId(int empId) {
        this.empId = empId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getContactNo() {
        return contactNo;
    }

    public void setContactNo(String contactNo) {
        this.contactNo = contactNo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Date getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(Date dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Date getStartingDate() {
        return startingDate;
    }

    public void setStartingDate(Date startingDate) {
        this.startingDate = startingDate;
    }

    public String getEmployeeType() {
        return employeeType;
    }

    public void setEmployeeType(String employeeType) {
        this.employeeType = employeeType;
    }

    public String getEmployeePosition() {
        return employeePosition;
    }

    public void setEmployeePosition(String employeePosition) {
        this.employeePosition = employeePosition;
    }

    public int getDeptId() {
        return deptId;
    }

    public void setDeptId(int deptId) {
        this.deptId = deptId;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public boolean isFaculty() {
        return "Faculty".equals(employeeType);
    }

    public boolean isStaff() {
        return "Staff".equals(employeeType);
    }

    @Override
    public String toString() {
        return "Employee{empId=" + empId + ", name=" + getFullName() +
                ", type=" + employeeType + ", position=" + employeePosition + "}";
    }
}
