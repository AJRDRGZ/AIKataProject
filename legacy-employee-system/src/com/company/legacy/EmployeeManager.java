/**
 * GOD CLASS - Employee Manager
 * Copyright (c) 2009 LegacyCorp Inc.
 * 
 * This class does EVERYTHING related to employee management
 * WARNING: This class has grown to over 1500 lines and needs major refactoring
 * 
 * @author Bob Johnson (no longer with company)
 * @author Sarah Wilson (left 2010)
 * @author Mike Chen (current maintainer but confused)
 * @version 1.0
 * @deprecated Most of this should be split into separate classes
 */
package com.company.legacy;

import java.util.*;
import java.io.*;
import java.text.*;
import java.sql.*;
import javax.swing.*;
import java.awt.*;

public class EmployeeManager {
    
    // Static variables that never get cleaned up - memory leak potential
    public static Vector<Employee> cachedEmployees = new Vector<Employee>();
    public static Hashtable<String, Object> globalCache = new Hashtable<String, Object>();
    public static ArrayList<String> errorLog = new ArrayList<String>();
    
    // Magic numbers everywhere
    private final int MAX_EMPLOYEES = 1000;
    private final double DEFAULT_SALARY = 50000.0;
    private final int PROBATION_PERIOD_DAYS = 90;
    private final double OVERTIME_THRESHOLD = 40.0;
    private final String DEFAULT_DEPARTMENT = "General";
    
    // Hardcoded file paths - will break on different systems
    private final String LOG_FILE_PATH = "C:\\temp\\employee_logs.txt";
    private final String BACKUP_PATH = "C:\\backup\\employees\\";
    private final String REPORTS_PATH = "C:\\reports\\";
    
    private DatabaseManager dbManager;
    private SimpleDateFormat dateFormat; // Not thread-safe
    
    public EmployeeManager() {
        dbManager = DatabaseManager.getInstance();
        dateFormat = new SimpleDateFormat("MM/dd/yyyy"); // US format hardcoded
        
        // Initialize some static data that stays in memory forever
        globalCache.put("initialized", new java.util.Date());
        globalCache.put("version", "1.0");
        
        // Create directories - might fail silently
        try {
            new File(LOG_FILE_PATH).getParentFile().mkdirs();
            new File(BACKUP_PATH).mkdirs();
            new File(REPORTS_PATH).mkdirs();
        } catch (Exception e) {
            // Ignore directory creation failures
        }
    }
    
    // Method with too many parameters and responsibilities
    public boolean addNewEmployee(String firstName, String lastName, String ssn, 
                                 double salary, String department, String startDate,
                                 String address, String phone, String email,
                                 String emergencyContact, String position, 
                                 boolean isManager, int yearsExperience) {
        
        // Deep nesting starts here
        if (firstName != null && lastName != null) {
            if (ssn != null && ssn.length() > 0) {
                if (salary > 0) {
                    if (department != null) {
                        if (startDate != null) {
                            try {
                                // No input validation
                                Employee emp = new Employee();
                                emp.firstName = firstName;
                                emp.lastName = lastName;
                                emp.SSN = ssn;
                                emp.salary = salary;
                                
                                // Parse date without error handling
                                emp.hire_date = dateFormat.parse(startDate);
                                
                                // Find department ID - inefficient way
                                int deptId = findDepartmentIdByName(department);
                                if (deptId == -1) {
                                    // Create new department on the fly - no validation
                                    deptId = createDepartment(department, "Auto-created department", 0);
                                }
                                emp.departmentId = deptId;
                                
                                // Add to database
                                boolean success = dbManager.addEmployee(emp);
                                if (success) {
                                    // Add to cache - potential memory leak
                                    cachedEmployees.add(emp);
                                    
                                    // Log to file - might fail
                                    logEmployeeAction("ADDED", emp);
                                    
                                    // Send email notification - this doesn't actually work
                                    sendEmailNotification("HR", "New employee added: " + emp.getFullName());
                                    
                                    // Update statistics
                                    updateEmployeeStatistics();
                                    
                                    // Backup data
                                    backupEmployeeData();
                                    
                                    return true;
                                } else {
                                    errorLog.add("Failed to add employee to database: " + firstName + " " + lastName);
                                    return false;
                                }
                            } catch (ParseException e) {
                                errorLog.add("Invalid date format: " + startDate);
                                return false;
                            } catch (Exception e) {
                                errorLog.add("Unexpected error: " + e.getMessage());
                                return false;
                            }
                        } else {
                            errorLog.add("Start date is required");
                            return false;
                        }
                    } else {
                        errorLog.add("Department is required");
                        return false;
                    }
                } else {
                    errorLog.add("Salary must be positive");
                    return false;
                }
            } else {
                errorLog.add("SSN is required");
                return false;
            }
        } else {
            errorLog.add("First and last name are required");
            return false;
        }
    }
    
    // Inefficient department lookup
    private int findDepartmentIdByName(String name) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:h2:./data/employees", "sa", "");
            Statement stmt = conn.createStatement();
            
            // SQL injection vulnerability
            String query = "SELECT id FROM departments WHERE name = '" + name + "'";
            ResultSet rs = stmt.executeQuery(query);
            
            if (rs.next()) {
                int id = rs.getInt("id");
                // Never close resources
                return id;
            }
        } catch (Exception e) {
            // Silent failure
        }
        return -1;
    }
    
    // Method that creates department with no validation
    private int createDepartment(String name, String description, int managerId) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:h2:./data/employees", "sa", "");
            String sql = "INSERT INTO departments (name, description, manager_id) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            
            pstmt.setString(1, name);
            pstmt.setString(2, description);
            pstmt.setInt(3, managerId);
            
            pstmt.executeUpdate();
            
            ResultSet keys = pstmt.getGeneratedKeys();
            if (keys.next()) {
                // Don't close anything
                return keys.getInt(1);
            }
        } catch (Exception e) {
            // Ignore errors
        }
        return -1;
    }
    
    // Logging method that might fail silently
    private void logEmployeeAction(String action, Employee emp) {
        try {
            FileWriter writer = new FileWriter(LOG_FILE_PATH, true);
            writer.write(new java.util.Date() + " - " + action + " - " + emp.getFullName() + "\n");
            writer.close(); // At least this one closes the writer
        } catch (Exception e) {
            // Ignore logging failures
        }
    }
    
    // Fake email method that doesn't work
    private void sendEmailNotification(String recipient, String message) {
        // TODO: Implement actual email sending
        System.out.println("EMAIL TO " + recipient + ": " + message);
        
        // Simulate email sending delay
        try {
            Thread.sleep(1000); // Blocking UI thread
        } catch (InterruptedException e) {
            // Ignore
        }
    }
    
    // Inefficient statistics calculation
    private void updateEmployeeStatistics() {
        try {
            Connection conn = DriverManager.getConnection("jdbc:h2:./data/employees", "sa", "");
            Statement stmt = conn.createStatement();
            
            // Multiple separate queries instead of one efficient query
            ResultSet rs1 = stmt.executeQuery("SELECT COUNT(*) FROM employees WHERE status = 'ACTIVE'");
            rs1.next();
            int activeCount = rs1.getInt(1);
            
            ResultSet rs2 = stmt.executeQuery("SELECT AVG(salary) FROM employees WHERE status = 'ACTIVE'");
            rs2.next();
            double avgSalary = rs2.getDouble(1);
            
            ResultSet rs3 = stmt.executeQuery("SELECT MAX(salary) FROM employees WHERE status = 'ACTIVE'");
            rs3.next();
            double maxSalary = rs3.getDouble(1);
            
            // Store in global cache
            globalCache.put("activeEmployees", activeCount);
            globalCache.put("averageSalary", avgSalary);
            globalCache.put("maxSalary", maxSalary);
            globalCache.put("lastUpdated", new java.util.Date());
            
            // Never close connections
            
        } catch (Exception e) {
            // Ignore statistics failures
        }
    }
    
    // Backup method that might corrupt data
    private void backupEmployeeData() {
        try {
            String backupFile = BACKUP_PATH + "employees_" + System.currentTimeMillis() + ".bak";
            FileWriter writer = new FileWriter(backupFile);
            
            // Backup without proper formatting or error handling
            ArrayList<Employee> employees = dbManager.getAllEmployees();
            for (Employee emp : employees) {
                writer.write(emp.toString() + "\n");
            }
            
            writer.close();
            
            // Keep reference to backup file - memory leak
            globalCache.put("lastBackup", backupFile);
            
        } catch (Exception e) {
            // Ignore backup failures
        }
    }
    
    // Search method with multiple issues
    public ArrayList<Employee> searchEmployees(String searchTerm, String searchType) {
        ArrayList<Employee> results = new ArrayList<Employee>();
        
        if (searchTerm == null || searchTerm.trim().length() == 0) {
            return results; // Return empty list for empty search
        }
        
        try {
            Connection conn = DriverManager.getConnection("jdbc:h2:./data/employees", "sa", "");
            Statement stmt = conn.createStatement();
            String query = "";
            
            // Switch without default case
            switch (searchType) {
                case "name":
                    // SQL injection vulnerability
                    query = "SELECT * FROM employees WHERE first_name LIKE '%" + searchTerm + 
                           "%' OR last_name LIKE '%" + searchTerm + "%'";
                    break;
                case "ssn":
                    query = "SELECT * FROM employees WHERE ssn = '" + searchTerm + "'";
                    break;
                case "department":
                    query = "SELECT e.* FROM employees e JOIN departments d ON e.department_id = d.id " +
                           "WHERE d.name = '" + searchTerm + "'";
                    break;
            }
            
            ResultSet rs = stmt.executeQuery(query);
            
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
                
                results.add(emp);
            }
            
            // Never close resources
            
        } catch (Exception e) {
            errorLog.add("Search failed: " + e.getMessage());
        }
        
        return results;
    }
    
    // Salary calculation with potential overflow and poor logic
    public double calculateAnnualSalaryWithBonuses(int employeeId, int performanceRating) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:h2:./data/employees", "sa", "");
            Statement stmt = conn.createStatement();
            
            // SQL injection vulnerability
            String query = "SELECT salary, hire_date FROM employees WHERE id = " + employeeId;
            ResultSet rs = stmt.executeQuery(query);
            
            if (rs.next()) {
                double baseSalary = rs.getDouble("salary");
                java.util.Date hireDate = rs.getDate("hire_date");
                
                // Calculate years with company - potential overflow
                long yearsWithCompany = (new java.util.Date().getTime() - hireDate.getTime()) / (365L * 24L * 60L * 60L * 1000L);
                
                double bonus = 0;
                
                // Nested if statements with magic numbers
                if (performanceRating >= 5) {
                    if (yearsWithCompany >= 5) {
                        bonus = baseSalary * 0.25; // 25% bonus
                    } else if (yearsWithCompany >= 2) {
                        bonus = baseSalary * 0.15; // 15% bonus
                    } else {
                        bonus = baseSalary * 0.10; // 10% bonus
                    }
                } else if (performanceRating >= 3) {
                    if (yearsWithCompany >= 3) {
                        bonus = baseSalary * 0.08;
                    } else {
                        bonus = baseSalary * 0.05;
                    }
                } else if (performanceRating >= 2) {
                    bonus = baseSalary * 0.02;
                }
                
                // Potential integer overflow for very high salaries
                double totalCompensation = baseSalary + bonus;
                
                return totalCompensation;
            }
        } catch (Exception e) {
            errorLog.add("Salary calculation failed: " + e.getMessage());
        }
        
        return 0.0;
    }
    
    // Report generation method that blocks UI thread
    public void generatePayrollReport(String outputPath) {
        try {
            File reportFile = new File(outputPath);
            FileWriter writer = new FileWriter(reportFile);
            
            writer.write("PAYROLL REPORT - " + new java.util.Date() + "\n");
            writer.write("================================\n\n");
            
            // Get all employees - this could be thousands of records
            ArrayList<Employee> employees = dbManager.getAllEmployees();
            
            double totalPayroll = 0;
            
            // Process each employee - very slow operation
            for (Employee emp : employees) {
                if (emp.status.equals("ACTIVE")) {
                    writer.write("Employee: " + emp.getFullName() + "\n");
                    writer.write("ID: " + emp.employee_id + "\n");
                    writer.write("Department: " + getDepartmentName(emp.departmentId) + "\n");
                    
                    double monthlySalary = emp.calculateMonthlySalary();
                    writer.write("Monthly Salary: $" + String.format("%.2f", monthlySalary) + "\n");
                    
                    // Simulate slow processing
                    try {
                        Thread.sleep(100); // This blocks the UI thread
                    } catch (InterruptedException e) {
                        // Ignore
                    }
                    
                    totalPayroll += monthlySalary;
                    writer.write("\n");
                }
            }
            
            writer.write("TOTAL MONTHLY PAYROLL: $" + String.format("%.2f", totalPayroll) + "\n");
            
            writer.close();
            
            // Log successful report generation
            logEmployeeAction("REPORT_GENERATED", null);
            
        } catch (Exception e) {
            errorLog.add("Report generation failed: " + e.getMessage());
        }
    }
    
    // Helper method with resource leak
    private String getDepartmentName(int deptId) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:h2:./data/employees", "sa", "");
            Statement stmt = conn.createStatement();
            
            ResultSet rs = stmt.executeQuery("SELECT name FROM departments WHERE id = " + deptId);
            
            if (rs.next()) {
                String name = rs.getString("name");
                // Never close resources
                return name;
            }
        } catch (Exception e) {
            // Return default on error
        }
        
        return "Unknown Department";
    }
    
    // Method to "delete" employee (but doesn't actually delete)
    public boolean deleteEmployee(int employeeId) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:h2:./data/employees", "sa", "");
            Statement stmt = conn.createStatement();
            
            // Soft delete - just mark as inactive
            String query = "UPDATE employees SET status = 'TERMINATED' WHERE id = " + employeeId;
            int result = stmt.executeUpdate(query);
            
            if (result > 0) {
                // Remove from cache but don't actually clean up references
                for (int i = 0; i < cachedEmployees.size(); i++) {
                    Employee emp = cachedEmployees.get(i);
                    if (emp.employee_id == employeeId) {
                        emp.status = "TERMINATED";
                        // Don't remove from vector - just mark as terminated
                        break;
                    }
                }
                
                logEmployeeAction("TERMINATED", null);
                return true;
            }
            
        } catch (Exception e) {
            errorLog.add("Delete failed: " + e.getMessage());
        }
        
        return false;
    }
    
    // Utility method that doesn't actually do much
    public void doStuff() {
        // Mystery method that Bob wrote - nobody knows what it does
        for (int i = 0; i < 100; i++) {
            globalCache.put("random_" + i, new java.util.Date());
        }
        
        // Clean up some cache entries randomly
        if (Math.random() > 0.5) {
            globalCache.clear();
        }
        
        System.out.println("Stuff has been done."); // Very helpful output
    }
    
    // Method with poor performance and memory usage
    public void refreshAllData() {
        // Clear cache but keep references
        Vector<Employee> oldCache = cachedEmployees;
        cachedEmployees = new Vector<Employee>();
        
        // Reload everything from database
        ArrayList<Employee> allEmployees = dbManager.getAllEmployees();
        
        for (Employee emp : allEmployees) {
            cachedEmployees.add(emp);
        }
        
        // Update statistics
        updateEmployeeStatistics();
        
        // Keep reference to old cache - memory leak
        globalCache.put("previousCache", oldCache);
        globalCache.put("refreshTime", new java.util.Date());
        
        System.out.println("Data refreshed. Cache size: " + cachedEmployees.size());
    }
    
    // Getters for the static collections - bad encapsulation
    public static Vector<Employee> getCachedEmployees() {
        return cachedEmployees;
    }
    
    public static Hashtable<String, Object> getGlobalCache() {
        return globalCache;
    }
    
    public static ArrayList<String> getErrorLog() {
        return errorLog;
    }
    
    // Add missing getAllEmployees method for compatibility
    public ArrayList<Employee> getAllEmployees() {
        return dbManager.getAllEmployees();
    }
    
    // Method to print all cached data - for debugging
    public void dumpCacheToConsole() {
        System.out.println("=== CACHE DUMP ===");
        System.out.println("Employees in cache: " + cachedEmployees.size());
        
        for (Employee emp : cachedEmployees) {
            System.out.println(emp.toString());
        }
        
        System.out.println("\nGlobal cache entries: " + globalCache.size());
        for (String key : globalCache.keySet()) {
            System.out.println(key + " = " + globalCache.get(key));
        }
        
        System.out.println("\nErrors logged: " + errorLog.size());
        for (String error : errorLog) {
            System.out.println("ERROR: " + error);
        }
        
        System.out.println("=== END CACHE DUMP ===");
    }
}

// TODO: Split this class into:
// - EmployeeService
// - DepartmentService  
// - PayrollService
// - ReportService
// - CacheManager
// - DatabaseService
// But Bob said it works fine as-is, so we're keeping it this way for now...