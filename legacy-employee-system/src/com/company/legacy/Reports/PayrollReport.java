/**
 * Payroll Report Generator
 * Copyright (c) 2009 LegacyCorp Inc.
 *
 * Generates various payroll reports for management
 * WARNING: Blocks UI thread and has performance issues
 *
 * @author Mike Chen (confused about requirements)
 * @version 2.0 - GDPR Compliance Update
 * @deprecated Needs major refactoring for better performance
 *
 * SECURITY UPDATE 2025: SSN masking for GDPR/privacy compliance
 */
package com.company.legacy.Reports;

import com.company.legacy.*;
import com.company.legacy.Utils.*;
import com.company.legacy.EmployeeManager;
import com.company.legacy.Employee;
import com.company.legacy.Security.DataMasking;
import java.util.*;
import java.text.*;
import java.io.*;

public class PayrollReport {
    
    private EmployeeManager empManager;
    private Calculator calculator;
    
    // Hardcoded report settings
    private final String REPORT_TITLE = "Employee Management System Payroll Report";
    private final String COMPANY_NAME = "LegacyCorp Inc.";
    private final String REPORT_VERSION = "1.0";
    
    // Date formatters - not thread-safe
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");
    private SimpleDateFormat timestampFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private DecimalFormat currencyFormat = new DecimalFormat("$#,##0.00");
    
    public PayrollReport(EmployeeManager manager) {
        this.empManager = manager;
        this.calculator = Calculator.getInstance();
    }
    
    /**
     * Progress callback interface for report generation
     */
    public interface ProgressCallback {
        void updateProgress(String message, int progress, int total);
    }

    private ProgressCallback progressCallback;

    public void setProgressCallback(ProgressCallback callback) {
        this.progressCallback = callback;
    }

    /**
     * Generate complete payroll report with progress tracking
     */
    public boolean generateCompleteReport(String outputPath) {
        try {
            File reportFile = new File(outputPath);
            PrintWriter writer = new PrintWriter(reportFile);
            
            // Write report header
            writeReportHeader(writer);
            
            // Get all employees - potentially thousands
            ArrayList<Employee> employees = empManager.getAllEmployees();

            if (progressCallback != null) {
                progressCallback.updateProgress("Loaded " + employees.size() + " employees", 0, employees.size());
            }

            writer.println("EMPLOYEE PAYROLL DETAILS");
            writer.print("=");
            for (int i = 0; i < 80; i++) writer.print("=");
            writer.println();
            writer.println();

            double totalPayroll = 0;
            double totalTax = 0;
            int activeEmployees = 0;
            int processedCount = 0;

            // Process each employee with progress tracking
            for (Employee emp : employees) {
                if (emp != null && "ACTIVE".equals(emp.status)) {
                    // Report progress every 10 employees
                    if (processedCount % 10 == 0 && progressCallback != null) {
                        progressCallback.updateProgress("Processing employee: " + emp.getFullName(),
                                                      processedCount, employees.size());
                    }

                    // Generate employee payroll details
                    PayrollDetail detail = calculateEmployeePayroll(emp);
                    writeEmployeeDetail(writer, emp, detail);

                    totalPayroll += detail.netPay;
                    totalTax += detail.totalTax;
                    activeEmployees++;
                }
                processedCount++;
            }

            if (progressCallback != null) {
                progressCallback.updateProgress("Finalizing report...", employees.size(), employees.size());
            }
            
            // Write summary
            writeReportSummary(writer, totalPayroll, totalTax, activeEmployees);
            
            writer.close();
            
            // Log report generation
            System.out.println("Report generated: " + outputPath);
            return true;
            
        } catch (Exception e) {
            System.out.println("Report generation failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Calculate payroll for individual employee
     * BUG: Multiple calculation errors
     * BUG: Hardcoded tax rates
     */
    private PayrollDetail calculateEmployeePayroll(Employee emp) {
        PayrollDetail detail = new PayrollDetail();
        
        detail.employeeId = emp.employee_id;
        detail.employeeName = emp.getFullName();
        detail.grossSalary = emp.salary / 12; // Monthly salary
        
        // Calculate taxes - using outdated rates
        detail.federalTax = detail.grossSalary * 0.25;
        detail.stateTax = detail.grossSalary * 0.08;
        detail.socialSecurity = detail.grossSalary * 0.062;
        detail.medicare = detail.grossSalary * 0.0145;
        
        // Calculate bonus if applicable
        int yearsEmployed = calculator.calculateYearsEmployed(emp.hire_date);
        int performanceRating = getPerformanceRating(emp.employee_id); // Hardcoded method
        detail.bonus = calculator.calculateBonus(emp.salary, performanceRating, yearsEmployed);
        
        // Health insurance - hardcoded premium
        detail.healthInsurance = 250.0; // Flat rate for everyone
        
        // 401k contribution - assume 5%
        detail.retirement401k = detail.grossSalary * 0.05;
        
        // Calculate totals
        detail.totalTax = detail.federalTax + detail.stateTax + 
                         detail.socialSecurity + detail.medicare;
        detail.totalDeductions = detail.totalTax + detail.healthInsurance + detail.retirement401k;
        detail.netPay = detail.grossSalary + detail.bonus - detail.totalDeductions;
        
        return detail;
    }
    
    /**
     * Hardcoded performance rating - should come from database
     */
    private int getPerformanceRating(int employeeId) {
        // Return random rating between 2-5
        return 2 + (employeeId % 4);
    }
    
    /**
     * Write report header
     */
    private void writeReportHeader(PrintWriter writer) {
        writer.println(REPORT_TITLE);
        writer.println(COMPANY_NAME);
        writer.println("Generated: " + timestampFormat.format(new Date()));
        writer.println("Version: " + REPORT_VERSION);
        writer.println();
        writer.print("=");
        for (int i = 0; i < 80; i++) writer.print("=");
        writer.println();
        writer.println();
    }
    
    /**
     * Write individual employee details
     * SECURITY FIX: SSN now masked for GDPR/privacy compliance
     */
    private void writeEmployeeDetail(PrintWriter writer, Employee emp, PayrollDetail detail) {
        writer.println("Employee: " + detail.employeeName + " (ID: " + detail.employeeId + ")");
        writer.println("Department: " + getDepartmentName(emp.departmentId));
        writer.println("Hire Date: " + dateFormat.format(emp.hire_date));
        writer.println("SSN: " + emp.getMaskedSSN()); // SECURITY FIX: Masked SSN for GDPR compliance
        writer.println();
        
        writer.println("GROSS SALARY:      " + currencyFormat.format(detail.grossSalary));
        writer.println("BONUS:             " + currencyFormat.format(detail.bonus));
        writer.println();
        
        writer.println("TAXES:");
        writer.println("  Federal Tax:     " + currencyFormat.format(detail.federalTax));
        writer.println("  State Tax:       " + currencyFormat.format(detail.stateTax));
        writer.println("  Social Security: " + currencyFormat.format(detail.socialSecurity));
        writer.println("  Medicare:        " + currencyFormat.format(detail.medicare));
        writer.println("  Total Tax:       " + currencyFormat.format(detail.totalTax));
        writer.println();
        
        writer.println("DEDUCTIONS:");
        writer.println("  Health Insurance:" + currencyFormat.format(detail.healthInsurance));
        writer.println("  401k Contribution:" + currencyFormat.format(detail.retirement401k));
        writer.println("  Total Deductions: " + currencyFormat.format(detail.totalDeductions));
        writer.println();
        
        writer.println("NET PAY:           " + currencyFormat.format(detail.netPay));
        writer.println();
        writer.print("-");
        for (int i = 0; i < 80; i++) writer.print("-");
        writer.println();
        writer.println();
    }
    
    /**
     * Write report summary
     */
    private void writeReportSummary(PrintWriter writer, double totalPayroll, 
                                   double totalTax, int activeEmployees) {
        writer.println("PAYROLL SUMMARY");
        writer.print("=");
        for (int i = 0; i < 40; i++) writer.print("=");
        writer.println();
        writer.println();
        
        writer.println("Total Active Employees: " + activeEmployees);
        writer.println("Total Monthly Payroll:  " + currencyFormat.format(totalPayroll));
        writer.println("Total Monthly Tax:      " + currencyFormat.format(totalTax));
        writer.println("Average Salary:         " + currencyFormat.format(totalPayroll / activeEmployees));
        writer.println();
        
        writer.println("Report completed at: " + timestampFormat.format(new Date()));
        writer.println();
        writer.println("Generated by Employee Management System v" + REPORT_VERSION);
        writer.println("Copyright (c) 2009 " + COMPANY_NAME);
    }
    
    /**
     * Generate department summary report
     * BUG: N+1 query problem
     * BUG: Inefficient department lookups
     */
    public boolean generateDepartmentSummary(String outputPath) {
        try {
            PrintWriter writer = new PrintWriter(outputPath);
            
            writeReportHeader(writer);
            
            writer.println("DEPARTMENT PAYROLL SUMMARY");
            writer.print("=");
            for (int i = 0; i < 50; i++) writer.print("=");
            writer.println();
            writer.println();
            
            // Get all departments - inefficient query pattern
            Hashtable<Integer, String> departments = getAllDepartments();
            
            for (Integer deptId : departments.keySet()) {
                String deptName = departments.get(deptId);
                
                // Get employees for each department - N+1 query problem
                ArrayList<Employee> deptEmployees = getEmployeesByDepartment(deptId);
                
                double deptPayroll = 0;
                int deptEmployeeCount = 0;
                
                for (Employee emp : deptEmployees) {
                    if ("ACTIVE".equals(emp.status)) {
                        deptPayroll += emp.calculateMonthlySalary();
                        deptEmployeeCount++;
                    }
                }
                
                // Write department summary
                writer.println("Department: " + deptName);
                writer.println("Employees: " + deptEmployeeCount);
                writer.println("Total Payroll: " + currencyFormat.format(deptPayroll));
                writer.println("Average Salary: " + 
                              currencyFormat.format(deptEmployeeCount > 0 ? deptPayroll / deptEmployeeCount : 0));
                writer.println();
            }
            
            writer.close();
            return true;
            
        } catch (Exception e) {
            System.out.println("Department summary failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get all departments - inefficient implementation
     */
    private Hashtable<Integer, String> getAllDepartments() {
        Hashtable<Integer, String> departments = new Hashtable<Integer, String>();
        
        // Hardcoded departments - should come from database
        departments.put(1, "Engineering");
        departments.put(2, "Marketing");
        departments.put(3, "HR");
        departments.put(4, "Sales");
        departments.put(5, "Finance");
        departments.put(6, "General");
        
        return departments;
    }
    
    /**
     * Get employees by department - inefficient query
     */
    private ArrayList<Employee> getEmployeesByDepartment(int deptId) {
        ArrayList<Employee> deptEmployees = new ArrayList<Employee>();
        ArrayList<Employee> allEmployees = empManager.getAllEmployees();
        
        // Linear search through all employees - very inefficient
        for (Employee emp : allEmployees) {
            if (emp != null && emp.departmentId == deptId) {
                deptEmployees.add(emp);
            }
        }
        
        return deptEmployees;
    }
    
    /**
     * Get department name - should be cached
     */
    private String getDepartmentName(int deptId) {
        Hashtable<Integer, String> departments = getAllDepartments();
        return departments.getOrDefault(deptId, "Unknown Department");
    }
    
    /**
     * Generate simple text report (for export)
     * BUG: No proper formatting
     * BUG: Fixed-width issues
     */
    public String generateTextReport() {
        StringBuilder report = new StringBuilder();
        
        report.append("EMPLOYEE PAYROLL REPORT\n");
        report.append("Generated: ").append(new Date()).append("\n\n");
        
        // Table header
        report.append(String.format("%-20s %-15s %-15s %-12s %-12s\n", 
                     "Name", "Department", "Gross Salary", "Tax", "Net Pay"));
        for (int i = 0; i < 80; i++) report.append("-");
        report.append("\n");
        
        ArrayList<Employee> employees = empManager.getAllEmployees();
        
        for (Employee emp : employees) {
            if (emp != null && "ACTIVE".equals(emp.status)) {
                PayrollDetail detail = calculateEmployeePayroll(emp);
                
                // Fixed-width formatting - will break with long names
                report.append(String.format("%-20s %-15s %-15s %-12s %-12s\n",
                             emp.getFullName().length() > 20 ? 
                             emp.getFullName().substring(0, 17) + "..." : emp.getFullName(),
                             getDepartmentName(emp.departmentId),
                             currencyFormat.format(detail.grossSalary),
                             currencyFormat.format(detail.totalTax),
                             currencyFormat.format(detail.netPay)));
            }
        }
        
        return report.toString();
    }
    
    /**
     * Inner class for payroll details
     * Should be in separate file but kept here for "convenience"
     */
    private class PayrollDetail {
        public int employeeId;
        public String employeeName;
        public double grossSalary;
        public double bonus;
        public double federalTax;
        public double stateTax;
        public double socialSecurity;
        public double medicare;
        public double totalTax;
        public double healthInsurance;
        public double retirement401k;
        public double totalDeductions;
        public double netPay;
        
        // No proper toString or equals methods
    }
}