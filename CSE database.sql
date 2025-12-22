Create database cse;
use cse;

CREATE TABLE department (
    DeptID INT PRIMARY KEY,
    DeptCode VARCHAR(10),
    DeptName VARCHAR(100),
    HOD_empID INT,
    EstablishedYear YEAR
);


CREATE TABLE employee_personal_data (
    empID INT PRIMARY KEY,
    FirstName VARCHAR(30),
    LastName VARCHAR(30),
    contactNo VARCHAR(20),
    Email VARCHAR(100),
    Address VARCHAR(300),
    Gender ENUM('Male','Female'),
    DateOfBirth DATE,
    StartingDate DATE,
    EmployeeType ENUM('Faculty','Staff'),
    EmployeePosition VARCHAR(50),
    DeptID INT,
    CreatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    password VARCHAR(100),
    FOREIGN KEY (DeptID) REFERENCES department(DeptID)
);

ALTER TABLE department
ADD CONSTRAINT fk_hod FOREIGN KEY (HOD_empID) REFERENCES employee_personal_data(empID);


CREATE TABLE student_personal_data (
    StdID INT PRIMARY KEY,
    FirstName VARCHAR(30),
    LastName VARCHAR(30),
    contactNo VARCHAR(20),
    Email VARCHAR(100),
    Address VARCHAR(300),
    Gender ENUM('Male','Female'),
    DateOfBirth DATE,
    EnrollmentDate DATE,
    DeptID INT,
    BatchYear YEAR,
    SecCode CHAR(1),
    password VARCHAR(100),
    FOREIGN KEY (DeptID) REFERENCES department(DeptID),
    FOREIGN KEY (SecCode) REFERENCES section(SecCode)
);


CREATE TABLE section (
    SecCode CHAR(1) PRIMARY KEY,
    Section_Name VARCHAR(30),
    capacity INT,
    BatchYear YEAR,
    DeptID INT,
    FOREIGN KEY (DeptID) REFERENCES department(DeptID)
);

ALTER TABLE student_personal_data
ADD CONSTRAINT fk_student_section FOREIGN KEY (SecCode) REFERENCES section(SecCode);


CREATE TABLE course (
    courseID INT PRIMARY KEY,
    courseCode VARCHAR(10),
    courseName VARCHAR(200),
    credits INT,
    DeptID INT,
    FOREIGN KEY (DeptID) REFERENCES department(DeptID)
);


CREATE TABLE course_prerequisite (
    courseID INT,
    prereqID INT,
    PRIMARY KEY (courseID, prereqID),
    FOREIGN KEY (courseID) REFERENCES course(courseID),
    FOREIGN KEY (prereqID) REFERENCES course(courseID)
);



CREATE TABLE course_offering (
    OfferingID INT PRIMARY KEY,
    CourseID INT,
    empID INT,
    Semester VARCHAR(20),
    BatchYear YEAR,
    SecCode CHAR(1),
    MaxStudents INT,
    CurrentStudents INT,
    FOREIGN KEY (CourseID) REFERENCES course(courseID),
    FOREIGN KEY (empID) REFERENCES employee_personal_data(empID),
    FOREIGN KEY (SecCode) REFERENCES section(SecCode)
);


CREATE TABLE class_schedule (
    ScheduleID INT PRIMARY KEY,
    OfferingID INT,
    DayOfWeek ENUM('Monday','Tuesday','Wednesday','Thursday','Friday','Saturday'),
    StartTime TIME,
    EndTime TIME,
    RoomNumber VARCHAR(20),
    ClassType ENUM('Lecture','Lab'),
    FOREIGN KEY (OfferingID) REFERENCES course_offering(OfferingID)
);


CREATE TABLE enrollment (
    EnrollmentID INT PRIMARY KEY,
    StdID INT,
    CourseID INT,
    Semester VARCHAR(20),
    BatchYear YEAR,
    SecCode CHAR(1),
    EnrollmentDate DATE,
    Status ENUM('Enrolled','Completed','Dropped'),
    FOREIGN KEY (StdID) REFERENCES student_personal_data(StdID),
    FOREIGN KEY (CourseID) REFERENCES course(courseID),
    FOREIGN KEY (SecCode) REFERENCES section(SecCode)
);


CREATE TABLE attendance (
    AttendanceID INT PRIMARY KEY,
    StdID INT,
    CourseID INT,
    Semester VARCHAR(20),
    AttendanceDate DATE,
    Status ENUM('Present','Absent','Leave'),
    Remarks VARCHAR(100),
    FOREIGN KEY (StdID) REFERENCES student_personal_data(StdID),
    FOREIGN KEY (CourseID) REFERENCES course(courseID)
);


CREATE TABLE grades (
    GradeID INT PRIMARY KEY,
    StdID INT,
    CourseID INT,
    Semester VARCHAR(20),
    AcademicYear YEAR,
    MarksObtained DECIMAL(5,2),
    TotalMarks DECIMAL(5,2),
    GradePoint DECIMAL(3,2),
    GradeLetter VARCHAR(3),
    Credits INT,
    Status ENUM('Pass','Fail'),
    empID INT,
    CreatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (StdID) REFERENCES student_personal_data(StdID),
    FOREIGN KEY (CourseID) REFERENCES course(courseID),
    FOREIGN KEY (empID) REFERENCES employee_personal_data(empID)
);


CREATE TABLE fees (
    feeID INT PRIMARY KEY,
    StdID INT,
    feeType ENUM('Admission','Tuition','Exam','Other'),
    amount DECIMAL(10,2),
    DueDate DATE,
    PaidAmount DECIMAL(10,2),
    PaymentDate DATE,
    Status ENUM('Paid','Pending','Overdue'),
    CreatedDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (StdID) REFERENCES student_personal_data(StdID)
);


CREATE TABLE announcement (
    AnnouncementID INT PRIMARY KEY,
    Title VARCHAR(200),
    Content TEXT,
    AnnouncementType ENUM('General','Academic','Event'),
    TargetAudience ENUM('Students','Employees','All'),
    BatchYear INT,
    DeptID INT,
    PostedBy INT,
    PostDate TIMESTAMP,
    ExpiryDate DATE,
    IsActive TINYINT(1),
    FOREIGN KEY (DeptID) REFERENCES department(DeptID),
    FOREIGN KEY (PostedBy) REFERENCES employee_personal_data(empID)
);



INSERT INTO department (DeptID, DeptCode, DeptName, HOD_empID, EstablishedYear) VALUES
(1, 'CSE', 'Computer Science & Engineering', NULL, 2002),
(2, 'SE',  'Software Engineering',              NULL, 2008),
(3, 'AI',  'Artificial Intelligence',           NULL, 2020),
(4, 'EE', 'Electrical Engineering', NULL, 1995),
(5, 'ME',  'Mechanical Engineering',            NULL, 1990),
(6, 'CE',  'Civil Engineering',                 NULL, 1988),
(7, 'IS',  'Information Security',               NULL, 2015),
(8, 'CS',  'Computer Science',                  NULL, 2010);

INSERT INTO employee_personal_data
(empID, FirstName, LastName, contactNo, Email, Address, Gender, DateOfBirth, StartingDate, EmployeeType, EmployeePosition, DeptID, CreatedAt, password)
VALUES
(1001, 'Dr. Ahmad',   'Khan',     '0300-1112222', 'ahmad.khan@univ.edu.pk', 'Lahore', 'Male',   '1975-04-12', '2005-08-01', 'Faculty', 'Professor',     1, NOW(), 'pass$1001'),
(1002, 'Dr. Sana',    'Ali',      '0301-2223333', 'sana.ali@univ.edu.pk',    'Lahore', 'Female', '1980-07-20', '2010-01-15', 'Faculty', 'Associate Prof',2, NOW(), 'pass$1002'),
(1003, 'Mr. Umar',    'Hussain',  '0302-3334444', 'umar.h@univ.edu.pk',      'Islamabad', 'Male', '1985-11-05', '2012-09-01', 'Faculty', 'Assistant Prof',1, NOW(), 'pass$1003'),
(1004, 'Ms. Iqra',    'Rashid',   '0303-4445555', 'iqra.rashid@univ.edu.pk', 'Karachi', 'Female','1990-02-17', '2016-03-01', 'Staff',   'Lab Engineer',  3, NOW(), 'pass$1004'),
(1005, 'Dr. Bilal',   'Javed',    '0304-5556666', 'bilal.j@univ.edu.pk',     'Lahore', 'Male',   '1978-09-29', '2007-07-15', 'Faculty', 'Professor',     4, NOW(), 'pass$1005'),
(1006, 'Ms. Ayesha',  'Khan',     '0305-6667777', 'ayesha.k@univ.edu.pk',    'Rawalpindi','Female','1987-12-12','2014-02-10','Staff',   'Registrar',     1, NOW(), 'pass$1006'),
(1007, 'Mr. Faisal',  'Raza',     '0306-7778888', 'faisal.raza@univ.edu.pk', 'Lahore', 'Male',   '1983-06-30', '2011-08-20', 'Faculty', 'Lecturer',      2, NOW(), 'pass$1007'),
(1008, 'Dr. Nida',    'Qamar',    '0307-8889999', 'nida.qamar@univ.edu.pk',  'Karachi', 'Female','1976-03-03', '2006-11-05', 'Faculty', 'Professor',     3, NOW(), 'pass$1008'),
(1009, 'Mr. Omar',    'Saeed',    '0308-9990000', 'omar.saeed@univ.edu.pk',  'Islamabad','Male',   '1990-05-10', '2018-01-02', 'Staff',   'Admin Officer', 5, NOW(), 'pass$1009'),
(1010, 'Ms. Maryam',  'Zahid',    '0310-1234567', 'maryam.z@univ.edu.pk',    'Lahore', 'Female', '1992-08-08', '2019-05-20', 'Staff',   'Accountant',    8, NOW(), 'pass$1010'),
(1011, 'Dr. Salman',  'Rafi',     '0311-2345678', 'salman.rafi@univ.edu.pk','Multan', 'Male',   '1972-10-25', '2000-06-01', 'Faculty', 'Professor',     6, NOW(), 'pass$1011'),
(1012, 'Mr. Zafar',   'Nawaz',    '0312-3456789', 'zafar.n@univ.edu.pk',     'Lahore', 'Male',   '1989-01-15', '2013-09-01', 'Faculty', 'Lecturer',      7, NOW(), 'pass$1012');

UPDATE department SET HOD_empID = 1001 WHERE DeptID = 1; 
UPDATE department SET HOD_empID = 1005 WHERE DeptID = 2;  
UPDATE department SET HOD_empID = 1008 WHERE DeptID = 3; 
UPDATE department SET HOD_empID = 1002 WHERE DeptID = 4;  
UPDATE department SET HOD_empID = 1011 WHERE DeptID = 5;  
UPDATE department SET HOD_empID = 1012 WHERE DeptID = 6;  
UPDATE department SET HOD_empID = 1003 WHERE DeptID = 7;  
UPDATE department SET HOD_empID = 1007 WHERE DeptID = 8;  

INSERT INTO section (SecCode, Section_Name, capacity, BatchYear, DeptID) VALUES
('A','CSE Morning', 60, 2021, 1),
('B','CSE Evening', 50, 2022, 1),
('C','SE Morning', 55, 2022, 2),
('D','AI Morning',  40, 2023, 3),
('E','EE Morning', 45, 2021, 4),
('F','ME Morning',  50, 2020, 5),
('G','CE Morning',  48, 2019, 6),
('H','IS Morning',  35, 2022, 7),
('I','CS Morning',  60, 2021, 8),
('J','CSE Special', 30, 2023, 1),
('K','SE Evening',  30, 2024, 2),
('L','AI Evening',  25, 2024, 3);


INSERT INTO course (courseID, courseCode, courseName, credits, DeptID) VALUES
(3001, 'CSE101', 'Programming Fundamentals',    3, 1),
(3002, 'CSE201', 'Data Structures & Algorithms',3, 1),
(3003, 'CSE301', 'Database Systems',            3, 1),
(3004, 'SE210',  'Software Engineering I',      3, 2),
(3005, 'AI333',  'Introduction to AI',          3, 3),
(3006, 'EE110', 'Circuit Theory',              3, 4),
(3007, 'ME120',  'Thermodynamics I',           3, 5),
(3008, 'CE101',  'Strength of Materials',       3, 6),
(3009, 'IS200',  'Information Systems',         3, 7),
(3010, 'CS150',  'Computer Networks',           3, 8),
(3011, 'CSE302', 'Operating Systems',           3, 1),
(3012, 'CSE303', 'Web Technologies',            3, 1);

INSERT INTO course_prerequisite (courseID, prereqID) VALUES
(3002, 3001),  
(3003, 3002),  
(3011, 3002),  
(3012, 3001),  
(3005, 3001),  
(3003, 3001), 
(3004, 3001),  
(3009, 3001),  
(3010, 3001),  
(3006, 3001), 
(3007, 3001),  
(3008, 3001);  

INSERT INTO student_personal_data
(StdID, FirstName, LastName, contactNo, Email, Address, Gender, DateOfBirth, EnrollmentDate, DeptID, BatchYear, SecCode, password)
VALUES
(2001,'Ali','Ahmed','0300-1110001','ali.ahmed@student.edu.pk','Lahore','Male','2002-02-10','2021-08-20',1,2021,'A','stud$2001'),
(2002,'Sara','Khan','0300-1110002','sara.khan@student.edu.pk','Lahore','Female','2001-03-11','2021-08-20',1,2021,'A','stud$2002'),
(2003,'Hassan','Raza','0300-1110003','hassan.raza@student.edu.pk','Karachi','Male','2000-05-05','2020-08-20',2,2020,'C','stud$2003'),
(2004,'Zainab','Iqbal','0300-1110004','zainab.i@student.edu.pk','Islamabad','Female','2001-12-01','2021-08-20',3,2021,'D','stud$2004'),
(2005,'Usman','Malik','0300-1110005','usman.m@student.edu.pk','Lahore','Male','2002-07-19','2022-08-20',1,2022,'B','stud$2005'),
(2006,'Fatima','Saeed','0300-1110006','fatima.s@student.edu.pk','Rawalpindi','Female','2003-01-23','2022-08-20',1,2022,'J','stud$2006'),
(2007,'Bilal','Shah','0300-1110007','bilal.shah@student.edu.pk','Lahore','Male','2000-09-14','2019-08-20',4,2019,'E','stud$2007'),
(2008,'Amina','Yousuf','0300-1110008','amina.y@student.edu.pk','Karachi','Female','2001-04-04','2020-08-20',2,2020,'K','stud$2008'),
(2009,'Hira','Nawaz','0300-1110009','hira.n@student.edu.pk','Lahore','Female','2002-10-03','2021-08-20',7,2021,'H','stud$2009'),
(2010,'Nawaz','Khan','0300-1110010','nawaz.k@student.edu.pk','Multan','Male','2001-11-11','2020-08-20',5,2020,'F','stud$2010'),
(2011,'Sufyan','Iqbal','0300-1110011','sufyan.i@student.edu.pk','Lahore','Male','1999-06-02','2018-08-20',6,2018,'G','stud$2011'),
(2012,'Mariam','Aziz','0300-1110012','mariam.a@student.edu.pk','Islamabad','Female','2003-02-14','2023-08-20',1,2023,'J','stud$2012');

INSERT INTO course_offering
(OfferingID, CourseID, empID, Semester, BatchYear, SecCode, MaxStudents, CurrentStudents)
VALUES
(4001, 3001, 1003, 'Fall', 2021, 'A', 60, 45),
(4002, 3002, 1001, 'Fall', 2021, 'A', 60, 40),
(4003, 3003, 1002, 'Spring',2022,'B', 50, 30),
(4004, 3004, 1007, 'Fall', 2022, 'C', 55, 35),
(4005, 3005, 1008, 'Spring',2023,'D', 40, 28),
(4006, 3006, 1005, 'Fall', 2021, 'E', 45, 33),
(4007, 3007, 1011, 'Fall', 2020, 'F', 50, 40),
(4008, 3008, 1011, 'Spring',2019,'G', 48, 35),
(4009, 3009, 1012, 'Fall', 2021, 'H', 35, 22),
(4010, 3010, 1006, 'Spring',2021,'I', 60, 50),
(4011, 3011, 1001, 'Fall', 2022, 'A', 60, 38),
(4012, 3012, 1003, 'Spring',2023,'J', 30, 20);

INSERT INTO class_schedule
(ScheduleID, OfferingID, DayOfWeek, StartTime, EndTime, RoomNumber, ClassType)
VALUES
(5001, 4001, 'Monday',    '09:00:00','10:30:00','R-101','Lecture'),
(5002, 4002, 'Wednesday', '11:00:00','12:30:00','R-101','Lecture'),
(5003, 4003, 'Friday',    '10:00:00','11:30:00','R-202','Lecture'),
(5004, 4004, 'Tuesday',   '14:00:00','15:30:00','Lab-1','Lab'),
(5005, 4005, 'Thursday',  '09:00:00','10:30:00','R-303','Lecture'),
(5006, 4006, 'Monday',    '13:00:00','14:30:00','R-304','Lecture'),
(5007, 4007, 'Wednesday', '09:00:00','10:30:00','R-305','Lecture'),
(5008, 4008, 'Friday',    '12:00:00','13:30:00','R-306','Lecture'),
(5009, 4009, 'Tuesday',   '10:00:00','11:30:00','R-307','Lecture'),
(5010, 4010, 'Thursday',  '11:00:00','12:30:00','R-108','Lecture'),
(5011, 4011, 'Monday',    '15:00:00','16:30:00','R-109','Lecture'),
(5012, 4012, 'Wednesday', '16:00:00','17:30:00','Lab-2','Lab');

INSERT INTO enrollment
(EnrollmentID, StdID, CourseID, Semester, BatchYear, SecCode, EnrollmentDate, Status)
VALUES
(6001, 2001, 3001, 'Fall', 2021, 'A','2021-08-21','Enrolled'),
(6002, 2002, 3002, 'Fall', 2021, 'A','2021-08-22','Enrolled'),
(6003, 2003, 3004, 'Fall', 2020, 'C','2020-08-20','Completed'),
(6004, 2004, 3005, 'Spring',2022,'D','2022-01-15','Enrolled'),
(6005, 2005, 3001, 'Fall', 2022, 'B','2022-08-20','Enrolled'),
(6006, 2006, 3012, 'Spring',2023,'J','2023-01-18','Enrolled'),
(6007, 2007, 3006, 'Fall', 2019, 'E','2019-08-20','Completed'),
(6008, 2008, 3004, 'Fall', 2020, 'K','2020-08-20','Completed'),
(6009, 2009, 3009, 'Fall', 2021, 'H','2021-08-25','Enrolled'),
(6010, 2010, 3007, 'Fall', 2020, 'F','2020-08-20','Completed'),
(6011, 2011, 3008, 'Fall', 2018, 'G','2018-08-20','Completed'),
(6012, 2012, 3012, 'Spring',2023,'J','2023-01-20','Enrolled');

INSERT INTO attendance
(AttendanceID, StdID, CourseID, Semester, AttendanceDate, Status, Remarks)
VALUES
(7001, 2001, 3001, 'Fall', '2021-09-01', 'Present', 'On time'),
(7002, 2002, 3002, 'Fall', '2021-09-01', 'Absent', 'Sick'),
(7003, 2003, 3004, 'Fall', '2020-09-02', 'Present', ''),
(7004, 2004, 3005, 'Spring','2022-02-10','Present',''),
(7005, 2005, 3001, 'Fall', '2022-09-05', 'Present', ''),
(7006, 2006, 3012, 'Spring','2023-02-12','Present',''),
(7007, 2007, 3006, 'Fall', '2019-09-03', 'Present', ''),
(7008, 2008, 3004, 'Fall', '2020-09-04', 'Present', ''),
(7009, 2009, 3009, 'Fall', '2021-09-06', 'Absent', 'Leave'),
(7010, 2010, 3007, 'Fall', '2020-09-07', 'Present', ''),
(7011, 2011, 3008, 'Fall', '2018-09-08', 'Present', ''),
(7012, 2012, 3012, 'Spring','2023-02-13','Present','');

INSERT INTO grades
(GradeID, StdID, CourseID, Semester, AcademicYear, MarksObtained, TotalMarks, GradePoint, GradeLetter, Credits, Status, empID, CreatedAt)
VALUES
(8001, 2001, 3001, 'Fall', 2021,  82.5, 100, 3.30, 'A', 3, 'Pass', 1003, NOW()),
(8002, 2002, 3002, 'Fall', 2021,  75.0, 100, 3.00, 'B+',3,'Pass', 1001, NOW()),
(8003, 2003, 3004, 'Fall', 2020,  68.0, 100, 2.50, 'C+',3,'Pass', 1007, NOW()),
(8004, 2004, 3005, 'Spring',2022, 88.0, 100, 3.70, 'A', 3, 'Pass', 1008, NOW()),
(8005, 2005, 3001, 'Fall', 2022,  47.0, 100, 1.00, 'F',3,'Fail', 1003, NOW()),
(8006, 2006, 3012, 'Spring',2023,  79.0, 100, 3.10, 'B+',3,'Pass', 1003, NOW()),
(8007, 2007, 3006, 'Fall', 2019,  84.0, 100, 3.40, 'A', 3, 'Pass', 1005, NOW()),
(8008, 2008, 3004, 'Fall', 2020,  73.0, 100, 2.90, 'B', 3, 'Pass', 1007, NOW()),
(8009, 2009, 3009, 'Fall', 2021,  91.0, 100, 3.80, 'A', 3, 'Pass', 1012, NOW()),
(8010, 2010, 3007, 'Fall', 2020,  66.0, 100, 2.40, 'C', 3, 'Pass', 1011, NOW()),
(8011, 2011, 3008, 'Fall', 2018,  78.0, 100, 3.00, 'B+',3, 'Pass',1011, NOW()),
(8012, 2012, 3012, 'Spring',2023,  85.0, 100, 3.50, 'A', 3, 'Pass',1003, NOW());

INSERT INTO fees
(feeID, StdID, feeType, amount, DueDate, PaidAmount, PaymentDate, Status, CreatedDate)
VALUES
(9001, 2001,'Tuition', 150000.00, '2021-09-15', 150000.00, '2021-09-10','Paid', NOW()),
(9002, 2002,'Tuition', 150000.00, '2021-09-15', 0.00, NULL,'Pending', NOW()),
(9003, 2003,'Tuition', 145000.00, '2020-09-12', 145000.00,'2020-09-05','Paid', NOW()),
(9004, 2004,'Exam',     3000.00,   '2022-02-01', 3000.00,  '2022-01-10','Paid', NOW()),
(9005, 2005,'Tuition', 150000.00, '2022-09-15', 150000.00,'2022-09-11','Paid', NOW()),
(9006, 2006,'Admission',20000.00,  '2023-01-05', 20000.00, '2023-01-02','Paid', NOW()),
(9007, 2007,'Tuition', 140000.00, '2019-09-10', 140000.00,'2019-09-05','Paid', NOW()),
(9008, 2008,'Tuition', 145000.00, '2020-09-10', 145000.00,'2020-09-06','Paid', NOW()),
(9009, 2009,'Tuition', 150000.00, '2021-09-15', 0.00, NULL,'Pending', NOW()),
(9010, 2010,'Tuition', 148000.00, '2020-09-15', 148000.00,'2020-09-10','Paid', NOW()),
(9011, 2011,'Tuition', 142000.00, '2018-09-15', 142000.00,'2018-09-12','Paid', NOW()),
(9012, 2012,'Tuition', 150000.00, '2023-02-10', 0.00, NULL,'Pending', NOW());

INSERT INTO announcement
(AnnouncementID, Title, Content, AnnouncementType, TargetAudience, BatchYear, DeptID, PostedBy, PostDate, ExpiryDate, IsActive)
VALUES
(10001, 'Semester Registration', 'Registration opens from 1st Aug.', 'Academic','Students', 2023, 1, 1006, '2023-07-28 09:00:00', '2023-09-01', 1),
(10002, 'Workshop: AI', 'One-day AI workshop for students.', 'Event','Students', 2023, 3, 1008, '2023-03-15 10:00:00','2023-03-16', 1),
(10003, 'Fee Deadline', 'Pay tuition before due date.', 'General','Students', 2022, 1, 1010, '2022-08-01 08:00:00','2022-09-20', 0),
(10004, 'Lab Maintenance', 'Lab closed for maintenance.', 'General','Employees', 2022, 1, 1004, '2022-11-05 12:00:00','2022-11-10', 0),
(10005, 'Convocation', 'Annual convocation date announced.', 'Event','All', 2021, NULL, 1001, '2021-12-01 11:00:00','2022-01-01', 0),
(10006, 'Exam Schedule', 'Midterm schedule published.', 'Academic','Students', 2021, 1, 1001, '2021-10-10 09:00:00','2021-11-10', 0),
(10007, 'Guest Lecture', 'Guest lecture on software design.', 'Academic','Students', 2022, 2, 1002, '2022-05-05 13:00:00','2022-05-05', 0),
(10008, 'Scholarship', 'Merit scholarship awarded.', 'General','Students', 2020, 1, 1006, '2020-07-20 10:00:00','2020-12-31', 0),
(10009, 'Library Hours', 'Library timing extended during exams.', 'General','All', 2022, NULL, 1009, '2022-05-01 08:00:00','2022-06-01', 0),
(10010, 'Industrial Visit', 'Visit to local industry arranged.', 'Event','Students', 2021, 5, 1011, '2021-09-14 09:30:00','2021-09-15', 0),
(10011, 'Project Demo', 'Final year project demo schedule.', 'Academic','Students', 2023, 1, 1001, '2023-06-10 10:00:00','2023-06-11', 1),
(10012, 'Holiday Notice', 'Campus will be closed on public holiday.', 'General','All', 2023, NULL, 1006, '2023-03-23 00:00:00','2023-03-23', 1);




DELIMITER $$
CREATE TRIGGER trg_prevent_over_enrollment
BEFORE INSERT ON enrollment
FOR EACH ROW
BEGIN
    DECLARE maxCap INT;
    DECLARE currStudents INT;

    SELECT MaxStudents, CurrentStudents
    INTO maxCap, currStudents
    FROM course_offering
    WHERE CourseID = NEW.CourseID
      AND SecCode = NEW.SecCode
      AND Semester = NEW.Semester
      AND BatchYear = NEW.BatchYear;

    IF currStudents >= maxCap THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Enrollment failed: Section is full.';
    END IF;
END$$
DELIMITER ;


DELIMITER $$
CREATE TRIGGER trg_inc_current_students
AFTER INSERT ON enrollment
FOR EACH ROW
BEGIN
    UPDATE course_offering
    SET CurrentStudents = CurrentStudents + 1
    WHERE CourseID = NEW.CourseID
      AND SecCode = NEW.SecCode
      AND Semester = NEW.Semester
      AND BatchYear = NEW.BatchYear;
END$$
DELIMITER ;


DELIMITER $$
CREATE TRIGGER trg_dec_current_students
AFTER UPDATE ON enrollment
FOR EACH ROW
BEGIN
    IF NEW.Status = 'Dropped' AND OLD.Status <> 'Dropped' THEN
        UPDATE course_offering
        SET CurrentStudents = CurrentStudents - 1
        WHERE CourseID = NEW.CourseID
          AND SecCode = NEW.SecCode
          AND Semester = NEW.Semester
          AND BatchYear = NEW.BatchYear;
    END IF;
END$$
DELIMITER ;


DELIMITER $$
CREATE TRIGGER trg_announcement_only_faculty
BEFORE INSERT ON announcement
FOR EACH ROW
BEGIN
    DECLARE typeEmp VARCHAR(20);

    SELECT EmployeeType
    INTO typeEmp
    FROM employee_personal_data
    WHERE empID = NEW.PostedBy;

    IF typeEmp <> 'Faculty' THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Only faculty can post announcements.';
    END IF;
END$$
DELIMITER ;


DELIMITER $$
CREATE TRIGGER trg_auto_grade
BEFORE INSERT ON grades
FOR EACH ROW
BEGIN
    DECLARE perc DECIMAL(5,2);
    SET perc = (NEW.MarksObtained / NEW.TotalMarks) * 100;

    IF perc >= 90 THEN SET NEW.GradeLetter = 'A'; SET NEW.Status = 'Pass';
    ELSEIF perc >= 80 THEN SET NEW.GradeLetter = 'B'; SET NEW.Status = 'Pass';
    ELSEIF perc >= 70 THEN SET NEW.GradeLetter = 'C'; SET NEW.Status = 'Pass';
    ELSEIF perc >= 60 THEN SET NEW.GradeLetter = 'D'; SET NEW.Status = 'Pass';
    ELSE SET NEW.GradeLetter = 'F'; SET NEW.Status = 'Fail';
    END IF;
END$$
DELIMITER ;


DELIMITER $$
CREATE TRIGGER trg_fee_status
BEFORE INSERT ON fees
FOR EACH ROW
BEGIN
    IF NEW.PaidAmount = 0 THEN
        SET NEW.Status = 'Unpaid';
        SET NEW.PaymentDate = NULL;
    ELSEIF NEW.PaidAmount < NEW.Amount THEN
        SET NEW.Status = 'Pending';
    ELSE
        SET NEW.Status = 'Paid';
        SET NEW.PaymentDate = CURDATE();
    END IF;
END$$
DELIMITER ;

DELIMITER $$
CREATE TRIGGER trg_check_prerequisite
BEFORE INSERT ON enrollment
FOR EACH ROW
BEGIN
    DECLARE missing INT;

    SELECT COUNT(*)
    INTO missing
    FROM course_prerequisite cp
    WHERE cp.courseID = NEW.CourseID
    AND cp.prereqID NOT IN (
        SELECT CourseID 
        FROM grades 
        WHERE StdID = NEW.StdID
        AND Status = 'Pass'
    );

    IF missing > 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Prerequisite not fulfilled!';
    END IF;
END$$
DELIMITER ;


DELIMITER $$
CREATE TRIGGER trg_no_teacher_conflict
BEFORE INSERT ON class_schedule
FOR EACH ROW
BEGIN
    DECLARE conflictCount INT;
    
    SELECT COUNT(*) INTO conflictCount
    FROM class_schedule cs
    JOIN course_offering co ON cs.OfferingID = co.OfferingID
    WHERE co.empID = (SELECT empID FROM course_offering WHERE OfferingID = NEW.OfferingID)
    AND cs.DayOfWeek = NEW.DayOfWeek
    AND (
        NEW.StartTime BETWEEN cs.StartTime AND cs.EndTime OR
        NEW.EndTime BETWEEN cs.StartTime AND cs.EndTime
    );

    IF conflictCount > 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Scheduling conflict with instructor!';
    END IF;
END$$
DELIMITER ;


DELIMITER $$
CREATE TRIGGER trg_no_duplicate_enrollment
BEFORE INSERT ON enrollment
FOR EACH ROW
BEGIN
    IF EXISTS (
        SELECT 1 FROM enrollment
        WHERE StdID = NEW.StdID
        AND CourseID = NEW.CourseID
        AND Semester = NEW.Semester
        AND BatchYear = NEW.BatchYear
        AND SecCode = NEW.SecCode
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Duplicate Enrollment: Student already enrolled in this course.';
    END IF;
END$$
DELIMITER ;


DELIMITER $$
CREATE TRIGGER trg_validate_marks
BEFORE INSERT ON grades
FOR EACH ROW
BEGIN
    IF NEW.MarksObtained < 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Marks cannot be negative.';
    END IF;

    IF NEW.MarksObtained > NEW.TotalMarks THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Marks Obtained cannot exceed Total Marks.';
    END IF;
END$$
DELIMITER ;


DELIMITER $$
CREATE TRIGGER trg_validate_marks_update
BEFORE UPDATE ON grades
FOR EACH ROW
BEGIN
    IF NEW.MarksObtained < 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Marks cannot be negative.';
    END IF;

    IF NEW.MarksObtained > NEW.TotalMarks THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Marks Obtained cannot exceed Total Marks.';
    END IF;
END$$
DELIMITER ;


DELIMITER $$
CREATE TRIGGER trg_announcement_timestamp
BEFORE INSERT ON announcement
FOR EACH ROW
BEGIN
    SET NEW.PostDate = NOW();
END$$
DELIMITER ;


DELIMITER $$
CREATE TRIGGER trg_fees_timestamp
BEFORE INSERT ON fees
FOR EACH ROW
BEGIN
    SET NEW.CreatedDate = NOW();
END$$
DELIMITER ;


DELIMITER $$
CREATE TRIGGER trg_grades_timestamp
BEFORE INSERT ON grades
FOR EACH ROW
BEGIN
    SET NEW.CreatedAt = NOW();
END$$
DELIMITER ;


DELIMITER $$
CREATE TRIGGER trg_no_duplicate_attendance
BEFORE INSERT ON attendance
FOR EACH ROW
BEGIN
    IF EXISTS (
        SELECT 1 FROM attendance
        WHERE StdID = NEW.StdID
        AND CourseID = NEW.CourseID
        AND AttendanceDate = NEW.AttendanceDate
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Duplicate attendance: this student already has attendance for this date.';
    END IF;
END$$
DELIMITER ;


DELIMITER $$
CREATE TRIGGER trg_no_duplicate_fee
BEFORE INSERT ON fees
FOR EACH ROW
BEGIN
    IF EXISTS (
        SELECT 1 FROM fees
        WHERE StdID = NEW.StdID
        AND feeType = NEW.feeType
        AND DueDate = NEW.DueDate
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Duplicate fee entry detected.';
    END IF;
END$$
DELIMITER ;


DELIMITER $$
CREATE TRIGGER trg_prevent_attendance_without_enrollment
BEFORE INSERT ON attendance
FOR EACH ROW
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM enrollment
        WHERE StdID = NEW.StdID
          AND CourseID = NEW.CourseID
          AND Semester = NEW.Semester
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Cannot mark attendance: student is not enrolled in this course.';
    END IF;
END$$
DELIMITER ;


--triggers for fee 'Status' update after due date
DELIMITER $$
CREATE TRIGGER trg_update_fee_status_due
BEFORE UPDATE ON fees
FOR EACH ROW
BEGIN
    IF NEW.DueDate < CURDATE() AND NEW.Status <> 'Paid' THEN
        SET NEW.Status = 'Overdue';
    END IF;
END$$
DELIMITER ;

--prevent grade entry before course ends
DELIMITER $$
CREATE TRIGGER trg_validate_grade_entry_date
BEFORE INSERT ON grades
FOR EACH ROW
BEGIN
    DECLARE course_end_date DATE;
    
    SELECT MAX(AttendanceDate) INTO course_end_date
    FROM attendance
    WHERE CourseID = NEW.CourseID
    AND Semester = NEW.Semester;
    
    IF course_end_date IS NOT NULL AND course_end_date > CURDATE() THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Cannot enter grades before course completion.';
    END IF;
END$$
DELIMITER ;

--to maintain capacity constraint in each section
DELIMITER $$
CREATE TRIGGER trg_check_section_capacity
BEFORE INSERT ON student_personal_data
FOR EACH ROW
BEGIN
    DECLARE current_count INT;
    DECLARE max_capacity INT;
    
    -- FIXED: Join properly with section table
    SELECT COUNT(s2.StdID), s.capacity
    INTO current_count, max_capacity
    FROM section s
    LEFT JOIN student_personal_data s2 
      ON s.SecCode = s2.SecCode 
     AND s.BatchYear = s2.BatchYear
    WHERE s.SecCode = NEW.SecCode
      AND s.BatchYear = NEW.BatchYear;
    
    IF current_count >= max_capacity THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Section has reached maximum capacity.';
    END IF;
END$$
DELIMITER ;


DELIMITER $$
CREATE PROCEDURE sp_CompleteStudentEnrollment(
    IN p_StdID INT,
    IN p_OfferingID INT,
    OUT p_Result VARCHAR(200)
)
BEGIN
    DECLARE v_prereq_met BOOLEAN DEFAULT TRUE;
    DECLARE v_section_full BOOLEAN DEFAULT FALSE;
    DECLARE v_course_exists BOOLEAN DEFAULT TRUE;
    DECLARE v_student_exists BOOLEAN DEFAULT TRUE;
    DECLARE v_max_students INT;
    DECLARE v_current_students INT;
    DECLARE v_prereq_count INT;
    
    START TRANSACTION;
    
    -- Check if student exists
    IF NOT EXISTS (SELECT 1 FROM student_personal_data WHERE StdID = p_StdID) THEN
        SET p_Result = 'Student does not exist';
        ROLLBACK;
        LEAVE sp_CompleteStudentEnrollment;
    END IF;
    
    -- Check if course offering exists
    IF NOT EXISTS (SELECT 1 FROM course_offering WHERE OfferingID = p_OfferingID) THEN
        SET p_Result = 'Course offering does not exist';
        ROLLBACK;
        LEAVE sp_CompleteStudentEnrollment;
    END IF;
    
    -- Check prerequisites
    SELECT COUNT(*) INTO v_prereq_count
    FROM course_prerequisite cp
    WHERE cp.courseID = (
        SELECT CourseID FROM course_offering WHERE OfferingID = p_OfferingID
    )
    AND NOT EXISTS (
        SELECT 1 FROM grades g
        WHERE g.StdID = p_StdID
        AND g.CourseID = cp.prereqID
        AND g.Status = 'Pass'
    );
    
    IF v_prereq_count > 0 THEN
        SET p_Result = 'Prerequisites not met';
        ROLLBACK;
        LEAVE sp_CompleteStudentEnrollment;
    END IF;
    
    -- Check section capacity
    SELECT MaxStudents, CurrentStudents 
    INTO v_max_students, v_current_students
    FROM course_offering 
    WHERE OfferingID = p_OfferingID;
    
    IF v_current_students >= v_max_students THEN
        SET p_Result = 'Section is full';
        ROLLBACK;
        LEAVE sp_CompleteStudentEnrollment;
    END IF;
    
    -- Perform enrollment
    INSERT INTO enrollment (StdID, CourseID, Semester, BatchYear, SecCode, EnrollmentDate, Status)
    SELECT p_StdID, co.CourseID, co.Semester, co.BatchYear, co.SecCode, CURDATE(), 'Enrolled'
    FROM course_offering co
    WHERE co.OfferingID = p_OfferingID;
    
    SET p_Result = 'Enrollment successful';
    COMMIT;
    
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE sp_GenerateStudentReport(
    IN p_StdID INT
)
BEGIN
    -- Student personal info
    SELECT 
        spd.StdID,
        CONCAT(spd.FirstName, ' ', spd.LastName) AS StudentName,
        spd.Email,
        d.DeptName,
        spd.BatchYear,
        s.Section_Name
    FROM student_personal_data spd
    JOIN department d ON spd.DeptID = d.DeptID
    JOIN section s ON spd.SecCode = s.SecCode
    WHERE spd.StdID = p_StdID;
    
    -- Current enrollments
    SELECT 
        c.courseCode,
        c.courseName,
        e.Semester,
        e.EnrollmentDate,
        e.Status
    FROM enrollment e
    JOIN course c ON e.CourseID = c.courseID
    WHERE e.StdID = p_StdID
    AND e.Status = 'Enrolled';
    
    -- Academic performance summary
    SELECT 
        Semester,
        COUNT(*) AS CoursesTaken,
        SUM(Credits) AS TotalCredits,
        ROUND(SUM(GradePoint * Credits) / SUM(Credits), 2) AS GPA,
        SUM(CASE WHEN Status = 'Pass' THEN 1 ELSE 0 END) AS Passed,
        SUM(CASE WHEN Status = 'Fail' THEN 1 ELSE 0 END) AS Failed
    FROM grades
    WHERE StdID = p_StdID
    GROUP BY Semester
    ORDER BY Semester DESC;
    
    -- Fee status
    SELECT 
        feeType,
        SUM(amount) AS TotalAmount,
        SUM(PaidAmount) AS PaidAmount,
        SUM(amount - PaidAmount) AS DueAmount,
        COUNT(CASE WHEN Status = 'Pending' THEN 1 END) AS Pending,
        COUNT(CASE WHEN Status = 'Overdue' THEN 1 END) AS Overdue
    FROM fees
    WHERE StdID = p_StdID
    GROUP BY feeType;
    
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE sp_GenerateStudentReport(
    IN p_StdID INT
)
BEGIN
    -- Student personal info
    SELECT 
        spd.StdID,
        CONCAT(spd.FirstName, ' ', spd.LastName) AS StudentName,
        spd.Email,
        d.DeptName,
        spd.BatchYear,
        s.Section_Name
    FROM student_personal_data spd
    JOIN department d ON spd.DeptID = d.DeptID
    JOIN section s ON spd.SecCode = s.SecCode
    WHERE spd.StdID = p_StdID;
    
    -- Current enrollments
    SELECT 
        c.courseCode,
        c.courseName,
        e.Semester,
        e.EnrollmentDate,
        e.Status
    FROM enrollment e
    JOIN course c ON e.CourseID = c.courseID
    WHERE e.StdID = p_StdID
    AND e.Status = 'Enrolled';
    
    -- Academic performance summary
    SELECT 
        Semester,
        COUNT(*) AS CoursesTaken,
        SUM(Credits) AS TotalCredits,
        ROUND(SUM(GradePoint * Credits) / SUM(Credits), 2) AS GPA,
        SUM(CASE WHEN Status = 'Pass' THEN 1 ELSE 0 END) AS Passed,
        SUM(CASE WHEN Status = 'Fail' THEN 1 ELSE 0 END) AS Failed
    FROM grades
    WHERE StdID = p_StdID
    GROUP BY Semester
    ORDER BY Semester DESC;
    
    -- Fee status
    SELECT 
        feeType,
        SUM(amount) AS TotalAmount,
        SUM(PaidAmount) AS PaidAmount,
        SUM(amount - PaidAmount) AS DueAmount,
        COUNT(CASE WHEN Status = 'Pending' THEN 1 END) AS Pending,
        COUNT(CASE WHEN Status = 'Overdue' THEN 1 END) AS Overdue
    FROM fees
    WHERE StdID = p_StdID
    GROUP BY feeType;
    
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE sp_BatchProcessAttendance(
    IN p_CourseID INT,
    IN p_Semester VARCHAR(20),
    IN p_AttendanceDate DATE,
    IN p_Status ENUM('Present','Absent','Leave')
)
BEGIN
    DECLARE v_done INT DEFAULT 0;
    DECLARE v_stdID INT;
    DECLARE cur_students CURSOR FOR 
        SELECT StdID 
        FROM enrollment 
        WHERE CourseID = p_CourseID 
        AND Semester = p_Semester
        AND Status = 'Enrolled';
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = 1;
    
    START TRANSACTION;
    
    OPEN cur_students;
    
    read_loop: LOOP
        FETCH cur_students INTO v_stdID;
        IF v_done THEN
            LEAVE read_loop;
        END IF;
        
        INSERT INTO attendance (StdID, CourseID, Semester, AttendanceDate, Status)
        VALUES (v_stdID, p_CourseID, p_Semester, p_AttendanceDate, p_Status)
        ON DUPLICATE KEY UPDATE Status = p_Status;
        
    END LOOP;
    
    CLOSE cur_students;
    
    COMMIT;
    
    SELECT 'Batch attendance processed successfully' AS Result;
    
END$$
DELIMITER ;


DELIMITER $$
CREATE PROCEDURE sp_TransferStudentSection(
    IN p_StdID INT,
    IN p_FromSection CHAR(1),
    IN p_ToSection CHAR(1),
    IN p_BatchYear YEAR,
    OUT p_Result VARCHAR(200)
)
BEGIN
    DECLARE v_from_capacity INT;
    DECLARE v_to_capacity INT;
    DECLARE v_from_count INT;
    DECLARE v_to_count INT;
    
    START TRANSACTION;
    
    -- Get section capacities
    SELECT capacity INTO v_from_capacity
    FROM section WHERE SecCode = p_FromSection;
    
    SELECT capacity INTO v_to_capacity
    FROM section WHERE SecCode = p_ToSection;
    
    -- Get current student counts
    SELECT COUNT(*) INTO v_from_count
    FROM student_personal_data
    WHERE SecCode = p_FromSection AND BatchYear = p_BatchYear;
    
    SELECT COUNT(*) INTO v_to_count
    FROM student_personal_data
    WHERE SecCode = p_ToSection AND BatchYear = p_BatchYear;
    
    -- Check if target section has capacity
    IF v_to_count >= v_to_capacity THEN
        SET p_Result = 'Target section is full';
        ROLLBACK;
        LEAVE sp_TransferStudentSection;
    END IF;
    
    -- Update student section
    UPDATE student_personal_data
    SET SecCode = p_ToSection
    WHERE StdID = p_StdID
    AND SecCode = p_FromSection
    AND BatchYear = p_BatchYear;
    
    -- Update all enrollments to new section
    UPDATE enrollment
    SET SecCode = p_ToSection
    WHERE StdID = p_StdID
    AND BatchYear = p_BatchYear
    AND Status = 'Enrolled';
    
    SET p_Result = 'Transfer completed successfully';
    COMMIT;
    
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE sp_CourseRegistrationWithFees(
    IN p_StdID INT,
    IN p_CourseIDs VARCHAR(255),  -- Comma separated course IDs
    IN p_Semester VARCHAR(20),
    OUT p_TotalFee DECIMAL(10,2),
    OUT p_Result VARCHAR(200)
)
BEGIN
    DECLARE v_course_count INT;
    DECLARE v_total_credits INT DEFAULT 0;
    DECLARE v_fee_per_credit DECIMAL(10,2) DEFAULT 5000; -- Example fee per credit
    DECLARE v_i INT DEFAULT 1;
    DECLARE v_course_id INT;
    
    START TRANSACTION;
    
    -- Parse course IDs
    SET v_course_count = LENGTH(p_CourseIDs) - LENGTH(REPLACE(p_CourseIDs, ',', '')) + 1;
    
    WHILE v_i <= v_course_count DO
        SET v_course_id = CAST(SUBSTRING_INDEX(SUBSTRING_INDEX(p_CourseIDs, ',', v_i), ',', -1) AS UNSIGNED);
        
        -- Check if course exists
        IF NOT EXISTS (SELECT 1 FROM course WHERE courseID = v_course_id) THEN
            SET p_Result = CONCAT('Course ID ', v_course_id, ' does not exist');
            ROLLBACK;
            LEAVE sp_CourseRegistrationWithFees;
        END IF;
        
        -- Check prerequisites
        IF EXISTS (
            SELECT 1 FROM course_prerequisite cp
            WHERE cp.courseID = v_course_id
            AND NOT EXISTS (
                SELECT 1 FROM grades g
                WHERE g.StdID = p_StdID
                AND g.CourseID = cp.prereqID
                AND g.Status = 'Pass'
            )
        ) THEN
            SET p_Result = CONCAT('Prerequisites not met for course ID ', v_course_id);
            ROLLBACK;
            LEAVE sp_CourseRegistrationWithFees;
        END IF;
        
        -- Add credits to total
        SELECT Credits INTO @course_credits FROM course WHERE courseID = v_course_id;
        SET v_total_credits = v_total_credits + @course_credits;
        
        SET v_i = v_i + 1;
    END WHILE;
    
    -- Calculate total fee
    SET p_TotalFee = v_total_credits * v_fee_per_credit;
    
    -- Create fee record
    INSERT INTO fees (StdID, feeType, amount, DueDate, PaidAmount, Status)
    VALUES (p_StdID, 'Tuition', p_TotalFee, 
            DATE_ADD(CURDATE(), INTERVAL 30 DAY), 
            0, 'Pending');
    
    SET p_Result = CONCAT('Registration successful. Total fee: ', p_TotalFee);
    
    COMMIT;
    
END$$
DELIMITER ;

