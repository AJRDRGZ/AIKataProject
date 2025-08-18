-- Employee Management System Database Schema
-- Copyright (c) 2009 LegacyCorp Inc.
-- 
-- Initial database setup and test data
-- WARNING: Contains test data with fake but realistic-looking information

-- Create employees table
CREATE TABLE IF NOT EXISTS employees (
    id INT PRIMARY KEY AUTO_INCREMENT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    ssn VARCHAR(11) UNIQUE, -- Should be encrypted but isn't
    salary DOUBLE NOT NULL,
    hire_date DATE,
    department_id INT,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create departments table
CREATE TABLE IF NOT EXISTS departments (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    manager_id INT,
    budget DOUBLE DEFAULT 0,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create users table for authentication (unused currently)
CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL, -- Plain text passwords!
    role VARCHAR(20) DEFAULT 'USER',
    last_login TIMESTAMP,
    active BOOLEAN DEFAULT TRUE
);

-- Insert test departments
INSERT INTO departments (name, description, manager_id, budget) VALUES 
('Engineering', 'Software development and IT infrastructure', 1, 500000),
('Marketing', 'Marketing and customer relations', 2, 200000),
('HR', 'Human resources and recruitment', 3, 150000),
('Sales', 'Sales and business development', 4, 300000),
('Finance', 'Accounting and financial planning', 5, 100000),
('General', 'General administrative tasks', 0, 50000);

-- Insert test employees (with fake but realistic data)
INSERT INTO employees (first_name, last_name, ssn, salary, hire_date, department_id, status) VALUES 
('John', 'Doe', '123-45-6789', 75000, '2008-01-15', 1, 'ACTIVE'),
('Jane', 'Smith', '987-65-4321', 85000, '2009-03-22', 2, 'ACTIVE'),
('Bob', 'Johnson', '555-12-3456', 65000, '2007-06-10', 3, 'ACTIVE'),
('Alice', 'Williams', '111-22-3333', 95000, '2008-11-05', 1, 'ACTIVE'),
('Charlie', 'Brown', '444-55-6666', 55000, '2009-02-14', 4, 'ACTIVE'),
('Diana', 'Davis', '777-88-9999', 70000, '2007-09-30', 5, 'ACTIVE'),
('Eve', 'Wilson', '222-33-4444', 60000, '2008-07-18', 3, 'INACTIVE'),
('Frank', 'Miller', '666-77-8888', 80000, '2009-01-12', 1, 'ACTIVE'),
('Grace', 'Taylor', '333-44-5555', 52000, '2007-12-03', 6, 'TERMINATED'),
('Henry', 'Anderson', '888-99-0000', 72000, '2008-08-25', 2, 'ACTIVE');

-- Insert test users (plain text passwords - security issue)
INSERT INTO users (username, password, role, active) VALUES 
('admin', 'password123', 'ADMIN', true),
('manager', 'manager456', 'MANAGER', true),
('hr', 'hr789', 'HR', true),
('user', 'user123', 'USER', true),
('guest', 'guest', 'GUEST', false);

-- Create some indexes (not all necessary ones)
CREATE INDEX IF NOT EXISTS idx_emp_last_name ON employees(last_name);
CREATE INDEX IF NOT EXISTS idx_emp_dept ON employees(department_id);
-- Missing index on ssn - performance issue for searches

-- Add some constraints that should have been there from the start
-- ALTER TABLE employees ADD CONSTRAINT fk_emp_dept 
--     FOREIGN KEY (department_id) REFERENCES departments(id);
-- Commented out because it might cause issues with test data

-- Insert some additional test data with problematic values
INSERT INTO employees (first_name, last_name, ssn, salary, hire_date, department_id, status) VALUES 
('Test', 'Employee', '000-00-0000', 0, '2009-01-01', 999, 'ACTIVE'), -- Invalid department
('', 'NoFirstName', '123-00-0000', 50000, '2009-01-01', 6, 'ACTIVE'), -- Empty first name
('VeryLongFirstNameThatExceedsNormalLimits', 'LongName', '456-00-0000', 50000, '2009-01-01', 6, 'ACTIVE'), -- Long name
('Null', 'Test', NULL, 50000, '2009-01-01', 6, 'ACTIVE'), -- Null SSN
('Negative', 'Salary', '789-00-0000', -1000, '2009-01-01', 6, 'ACTIVE'); -- Negative salary

-- Views that might be useful but aren't used
CREATE VIEW IF NOT EXISTS active_employees AS 
SELECT e.*, d.name as department_name 
FROM employees e 
LEFT JOIN departments d ON e.department_id = d.id 
WHERE e.status = 'ACTIVE';

-- Stored procedures that don't work properly
DELIMITER //
-- This procedure has a bug - doesn't handle null values
CREATE PROCEDURE IF NOT EXISTS GetEmployeeSalaryTotal(IN dept_id INT, OUT total_salary DOUBLE)
BEGIN
    SELECT SUM(salary) INTO total_salary 
    FROM employees 
    WHERE department_id = dept_id AND status = 'ACTIVE';
END //
DELIMITER ;

-- Add some audit table that's never used
CREATE TABLE IF NOT EXISTS audit_log (
    id INT PRIMARY KEY AUTO_INCREMENT,
    table_name VARCHAR(50),
    operation VARCHAR(10),
    old_values TEXT,
    new_values TEXT,
    user_id VARCHAR(50),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Test data with special characters and edge cases
INSERT INTO employees (first_name, last_name, ssn, salary, hire_date, department_id, status) VALUES 
('José', 'García', '101-01-0101', 60000, '2008-05-15', 1, 'ACTIVE'), -- Unicode characters
('Mary-Jane', 'O''Connor', '202-02-0202', 55000, '2008-06-20', 2, 'ACTIVE'), -- Special characters
('Dr.', 'Smith Jr.', '303-03-0303', 90000, '2007-03-10', 3, 'ACTIVE'); -- Titles in name

COMMIT;