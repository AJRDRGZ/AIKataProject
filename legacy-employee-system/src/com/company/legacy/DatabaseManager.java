/**
 * Database Manager - Singleton pattern (not thread-safe)
 * Copyright (c) 2009 LegacyCorp Inc.
 * 
 * Handles all database operations
 * TODO: This class is getting too big - consider splitting
 * 
 * @author Bob Johnson
 */
package com.company.legacy;

import java.sql.*;
import java.util.ArrayList;
import java.util.Properties;
import java.io.FileInputStream;

public class DatabaseManager {
    
    private static DatabaseManager instance; // Not thread-safe singleton
    
    // Hardcoded database configuration - should be in config file
    private static final String DB_URL = "jdbc:h2:./data/employees";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";
    
    private Connection connection;
    
    private DatabaseManager() {
        // Private constructor
    }
    
    // Non-thread-safe singleton implementation
    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }
    
    // Resource leak - connections never closed properly
    public void initializeDatabase() {
        try {
            Class.forName("org.h2.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            
            // Create tables if they don't exist
            Statement stmt = connection.createStatement();
            
            String createEmployeesTable = "CREATE TABLE IF NOT EXISTS employees (" +
                    "id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "first_name VARCHAR(50), " +
                    "last_name VARCHAR(50), " +
                    "ssn VARCHAR(11), " +
                    "salary DOUBLE, " +
                    "hire_date DATE, " +
                    "department_id INT, " +
                    "status VARCHAR(20))";
            
            stmt.executeUpdate(createEmployeesTable);
            
            String createDepartmentsTable = "CREATE TABLE IF NOT EXISTS departments (" +
                    "id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "name VARCHAR(100), " +
                    "description TEXT, " +
                    "manager_id INT)";
            
            stmt.executeUpdate(createDepartmentsTable);
            
            // Create basic departments if they don't exist
            createBasicDepartments(stmt);
            
            // Never close statement - resource leak
            
        } catch (Exception e) {
            System.out.println("Database initialization failed: " + e.getMessage());
            // Swallow exception - bad practice
        }
    }
    
    // Create basic departments for test data
    private void createBasicDepartments(Statement stmt) {
        try {
            // Check if departments already exist
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM departments");
            rs.next();
            int count = rs.getInt(1);
            
            if (count == 0) {
                // Insert basic departments
                stmt.executeUpdate("INSERT INTO departments (name, description, manager_id) VALUES " +
                                 "('Engineering', 'Software development and IT', 0), " +
                                 "('Marketing', 'Marketing and customer relations', 0), " +
                                 "('HR', 'Human resources', 0), " +
                                 "('Sales', 'Sales and business development', 0), " +
                                 "('Finance', 'Accounting and financial planning', 0), " +
                                 "('General', 'General administrative tasks', 0)");
            }
        } catch (Exception e) {
            // Silent failure - another intentional bug
        }
    }
    
    // SQL Injection vulnerability - using string concatenation
    public Employee findEmployeeByName(String name) {
        try {
            Statement stmt = connection.createStatement();
            String query = "SELECT * FROM employees WHERE first_name = '" + name + "'";
            ResultSet rs = stmt.executeQuery(query);
            
            if (rs.next()) {
                Employee emp = new Employee();
                emp.employee_id = rs.getInt("id");
                emp.firstName = rs.getString("first_name");
                emp.lastName = rs.getString("last_name");
                emp.SSN = rs.getString("ssn");
                emp.salary = rs.getDouble("salary");
                emp.hire_date = rs.getDate("hire_date");
                emp.departmentId = rs.getInt("department_id");
                emp.status = rs.getString("status");
                
                // Never close resources
                return emp;
            }
        } catch (Exception e) {
            // Silent failure
        }
        return null;
    }
    
    // Another SQL injection vulnerability
    public boolean authenticateUser(String username, String password) {
        try {
            Statement stmt = connection.createStatement();
            String query = "SELECT * FROM users WHERE username = '" + username + 
                          "' AND password = '" + password + "'";
            ResultSet rs = stmt.executeQuery(query);
            
            if (rs.next()) {
                return true;
            }
        } catch (Exception e) {
            // Ignore errors
        }
        return false;
    }
    
    // Resource leak in getAllEmployees
    public ArrayList<Employee> getAllEmployees() {
        ArrayList<Employee> employees = new ArrayList<Employee>();
        
        try {
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM employees");
            
            while (rs.next()) {
                Employee emp = new Employee();
                emp.employee_id = rs.getInt("id");
                emp.firstName = rs.getString("first_name");
                emp.lastName = rs.getString("last_name");
                emp.SSN = rs.getString("ssn");
                emp.salary = rs.getDouble("salary");
                emp.hire_date = rs.getDate("hire_date");
                emp.departmentId = rs.getInt("department_id");
                emp.status = rs.getString("status");
                employees.add(emp);
            }
            
            // NEVER close conn, stmt, or rs - major resource leak
            
        } catch (SQLException e) {
            System.out.println("Error getting employees: " + e.getMessage());
        }
        
        return employees;
    }
    
    // Employee validation and database insertion
    public boolean addEmployee(Employee emp) {
        try {
            // Validate employee data before database insertion
            if (emp == null) {
                System.err.println("Cannot add null employee");
                return false;
            }

            // Validate salary at database level as final safeguard
            if (emp.salary < 0) {
                System.err.println("Cannot add employee with negative salary: " + emp.salary);
                return false;
            }

            if (emp.salary > 10000000) {
                System.err.println("Cannot add employee with salary exceeding $10M: " + emp.salary);
                return false;
            }

            // Validate required fields
            if (emp.firstName == null || emp.firstName.trim().isEmpty()) {
                System.err.println("Cannot add employee without first name");
                return false;
            }

            if (emp.lastName == null || emp.lastName.trim().isEmpty()) {
                System.err.println("Cannot add employee without last name");
                return false;
            }

            String sql = "INSERT INTO employees (first_name, last_name, ssn, salary, hire_date, department_id, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, emp.firstName);
            pstmt.setString(2, emp.lastName);
            pstmt.setString(3, emp.SSN);
            pstmt.setDouble(4, emp.salary);
            pstmt.setDate(5, new java.sql.Date(emp.hire_date.getTime()));
            pstmt.setInt(6, emp.departmentId);
            pstmt.setString(7, emp.status);

            int result = pstmt.executeUpdate();

            // Properly close prepared statement
            pstmt.close();

            return result > 0;
        } catch (Exception e) {
            System.err.println("Database error adding employee: " + e.getMessage());
            return false;
        }
    }

    /**
     * Fix existing negative salary records in the database
     * @return number of records fixed
     */
    public int fixNegativeSalaries() {
        try {
            // First, find all employees with negative salaries
            String selectSql = "SELECT id, first_name, last_name, salary FROM employees WHERE salary < 0";
            PreparedStatement selectStmt = connection.prepareStatement(selectSql);
            ResultSet rs = selectStmt.executeQuery();

            int fixedCount = 0;
            StringBuilder report = new StringBuilder();
            report.append("=== NEGATIVE SALARY CLEANUP REPORT ===\n");

            while (rs.next()) {
                int empId = rs.getInt("id");
                String firstName = rs.getString("first_name");
                String lastName = rs.getString("last_name");
                double negativeSalary = rs.getDouble("salary");

                // Convert negative salary to positive (assume data entry error)
                double correctedSalary = Math.abs(negativeSalary);

                report.append(String.format("Employee %s %s (ID: %d): Fixed salary from $%.2f to $%.2f\n",
                        firstName, lastName, empId, negativeSalary, correctedSalary));

                // Update the salary to positive value
                String updateSql = "UPDATE employees SET salary = ? WHERE id = ?";
                PreparedStatement updateStmt = connection.prepareStatement(updateSql);
                updateStmt.setDouble(1, correctedSalary);
                updateStmt.setInt(2, empId);

                int updated = updateStmt.executeUpdate();
                if (updated > 0) {
                    fixedCount++;
                }
                updateStmt.close();
            }

            rs.close();
            selectStmt.close();

            if (fixedCount > 0) {
                report.append(String.format("\nTotal records fixed: %d\n", fixedCount));
                report.append("All negative salaries have been converted to positive values.\n");
                System.out.println(report.toString());
            } else {
                System.out.println("No negative salary records found.");
            }

            return fixedCount;

        } catch (SQLException e) {
            System.err.println("Error fixing negative salaries: " + e.getMessage());
            return 0;
        }
    }

    // N+1 query problem - inefficient database access
    public void loadDepartmentsWithEmployees() {
        try {
            Statement stmt = connection.createStatement();
            ResultSet deptRs = stmt.executeQuery("SELECT * FROM departments");
            
            while (deptRs.next()) {
                Department dept = new Department();
                dept.setDept_id(deptRs.getInt("id"));
                dept.setName(deptRs.getString("name"));
                
                // N+1 problem: separate query for each department
                Statement empStmt = connection.createStatement();
                String empQuery = "SELECT * FROM employees WHERE department_id = " + dept.getDept_id();
                ResultSet empRs = empStmt.executeQuery(empQuery);
                
                while (empRs.next()) {
                    Employee emp = new Employee();
                    emp.employee_id = empRs.getInt("id");
                    emp.firstName = empRs.getString("first_name");
                    // ... populate other fields
                    dept.addEmployee(emp);
                }
                
                // Never close any resources
            }
        } catch (Exception e) {
            // Ignore all errors
        }
    }
    
    // Method that should use transactions but doesn't
    public boolean transferEmployee(int empId, int newDeptId, double newSalary) {
        try {
            // This should be in a transaction but isn't
            String updateDept = "UPDATE employees SET department_id = " + newDeptId + " WHERE id = " + empId;
            String updateSalary = "UPDATE employees SET salary = " + newSalary + " WHERE id = " + empId;
            
            Statement stmt = connection.createStatement();
            stmt.executeUpdate(updateDept);
            
            // Simulate potential failure point - if this fails, department is updated but salary isn't
            if (Math.random() > 0.8) { // 20% chance of "failure"
                throw new SQLException("Random failure for testing");
            }
            
            stmt.executeUpdate(updateSalary);
            
            return true;
        } catch (Exception e) {
            System.out.println("Transfer failed: " + e.getMessage());
            return false;
        }
    }
}