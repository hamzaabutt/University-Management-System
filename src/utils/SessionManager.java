package utils;

public class SessionManager {
    private static SessionManager instance;

    private int userId;
    private String userName;
    private String userRole; // "Faculty", "Student", "Staff"
    private String email;
    private int deptId;

    private SessionManager() {
        this.userId = -1;
        this.userName = "";
        this.userRole = "";
        this.email = "";
        this.deptId = -1;
    }

    public static SessionManager getInstance() {
        if (instance == null) {
            synchronized (SessionManager.class) {
                if (instance == null) {
                    instance = new SessionManager();
                }
            }
        }
        return instance;
    }

    /**
     * Set session for student login
     */
    public void setStudentSession(int stdId, String firstName, String lastName, String email, int deptId) {
        this.userId = stdId;
        this.userName = firstName + " " + lastName;
        this.userRole = "Student";
        this.email = email;
        this.deptId = deptId;
    }

    /**
     * Set session for employee (faculty/staff) login
     */
    public void setEmployeeSession(int empId, String firstName, String lastName, String email,
            String employeeType, int deptId) {
        this.userId = empId;
        this.userName = firstName + " " + lastName;
        this.userRole = employeeType; // "Faculty" or "Staff"
        this.email = email;
        this.deptId = deptId;
    }

    /**
     * Clear session on logout
     */
    public void clearSession() {
        this.userId = -1;
        this.userName = "";
        this.userRole = "";
        this.email = "";
        this.deptId = -1;
    }

    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return userId != -1;
    }

    // Getters
    public int getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserRole() {
        return userRole;
    }

    public String getEmail() {
        return email;
    }

    public int getDeptId() {
        return deptId;
    }

    public boolean isFaculty() {
        return "Faculty".equals(userRole);
    }

    public boolean isStudent() {
        return "Student".equals(userRole);
    }

    public boolean isStaff() {
        return "Staff".equals(userRole);
    }
}
