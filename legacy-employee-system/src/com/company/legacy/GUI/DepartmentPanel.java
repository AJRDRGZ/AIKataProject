/**
 * Department Panel - Shows department information
 * Copyright (c) 2009 LegacyCorp Inc.
 * 
 * Very slow department loading with N+1 query problems
 * 
 * @author Bob Johnson
 */
package com.company.legacy.GUI;

import com.company.legacy.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;

public class DepartmentPanel extends JPanel {
    
    private EmployeeManager empManager;
    private JTable departmentTable;
    private DefaultTableModel tableModel;
    private JTextArea summaryArea;
    private JLabel statusLabel;
    
    public DepartmentPanel(EmployeeManager empManager) {
        this.empManager = empManager;
        initializeComponents();
        layoutComponents();
        
        // Don't load data immediately - wait for user to interact
        statusLabel.setText("Click 'Refresh Departments' to load data");
        summaryArea.setText("Department data not loaded yet. Click 'Refresh Departments' button to load (this will take several minutes)...");
    }
    
    private void initializeComponents() {
        // Create table with column headers
        String[] columnNames = {"ID", "Name", "Description", "Employee Count", "Total Payroll", "Avg Salary"};
        tableModel = new DefaultTableModel(columnNames, 0);
        departmentTable = new JTable(tableModel);
        
        departmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        departmentTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        
        summaryArea = new JTextArea(8, 40);
        summaryArea.setEditable(false);
        summaryArea.setBackground(Color.LIGHT_GRAY);
        summaryArea.setText("Department summary will appear here...");
        
        statusLabel = new JLabel("Loading departments...");
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Create top panel with refresh button
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh Departments");
        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Refresh on UI thread - blocks interface
                loadDepartmentData();
            }
        });
        topPanel.add(refreshButton);
        topPanel.add(statusLabel);
        
        // Create table scroll pane
        JScrollPane tableScroll = new JScrollPane(departmentTable);
        tableScroll.setPreferredSize(new Dimension(600, 250));
        
        // Create summary scroll pane
        JScrollPane summaryScroll = new JScrollPane(summaryArea);
        summaryScroll.setPreferredSize(new Dimension(600, 150));
        summaryScroll.setBorder(BorderFactory.createTitledBorder("Department Summary"));
        
        add(topPanel, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
        add(summaryScroll, BorderLayout.SOUTH);
    }
    
    // Extremely slow department loading with N+1 query problem
    public void loadDepartmentData() {
        statusLabel.setText("Loading departments...");
        tableModel.setRowCount(0);
        summaryArea.setText("Loading department summary...\n");
        
        try {
            // Simulate initial loading delay
            Thread.sleep(5000); // 5 second delay just to start
            
            Connection conn = DriverManager.getConnection("jdbc:h2:./data/employees", "sa", "");
            Statement stmt = conn.createStatement();
            
            // Get all departments
            ResultSet deptRs = stmt.executeQuery("SELECT * FROM departments ORDER BY name");
            
            int totalDepartments = 0;
            double grandTotalPayroll = 0;
            
            while (deptRs.next()) {
                totalDepartments++;
                int deptId = deptRs.getInt("id");
                String deptName = deptRs.getString("name");
                String description = deptRs.getString("description");
                
                statusLabel.setText("Processing department: " + deptName);
                summaryArea.append("Processing " + deptName + "...\n");
                
                // N+1 Query Problem: Separate query for each department
                // This is extremely inefficient and blocks the UI
                
                // Query 1: Count employees (slow)
                Thread.sleep(2000); // Simulate slow network/database
                Statement empCountStmt = conn.createStatement();
                ResultSet countRs = empCountStmt.executeQuery(
                    "SELECT COUNT(*) FROM employees WHERE department_id = " + deptId + " AND status = 'ACTIVE'");
                countRs.next();
                int employeeCount = countRs.getInt(1);
                
                // Query 2: Sum salaries (slow)  
                Thread.sleep(2000); // More delays
                Statement salaryStmt = conn.createStatement();
                ResultSet salaryRs = salaryStmt.executeQuery(
                    "SELECT SUM(salary), AVG(salary) FROM employees WHERE department_id = " + deptId + " AND status = 'ACTIVE'");
                salaryRs.next();
                double totalPayroll = salaryRs.getDouble(1);
                double avgSalary = salaryRs.getDouble(2);
                
                // Query 3: Get individual employee details (very slow)
                Thread.sleep(3000); // Even more delays
                Statement empStmt = conn.createStatement();
                ResultSet empRs = empStmt.executeQuery(
                    "SELECT first_name, last_name, salary FROM employees WHERE department_id = " + deptId + " AND status = 'ACTIVE'");
                
                // Process each employee individually - more N+1 problems
                StringBuilder employeeDetails = new StringBuilder();
                while (empRs.next()) {
                    Thread.sleep(500); // Delay per employee
                    employeeDetails.append(empRs.getString("first_name") + " " + 
                                         empRs.getString("last_name") + " ($" + 
                                         String.format("%.0f", empRs.getDouble("salary")) + "), ");
                }
                
                // Add row to table
                Object[] row = {
                    deptId,
                    deptName,
                    description,
                    employeeCount,
                    "$" + String.format("%.2f", totalPayroll),
                    "$" + String.format("%.2f", avgSalary)
                };
                tableModel.addRow(row);
                
                // Update summary with detailed info
                summaryArea.append("Department: " + deptName + "\n");
                summaryArea.append("  Employees: " + employeeCount + "\n");
                summaryArea.append("  Total Payroll: $" + String.format("%.2f", totalPayroll) + "\n");
                summaryArea.append("  Average Salary: $" + String.format("%.2f", avgSalary) + "\n");
                if (employeeDetails.length() > 0) {
                    summaryArea.append("  Staff: " + employeeDetails.toString() + "\n");
                }
                summaryArea.append("\n");
                
                grandTotalPayroll += totalPayroll;
                
                // Force UI update to show "progress" (still blocks)
                repaint();
                
                // Additional artificial delays to simulate "complex calculations"
                Thread.sleep(1000 + (long)(Math.random() * 2000)); // 1-3 seconds per department
                
                // Never close any of the statements or result sets - resource leaks
            }
            
            // Final summary
            summaryArea.append("=== SUMMARY ===\n");
            summaryArea.append("Total Departments: " + totalDepartments + "\n");
            summaryArea.append("Grand Total Payroll: $" + String.format("%.2f", grandTotalPayroll) + "\n");
            
            statusLabel.setText("Departments loaded (" + totalDepartments + " departments)");
            
            // Never close main connection - resource leak
            
        } catch (Exception e) {
            statusLabel.setText("Error loading departments: " + e.getMessage());
            summaryArea.append("ERROR: " + e.getMessage() + "\n");
            e.printStackTrace();
        }
    }
    
    public void refreshDepartments() {
        loadDepartmentData();
    }
}