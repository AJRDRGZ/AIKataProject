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
                // Load data in background to avoid blocking UI
                loadDepartmentDataAsync();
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
    
    /**
     * Legacy method - now delegates to async loading
     */
    public void loadDepartmentData() {
        loadDepartmentDataAsync();
    }

    /**
     * Async department loading using SwingWorker to avoid blocking UI
     */
    public void loadDepartmentDataAsync() {
        SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() throws Exception {
                publish("Loading departments...");

                // Single efficient query instead of N+1 queries
                loadDepartmentDataEfficiently();

                return null;
            }

            @Override
            protected void process(java.util.List<String> chunks) {
                for (String message : chunks) {
                    statusLabel.setText(message);
                }
            }

            @Override
            protected void done() {
                try {
                    get(); // Check for exceptions
                    statusLabel.setText("Departments loaded successfully");
                } catch (Exception e) {
                    statusLabel.setText("Error loading departments: " + e.getMessage());
                    summaryArea.append("ERROR: " + e.getMessage() + "\n");
                    e.printStackTrace();
                }
            }
        };

        worker.execute();
    }

    /**
     * Efficient department loading with single JOIN query
     */
    private void loadDepartmentDataEfficiently() {
        // Clear existing data on UI thread
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                tableModel.setRowCount(0);
                summaryArea.setText("Loading department summary...\n");
            }
        });

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DriverManager.getConnection("jdbc:h2:./data/employees", "sa", "");

            // Single efficient query using JOIN and GROUP BY
            String sql = "SELECT " +
                        "d.id, d.name, d.description, " +
                        "COUNT(e.employee_id) AS employee_count, " +
                        "COALESCE(SUM(e.salary), 0) AS total_payroll, " +
                        "COALESCE(AVG(e.salary), 0) AS avg_salary " +
                        "FROM departments d " +
                        "LEFT JOIN employees e ON d.id = e.department_id AND e.status = 'ACTIVE' " +
                        "GROUP BY d.id, d.name, d.description " +
                        "ORDER BY d.name";

            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            int totalDepartments = 0;
            double grandTotalPayroll = 0;
            final StringBuilder summaryBuilder = new StringBuilder();

            while (rs.next()) {
                totalDepartments++;
                int deptId = rs.getInt("id");
                String deptName = rs.getString("name");
                String description = rs.getString("description");
                int employeeCount = rs.getInt("employee_count");
                double totalPayroll = rs.getDouble("total_payroll");
                double avgSalary = rs.getDouble("avg_salary");

                // Create table row
                final Object[] row = {
                    deptId,
                    deptName,
                    description,
                    employeeCount,
                    "$" + String.format("%.2f", totalPayroll),
                    "$" + String.format("%.2f", avgSalary)
                };

                // Update UI on EDT
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        tableModel.addRow(row);
                    }
                });

                // Build summary
                summaryBuilder.append("Department: ").append(deptName).append("\n");
                summaryBuilder.append("  Employees: ").append(employeeCount).append("\n");
                summaryBuilder.append("  Total Payroll: $").append(String.format("%.2f", totalPayroll)).append("\n");
                summaryBuilder.append("  Average Salary: $").append(String.format("%.2f", avgSalary)).append("\n\n");

                grandTotalPayroll += totalPayroll;
            }

            // Final summary
            summaryBuilder.append("=== SUMMARY ===\n");
            summaryBuilder.append("Total Departments: ").append(totalDepartments).append("\n");
            summaryBuilder.append("Grand Total Payroll: $").append(String.format("%.2f", grandTotalPayroll)).append("\n");

            // Update summary on EDT
            final String finalSummary = summaryBuilder.toString();
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    summaryArea.setText(finalSummary);
                }
            });

        } catch (SQLException e) {
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        } finally {
            // Properly close resources
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public void refreshDepartments() {
        loadDepartmentDataAsync();
    }
}