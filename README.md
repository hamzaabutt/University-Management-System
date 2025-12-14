# University Management System

A comprehensive university management system built with Java Swing and MySQL, designed to streamline academic administration with three distinct user roles.

## Features

### 🎓 Student Portal
- View academic profile and enrollment details
- Track attendance with detailed statistics
- Check marks, grades, and CGPA
- View announcements and notifications
- Manage fee payments
- Access class schedule

### 👨‍🏫 Faculty Portal
- Mark student attendance
- Enter and manage grades
- Post announcements
- View teaching schedule
- Access course information

### 👔 Staff Portal
- Upload and manage fee invoices
- Update payment status
- Enroll students in courses
- Update student/faculty contact information

## Project Structure

```
CSE/
├── CSE database.sql           # Database schema with sample data
└── src/
    ├── LoginFrame.java       # Main application entry point
    ├── dao/                  # Data Access Layer (9 classes)
    ├── models/               # Entity Models (10 classes)
    ├── utils/                # Utilities (DatabaseConnection, SessionManager)
    └── ui/                   # User Interface (3 dashboards)
```

## Prerequisites

- **Java Development Kit (JDK)** 8 or higher
- **MySQL Server** 5.7 or higher
- **MySQL Connector/J** (JDBC Driver)

## Quick Start

### 1. Setup Database

```bash
# Login to MySQL
mysql -u root -p

# Import the database
source "d:\Documents\Java\CSE\CSE database.sql"
```

### 2. Configure Database Connection

Edit `src\utils\DatabaseConnection.java`:
```java
private static final String DB_USER = "root";     // Your MySQL username
private static final String DB_PASSWORD = "";      // Your MySQL password
```

### 3. Compile & Run

```bash
# Compile all source files
javac -d bin -cp "lib/mysql-connector-java.jar" src/**/*.java src/*.java

# Run the application
java -cp "bin;lib/mysql-connector-java.jar" LoginFrame
```

## Test Login Credentials

### Students
- **ID:** 2001 | **Password:** stud$2001 (Ali Ahmed - CSE 2021)
- **ID:** 2002 | **Password:** stud$2002 (Sara Khan - CSE 2021)
- **ID:** 2012 | **Password:** stud$2012 (Mariam Aziz - CSE 2023)

### Faculty
- **ID:** 1001 | **Password:** pass$1001 (Dr. Ahmad Khan - Professor)
- **ID:** 1003 | **Password:** pass$1003 (Mr. Umar Hussain - Assistant Prof)

### Staff
- **ID:** 1006 | **Password:** pass$1006 (Ms. Ayesha Khan - Registrar)
- **ID:** 1010 | **Password:** pass$1010 (Ms. Maryam Zahid - Accountant)

## Key Technologies

- **Frontend:** Java Swing
- **Backend:** JDBC with MySQL
- **Architecture:** DAO Pattern, Session Management
- **Database:** MySQL with triggers for business logic

## Database Features

- **10+ Tables** with proper relationships
- **Automated Triggers** for:
  - Enrollment capacity validation
  - Prerequisite checking
  - Automatic grade calculation
  - Duplicate prevention
  - Fee status management

## Usage Examples

### For Students
1. Login with your student ID
2. View dashboard for quick overview
3. Check attendance percentage per course
4. Review marks and CGPA
5. Submit fee payments online
6. View class schedule

### For Faculty
1. Login with employee ID
2. Select course to mark attendance
3. Enter grades for enrolled students
4. Post announcements to students
5. View your teaching schedule

### For Staff
1. Login with staff ID
2. Upload new fee invoices for students
3. Update fee payment status
4. Enroll students in course offerings
5. Update contact information for all users

## Documentation

- **Implementation Plan:** `implementation_plan.md` - Architecture and design decisions
- **Walkthrough:** `walkthrough.md` - Complete feature demonstration
- **Task Breakdown:** `task.md` - Development progress tracking

## Security Notes

> ⚠️ **Important:** This is an educational project. For production use:
> - Implement password hashing (BCrypt/SHA-256)
> - Add input validation and SQL injection prevention
> - Implement proper session timeout
> - Add audit logging for sensitive operations

## Support

For issues or questions:
1. Check the `walkthrough.md` for detailed feature demonstrations
2. Verify database connection settings
3. Ensure all test data is properly loaded from SQL script

## License

Educational project for university coursework.

---

**Built with ❤️ using Java Swing and MySQL**
