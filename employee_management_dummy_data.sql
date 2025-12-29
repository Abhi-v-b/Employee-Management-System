-- Employee Management System - Database Setup with Dummy Data
-- Run this script in MySQL to create database and populate with test data

-- LOGIN CREDENTIALS FOR TESTING:
-- Admin: username='admin', password='admin123'
-- All employees use their email prefix as username (e.g., 'john.doe') with password='password123'
-- 
-- ROLES:
-- ADMIN: System Administrator (admin)
-- HR: Human Resources (sarah.johnson)
-- MANAGER: Department Managers (john.doe, michael.brown, david.wilson, jennifer.anderson, brian.jackson)
-- EMPLOYEE: Regular employees (all others)
--
-- ROLE-BASED ACCESS CONTROL:
-- EMPLOYEES: Can only view/modify their own attendance and leave requests
-- MANAGERS: Can view/modify their team members' data + their own data
-- HR: Can view/modify all employees' data
-- ADMIN: Full access to all data and system functions
--
-- ID MAPPING (SimpleUser.id = Employee.id):
-- Admin (ID: 1) - No employee record (system user)
-- John Doe (ID: 2) - Engineering Manager
-- Jane Smith (ID: 3) - Engineering Employee (reports to John)
-- Robert Johnson (ID: 4) - Engineering Employee (reports to John)
-- Emily Davis (ID: 5) - Engineering Employee (reports to John)
-- Sarah Johnson (ID: 6) - HR Manager
-- Lisa Williams (ID: 7) - HR Employee (reports to Sarah)
-- Michael Brown (ID: 8) - Marketing Manager
-- Ashley Miller (ID: 9) - Marketing Employee (reports to Michael)
-- Chris Wilson (ID: 10) - Marketing Employee (reports to Michael)
-- David Wilson (ID: 11) - Finance Manager
-- Maria Garcia (ID: 12) - Finance Employee (reports to David)
-- James Martinez (ID: 13) - Finance Employee (reports to David)
-- Jennifer Anderson (ID: 14) - Sales Manager
-- Kevin Taylor (ID: 15) - Sales Employee (reports to Jennifer)
-- Amanda Thomas (ID: 16) - Sales Employee (reports to Jennifer)
-- Brian Jackson (ID: 17) - Operations Manager
-- Nicole White (ID: 18) - Operations Employee (reports to Brian)
-- Daniel Harris (ID: 19) - Operations Employee (reports to Brian)

-- Create database
CREATE DATABASE IF NOT EXISTS employee_management;
USE employee_management;

-- Create departments table and insert dummy data
INSERT INTO departments (name, description, created_at, updated_at) VALUES
('Engineering', 'Software development and technical operations', NOW(), NOW()),
('Human Resources', 'Employee relations and organizational development', NOW(), NOW()),
('Marketing', 'Brand promotion and customer engagement', NOW(), NOW()),
('Finance', 'Financial planning and accounting', NOW(), NOW()),
('Sales', 'Customer acquisition and revenue generation', NOW(), NOW()),
('Operations', 'Business operations and process management', NOW(), NOW());

-- Create simple_users table and insert authentication users
-- Keep only admin user and add individual user accounts for each employee
INSERT INTO simple_users (username, password, role, first_name, last_name) VALUES
('admin', 'admin123', 'ADMIN', 'System', 'Administrator'),
-- Engineering Department
('john.doe', 'password123', 'MANAGER', 'John', 'Doe'),
('jane.smith', 'password123', 'EMPLOYEE', 'Jane', 'Smith'),
('robert.johnson', 'password123', 'EMPLOYEE', 'Robert', 'Johnson'),
('emily.davis', 'password123', 'EMPLOYEE', 'Emily', 'Davis'),
-- HR Department
('sarah.johnson', 'password123', 'HR', 'Sarah', 'Johnson'),
('lisa.williams', 'password123', 'EMPLOYEE', 'Lisa', 'Williams'),
-- Marketing Department
('michael.brown', 'password123', 'MANAGER', 'Michael', 'Brown'),
('ashley.miller', 'password123', 'EMPLOYEE', 'Ashley', 'Miller'),
('chris.wilson', 'password123', 'EMPLOYEE', 'Chris', 'Wilson'),
-- Finance Department
('david.wilson', 'password123', 'MANAGER', 'David', 'Wilson'),
('maria.garcia', 'password123', 'EMPLOYEE', 'Maria', 'Garcia'),
('james.martinez', 'password123', 'EMPLOYEE', 'James', 'Martinez'),
-- Sales Department
('jennifer.anderson', 'password123', 'MANAGER', 'Jennifer', 'Anderson'),
('kevin.taylor', 'password123', 'EMPLOYEE', 'Kevin', 'Taylor'),
('amanda.thomas', 'password123', 'EMPLOYEE', 'Amanda', 'Thomas'),
-- Operations Department
('brian.jackson', 'password123', 'MANAGER', 'Brian', 'Jackson'),
('nicole.white', 'password123', 'EMPLOYEE', 'Nicole', 'White'),
('daniel.harris', 'password123', 'EMPLOYEE', 'Daniel', 'Harris');

-- Insert employees with proper department relationships and matching IDs with simple_users
-- IMPORTANT: Employee IDs must match SimpleUser IDs for proper authentication mapping
-- First, insert managers and senior employees with specific IDs to match simple_users table

-- Engineering Department (SimpleUser IDs: 2-5)
INSERT INTO employees (id, first_name, last_name, email, phone, join_date, department_id, role, manager_id, created_at, updated_at) VALUES
(2, 'John', 'Doe', 'john.doe@company.com', '+1-555-0101', '2022-01-15', 1, 'MANAGER', NULL, NOW(), NOW()),
(3, 'Jane', 'Smith', 'jane.smith@company.com', '+1-555-0102', '2021-06-10', 1, 'EMPLOYEE', 2, NOW(), NOW()),
(4, 'Robert', 'Johnson', 'robert.johnson@company.com', '+1-555-0103', '2023-03-20', 1, 'EMPLOYEE', 2, NOW(), NOW()),
(5, 'Emily', 'Davis', 'emily.davis@company.com', '+1-555-0104', '2022-11-05', 1, 'EMPLOYEE', 2, NOW(), NOW()),

-- HR Department (SimpleUser IDs: 6-7)
(6, 'Sarah', 'Johnson', 'sarah.johnson@company.com', '+1-555-0201', '2021-09-12', 2, 'HR', NULL, NOW(), NOW()),
(7, 'Lisa', 'Williams', 'lisa.williams@company.com', '+1-555-0202', '2023-02-28', 2, 'EMPLOYEE', 6, NOW(), NOW()),

-- Marketing Department (SimpleUser IDs: 8-10)
(8, 'Michael', 'Brown', 'michael.brown@company.com', '+1-555-0301', '2022-08-15', 3, 'MANAGER', NULL, NOW(), NOW()),
(9, 'Ashley', 'Miller', 'ashley.miller@company.com', '+1-555-0302', '2023-04-10', 3, 'EMPLOYEE', 8, NOW(), NOW()),
(10, 'Chris', 'Wilson', 'chris.wilson@company.com', '+1-555-0303', '2022-12-01', 3, 'EMPLOYEE', 8, NOW(), NOW()),

-- Finance Department (SimpleUser IDs: 11-13)
(11, 'David', 'Wilson', 'david.wilson@company.com', '+1-555-0401', '2021-07-18', 4, 'MANAGER', NULL, NOW(), NOW()),
(12, 'Maria', 'Garcia', 'maria.garcia@company.com', '+1-555-0402', '2023-01-25', 4, 'EMPLOYEE', 11, NOW(), NOW()),
(13, 'James', 'Martinez', 'james.martinez@company.com', '+1-555-0403', '2022-10-08', 4, 'EMPLOYEE', 11, NOW(), NOW()),

-- Sales Department (SimpleUser IDs: 14-16)
(14, 'Jennifer', 'Anderson', 'jennifer.anderson@company.com', '+1-555-0501', '2022-05-20', 5, 'MANAGER', NULL, NOW(), NOW()),
(15, 'Kevin', 'Taylor', 'kevin.taylor@company.com', '+1-555-0502', '2023-06-15', 5, 'EMPLOYEE', 14, NOW(), NOW()),
(16, 'Amanda', 'Thomas', 'amanda.thomas@company.com', '+1-555-0503', '2022-09-30', 5, 'EMPLOYEE', 14, NOW(), NOW()),

-- Operations Department (SimpleUser IDs: 17-19)
(17, 'Brian', 'Jackson', 'brian.jackson@company.com', '+1-555-0601', '2021-11-12', 6, 'MANAGER', NULL, NOW(), NOW()),
(18, 'Nicole', 'White', 'nicole.white@company.com', '+1-555-0602', '2023-03-08', 6, 'EMPLOYEE', 17, NOW(), NOW()),
(19, 'Daniel', 'Harris', 'daniel.harris@company.com', '+1-555-0603', '2022-07-22', 6, 'EMPLOYEE', 17, NOW(), NOW());

-- Note: ActivityLog references User entity (users table), but we're using SimpleUser for authentication
-- For now, we'll skip activity logs since there's no direct relationship between SimpleUser and ActivityLog
-- The activity logs will be created automatically when users perform actions through the application

-- INSERT INTO activity_logs (user_id, action, details, timestamp) VALUES
-- Activity logs will be populated automatically by the application when users perform actions

-- Display summary of inserted data
SELECT 'Data insertion completed successfully!' as Status;

SELECT 
    'Departments' as Table_Name, 
    COUNT(*) as Record_Count 
FROM departments
UNION ALL
SELECT 
    'Simple Users' as Table_Name, 
    COUNT(*) as Record_Count 
FROM simple_users
UNION ALL
SELECT 
    'Employees' as Table_Name, 
    COUNT(*) as Record_Count 
FROM employees;

-- Show sample data
SELECT 'Sample Departments:' as Info;
SELECT id, name, description FROM departments LIMIT 3;

SELECT 'Sample Employees:' as Info;
SELECT 
    e.id, 
    e.first_name, 
    e.last_name, 
    e.email, 
    d.name as department,
    e.role
FROM employees e 
JOIN departments d ON e.department_id = d.id 
LIMIT 5;

SELECT 'Authentication Users:' as Info;
SELECT id, username, role, first_name, last_name FROM simple_users;

-- Add attendance and leave management tables

-- Drop existing tables if they exist (to avoid conflicts)
DROP TABLE IF EXISTS leave_requests;
DROP TABLE IF EXISTS attendance;

-- Create attendance table
CREATE TABLE attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    date DATE NOT NULL,
    status ENUM('PRESENT', 'ABSENT', 'LATE', 'HALF_DAY', 'WORK_FROM_HOME') NOT NULL,
    check_in_time TIME,
    check_out_time TIME,
    notes VARCHAR(500),
    marked_by_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    UNIQUE KEY unique_employee_date (employee_id, date)
);

-- Create leave_requests table
CREATE TABLE leave_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    leave_type ENUM('ANNUAL', 'SICK', 'PERSONAL', 'MATERNITY', 'PATERNITY', 'EMERGENCY', 'UNPAID') NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    reason TEXT,
    status ENUM('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    approver_id BIGINT,
    approver_comments VARCHAR(500),
    approved_at TIMESTAMP NULL,
    total_days INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE
);

-- Insert sample attendance data for the last 30 days
INSERT INTO attendance (employee_id, date, status, check_in_time, check_out_time, notes, created_at, updated_at) VALUES
-- John Doe (Engineering Manager - ID: 2)
(2, CURDATE() - INTERVAL 1 DAY, 'PRESENT', '09:00:00', '18:00:00', 'Regular day', NOW(), NOW()),
(2, CURDATE() - INTERVAL 2 DAY, 'PRESENT', '09:15:00', '18:30:00', 'Slightly late', NOW(), NOW()),
(2, CURDATE() - INTERVAL 3 DAY, 'PRESENT', '08:45:00', '17:45:00', 'Early start', NOW(), NOW()),
(2, CURDATE() - INTERVAL 4 DAY, 'WORK_FROM_HOME', '09:00:00', '17:00:00', 'WFH - Team meeting', NOW(), NOW()),
(2, CURDATE() - INTERVAL 5 DAY, 'PRESENT', '09:00:00', '18:00:00', 'Regular day', NOW(), NOW()),

-- Jane Smith (Engineering Employee - ID: 3)
(3, CURDATE() - INTERVAL 1 DAY, 'PRESENT', '09:30:00', '18:30:00', 'Regular day', NOW(), NOW()),
(3, CURDATE() - INTERVAL 2 DAY, 'LATE', '10:00:00', '19:00:00', 'Traffic jam', NOW(), NOW()),
(3, CURDATE() - INTERVAL 3 DAY, 'PRESENT', '09:00:00', '18:00:00', 'On time', NOW(), NOW()),
(3, CURDATE() - INTERVAL 4 DAY, 'WORK_FROM_HOME', '09:00:00', '17:30:00', 'WFH - Development work', NOW(), NOW()),
(3, CURDATE() - INTERVAL 5 DAY, 'PRESENT', '09:15:00', '18:15:00', 'Regular day', NOW(), NOW()),

-- Sarah Johnson (HR - ID: 6)
(6, CURDATE() - INTERVAL 1 DAY, 'PRESENT', '08:30:00', '17:30:00', 'HR meetings', NOW(), NOW()),
(6, CURDATE() - INTERVAL 2 DAY, 'PRESENT', '08:45:00', '17:45:00', 'Interview sessions', NOW(), NOW()),
(6, CURDATE() - INTERVAL 3 DAY, 'HALF_DAY', '08:30:00', '13:00:00', 'Personal appointment', NOW(), NOW()),
(6, CURDATE() - INTERVAL 4 DAY, 'PRESENT', '08:30:00', '17:30:00', 'Regular day', NOW(), NOW()),
(6, CURDATE() - INTERVAL 5 DAY, 'PRESENT', '08:30:00', '17:30:00', 'Policy review', NOW(), NOW());

-- Insert sample leave requests
INSERT INTO leave_requests (employee_id, leave_type, start_date, end_date, reason, status, total_days, approver_id, approved_at, created_at, updated_at) VALUES
-- Approved leave requests
(3, 'ANNUAL', CURDATE() + INTERVAL 10 DAY, CURDATE() + INTERVAL 12 DAY, 'Family vacation', 'APPROVED', 3, 2, NOW() - INTERVAL 2 DAY, NOW(), NOW()),
(5, 'SICK', CURDATE() - INTERVAL 3 DAY, CURDATE() - INTERVAL 2 DAY, 'Flu symptoms', 'APPROVED', 2, 2, NOW() - INTERVAL 4 DAY, NOW(), NOW()),
(7, 'PERSONAL', CURDATE() + INTERVAL 15 DAY, CURDATE() + INTERVAL 15 DAY, 'Personal matter', 'APPROVED', 1, 6, NOW() - INTERVAL 1 DAY, NOW(), NOW()),

-- Pending leave requests
(4, 'ANNUAL', CURDATE() + INTERVAL 20 DAY, CURDATE() + INTERVAL 25 DAY, 'Summer vacation', 'PENDING', 6, NULL, NULL, NOW(), NOW()),
(9, 'SICK', CURDATE() + INTERVAL 5 DAY, CURDATE() + INTERVAL 6 DAY, 'Medical appointment', 'PENDING', 2, NULL, NULL, NOW(), NOW()),
(12, 'PERSONAL', CURDATE() + INTERVAL 8 DAY, CURDATE() + INTERVAL 8 DAY, 'Moving house', 'PENDING', 1, NULL, NULL, NOW(), NOW()),

-- Rejected leave request
(15, 'ANNUAL', CURDATE() + INTERVAL 2 DAY, CURDATE() + INTERVAL 9 DAY, 'Last minute vacation', 'REJECTED', 8, 14, NOW() - INTERVAL 1 DAY, NOW(), NOW());

-- Display summary of new data
SELECT 'Attendance and Leave Management data inserted successfully!' as Status;

SELECT 
    'Attendance Records' as Table_Name, 
    COUNT(*) as Record_Count 
FROM attendance
UNION ALL
SELECT 
    'Leave Requests' as Table_Name, 
    COUNT(*) as Record_Count 
FROM leave_requests;