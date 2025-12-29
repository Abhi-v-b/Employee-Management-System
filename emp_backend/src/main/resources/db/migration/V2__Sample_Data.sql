-- Sample data for Employee Management System

-- Insert sample departments
INSERT INTO departments (name, description) VALUES
('Engineering', 'Software development and technical operations'),
('Human Resources', 'Employee management and organizational development'),
('Marketing', 'Brand promotion and customer engagement'),
('Finance', 'Financial planning and accounting');

-- Insert sample employees
INSERT INTO employees (first_name, last_name, email, phone, join_date, department_id, role, manager_id) VALUES
-- Admin user
('John', 'Admin', 'admin@company.com', '+1-555-0001', '2020-01-01', 1, 'ADMIN', NULL),

-- HR users
('Sarah', 'Johnson', 'sarah.johnson@company.com', '+1-555-0002', '2020-02-01', 2, 'HR', NULL),

-- Managers
('Mike', 'Smith', 'mike.smith@company.com', '+1-555-0003', '2020-03-01', 1, 'MANAGER', 1),
('Lisa', 'Brown', 'lisa.brown@company.com', '+1-555-0004', '2020-04-01', 3, 'MANAGER', 1),

-- Regular employees
('David', 'Wilson', 'david.wilson@company.com', '+1-555-0005', '2021-01-15', 1, 'EMPLOYEE', 3),
('Emma', 'Davis', 'emma.davis@company.com', '+1-555-0006', '2021-02-20', 1, 'EMPLOYEE', 3),
('James', 'Miller', 'james.miller@company.com', '+1-555-0007', '2021-03-10', 3, 'EMPLOYEE', 4),
('Anna', 'Garcia', 'anna.garcia@company.com', '+1-555-0008', '2021-04-05', 4, 'EMPLOYEE', NULL);

-- Insert sample users (passwords are hashed version of 'password123')
-- Note: In production, use proper password hashing
INSERT INTO users (username, password_hash, role, employee_id) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFe5ldxIjbYpdsyeE4y2OFu', 'ADMIN', 1),
('sarah.johnson', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFe5ldxIjbYpdsyeE4y2OFu', 'HR', 2),
('mike.smith', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFe5ldxIjbYpdsyeE4y2OFu', 'MANAGER', 3),
('lisa.brown', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFe5ldxIjbYpdsyeE4y2OFu', 'MANAGER', 4),
('david.wilson', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFe5ldxIjbYpdsyeE4y2OFu', 'EMPLOYEE', 5),
('emma.davis', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFe5ldxIjbYpdsyeE4y2OFu', 'EMPLOYEE', 6),
('james.miller', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFe5ldxIjbYpdsyeE4y2OFu', 'EMPLOYEE', 7),
('anna.garcia', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFe5ldxIjbYpdsyeE4y2OFu', 'EMPLOYEE', 8);