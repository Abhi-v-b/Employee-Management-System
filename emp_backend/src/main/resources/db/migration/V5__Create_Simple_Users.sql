-- Create simple_users table for simple authentication
-- This replaces the complex users table for development/testing

CREATE TABLE simple_users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(50) NOT NULL,  -- Plain text for development
    role ENUM('ADMIN', 'HR', 'MANAGER', 'EMPLOYEE') NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert test users with simple passwords
INSERT INTO simple_users (username, password, role, first_name, last_name) VALUES
('admin', 'admin', 'ADMIN', 'System', 'Administrator'),
('hr', 'hr', 'HR', 'HR', 'Manager'),
('manager', 'manager', 'MANAGER', 'Team', 'Manager'),
('employee', 'employee', 'EMPLOYEE', 'Regular', 'Employee');