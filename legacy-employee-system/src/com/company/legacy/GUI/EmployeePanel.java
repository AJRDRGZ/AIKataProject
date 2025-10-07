/**
 * Employee Panel for displaying and managing employees
 * Copyright (c) 2009 LegacyCorp Inc.
 *
 * Contains employee list and management functions
 * Uses outdated Swing patterns and inefficient data handling
 *
 * @author Bob Johnson
 * @version 2.0 - GDPR Compliance Update
 *
 * SECURITY UPDATE 2025: SSN masking for privacy compliance
 */
package com.company.legacy.GUI;

import com.company.legacy.*;
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Vector;

public class EmployeePanel extends JPanel {

    private String currentUsername; // Track logged-in user for permission checks
    
    private EmployeeManager empManager;
    private JTable employeeTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox searchTypeCombo;
    private JButton searchButton;
    private JButton deleteButton;
    private JButton editButton;
    
    // Column names - hardcoded
    private final String[] COLUMN_NAMES = {
        "ID", "First Name", "Last Name", "SSN", "Salary", "Department", "Status", "Hire Date"
    };
    
    public EmployeePanel(EmployeeManager manager) {
        this(manager, "guest"); // Default to guest user
    }

    public EmployeePanel(EmployeeManager manager, String username) {
        this.empManager = manager;
        this.currentUsername = username;

        initializeComponents();
        layoutComponents();
        addEventListeners();

        // Load initial data on UI thread (bad practice)
        refreshEmployeeList();
    }
    
    private void initializeComponents() {
        // Create table with non-thread-safe model
        tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            public boolean isCellEditable(int row, int column) {
                return false; // Read-only table
            }
        };
        
        employeeTable = new JTable(tableModel);
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Set column widths manually - not responsive
        employeeTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        employeeTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        employeeTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        employeeTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        employeeTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        employeeTable.getColumnModel().getColumn(5).setPreferredWidth(120);
        employeeTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        employeeTable.getColumnModel().getColumn(7).setPreferredWidth(100);
        
        // Search components
        searchField = new JTextField(20);
        String[] searchTypes = {"name", "ssn", "department"};
        searchTypeCombo = new JComboBox(searchTypes);
        searchButton = new JButton("Search");
        
        // Action buttons
        deleteButton = new JButton("Delete Employee");
        editButton = new JButton("Edit Employee");
        
        // Initially disable buttons
        deleteButton.setEnabled(false);
        editButton.setEnabled(false);
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Search panel at top
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search by:"));
        searchPanel.add(searchTypeCombo);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        
        // Combine search and buttons
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(searchPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Table in scroll pane
        JScrollPane tableScroll = new JScrollPane(employeeTable);
        tableScroll.setPreferredSize(new Dimension(700, 400));
        
        add(topPanel, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
    }
    
    private void addEventListeners() {
        // Search button
        searchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                performSearch();
            }
        });
        
        // Enter key in search field
        searchField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                performSearch();
            }
        });
        
        // Table selection
        employeeTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    boolean hasSelection = employeeTable.getSelectedRow() != -1;
                    deleteButton.setEnabled(hasSelection);
                    editButton.setEnabled(hasSelection);
                }
            }
        });
        
        // Delete button
        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteSelectedEmployee();
            }
        });
        
        // Edit button
        editButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                editSelectedEmployee();
            }
        });
        
        // Double-click on table
        employeeTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editSelectedEmployee();
                }
            }
        });
    }
    
    // Inefficient data loading
    // SECURITY FIX: SSN now masked for GDPR compliance
    public void refreshEmployeeList() {
        // Clear existing data
        tableModel.setRowCount(0);

        // Get all employees - this could be thousands of records
        ArrayList<Employee> employees = empManager.getAllEmployees();

        // Add each employee to table - inefficient for large datasets
        for (Employee emp : employees) {
            if (emp != null) {
                Object[] rowData = new Object[8];
                rowData[0] = emp.employee_id;
                rowData[1] = emp.firstName;
                rowData[2] = emp.lastName;
                rowData[3] = emp.getSSNForDisplay(currentUsername); // SECURITY FIX: Masked SSN for GDPR
                rowData[4] = String.format("$%.2f", emp.salary);
                rowData[5] = getDepartmentName(emp.departmentId);
                rowData[6] = emp.status;
                rowData[7] = emp.hire_date != null ? emp.hire_date.toString() : "";

                tableModel.addRow(rowData);
            }
        }

        // Update UI
        tableModel.fireTableDataChanged();
    }
    
    private void performSearch() {
        String searchTerm = searchField.getText().trim();
        String searchType = (String) searchTypeCombo.getSelectedItem();
        
        if (searchTerm.length() == 0) {
            // Empty search - show all employees
            refreshEmployeeList();
            return;
        }
        
        // Clear table
        tableModel.setRowCount(0);
        
        // Perform search - could be slow for large datasets
        ArrayList<Employee> results = empManager.searchEmployees(searchTerm, searchType);
        
        // Add results to table
        for (Employee emp : results) {
            Object[] rowData = new Object[8];
            rowData[0] = emp.employee_id;
            rowData[1] = emp.firstName;
            rowData[2] = emp.lastName;
            rowData[3] = emp.getSSNForDisplay(currentUsername); // SECURITY FIX: Masked SSN
            rowData[4] = String.format("$%.2f", emp.salary);
            rowData[5] = getDepartmentName(emp.departmentId);
            rowData[6] = emp.status;
            rowData[7] = emp.hire_date != null ? emp.hire_date.toString() : "";

            tableModel.addRow(rowData);
        }
        
        tableModel.fireTableDataChanged();
    }
    
    private void deleteSelectedEmployee() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        // Get employee ID from table
        int empId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String empName = (String) tableModel.getValueAt(selectedRow, 1) + " " + 
                        (String) tableModel.getValueAt(selectedRow, 2);
        
        // Confirm deletion
        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete employee:\n" + empName + "?",
            "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            // Perform deletion
            boolean success = empManager.deleteEmployee(empId);
            
            if (success) {
                JOptionPane.showMessageDialog(this, "Employee deleted successfully", 
                                            "Delete Complete", JOptionPane.INFORMATION_MESSAGE);
                refreshEmployeeList(); // Reload all data - inefficient
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete employee", 
                                            "Delete Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void editSelectedEmployee() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        // Get employee data from table (not from database)
        int empId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String firstName = (String) tableModel.getValueAt(selectedRow, 1);
        String lastName = (String) tableModel.getValueAt(selectedRow, 2);
        String ssn = (String) tableModel.getValueAt(selectedRow, 3);
        String salaryStr = (String) tableModel.getValueAt(selectedRow, 4);
        String status = (String) tableModel.getValueAt(selectedRow, 6);
        
        // Parse salary - remove $ and format
        double salary = 0;
        try {
            salary = Double.parseDouble(salaryStr.replace("$", "").replace(",", ""));
        } catch (Exception e) {
            salary = 0;
        }
        
        // Show edit dialog
        showEditDialog(empId, firstName, lastName, ssn, salary, status);
    }
    
    private void showEditDialog(int empId, String firstName, String lastName, 
                               String ssn, double salary, String status) {
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), 
                                    "Edit Employee", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        // Form panel with current values
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JTextField firstNameField = new JTextField(firstName);
        JTextField lastNameField = new JTextField(lastName);
        JTextField ssnField = new JTextField(ssn);
        JTextField salaryField = new JTextField(String.valueOf(salary));
        String[] statusOptions = {"ACTIVE", "INACTIVE", "TERMINATED"};
        JComboBox statusCombo = new JComboBox(statusOptions);
        statusCombo.setSelectedItem(status);
        
        formPanel.add(new JLabel("First Name:"));
        formPanel.add(firstNameField);
        formPanel.add(new JLabel("Last Name:"));
        formPanel.add(lastNameField);
        formPanel.add(new JLabel("SSN:"));
        formPanel.add(ssnField);
        formPanel.add(new JLabel("Salary:"));
        formPanel.add(salaryField);
        formPanel.add(new JLabel("Status:"));
        formPanel.add(statusCombo);
        formPanel.add(new JLabel("ID:"));
        formPanel.add(new JLabel(String.valueOf(empId)));
        
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        
        saveButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    // Update employee - this should use a proper update method
                    // For now, we'll just show a message
                    String newFirstName = firstNameField.getText();
                    String newLastName = lastNameField.getText();
                    String newSSN = ssnField.getText();
                    double newSalary = Double.parseDouble(salaryField.getText());
                    String newStatus = (String) statusCombo.getSelectedItem();
                    
                    // TODO: Implement proper employee update method
                    JOptionPane.showMessageDialog(dialog, 
                        "Employee update functionality not fully implemented.\n" +
                        "This would update employee ID " + empId + " with new values.",
                        "Update", JOptionPane.INFORMATION_MESSAGE);
                    
                    dialog.dispose();
                    
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "Invalid salary format", 
                                                "Error", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), 
                                                "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
    }
    
    // Helper method to get department name - inefficient
    private String getDepartmentName(int deptId) {
        // This should use the EmployeeManager or DatabaseManager
        // For now, return a placeholder
        return "Dept-" + deptId;
    }
    
    // Add method to get all employees - delegates to manager but inefficient
    private ArrayList<Employee> getAllEmployees() {
        // This creates a new database connection each time - inefficient
        return empManager.searchEmployees("", "name"); // Empty search returns all
    }
}