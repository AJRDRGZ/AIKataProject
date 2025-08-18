/**
 * Main Application Window
 * Copyright (c) 2009 LegacyCorp Inc.
 * 
 * Main UI for the Employee Management System
 * Uses Swing with outdated UI patterns
 * 
 * @author Bob Johnson
 */
package com.company.legacy.GUI;

import com.company.legacy.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class MainFrame extends JFrame {
    
    private String currentUser;
    private EmployeeManager empManager;
    
    // UI Components
    private JMenuBar menuBar;
    private JToolBar toolBar;
    private JTabbedPane mainTabbedPane;
    private EmployeePanel employeePanel;
    private JTextArea statusArea;
    
    // Status bar
    private JLabel statusLabel;
    
    public MainFrame(String username) {
        super("Employee Management System v1.0 - User: " + username);
        
        this.currentUser = username;
        this.empManager = new EmployeeManager();
        
        initializeComponents();
        createMenuBar();
        createToolBar();
        layoutComponents();
        addEventListeners();
        
        // Window properties
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        // Show loading message
        updateStatus("Application loaded. Welcome " + username);
        
        // Load initial data on UI thread (blocks UI)
        loadInitialData();
    }
    
    private void initializeComponents() {
        mainTabbedPane = new JTabbedPane();
        employeePanel = new EmployeePanel(empManager);
        statusArea = new JTextArea(5, 50);
        statusArea.setEditable(false);
        statusArea.setBackground(Color.LIGHT_GRAY);
        
        statusLabel = new JLabel("Ready");
    }
    
    private void createMenuBar() {
        menuBar = new JMenuBar();
        
        // File menu
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic('F');
        
        JMenuItem newEmpItem = new JMenuItem("New Employee");
        JMenuItem exportItem = new JMenuItem("Export Data");
        JMenuItem exitItem = new JMenuItem("Exit");
        
        // Add action listeners with poor error handling
        newEmpItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    showAddEmployeeDialog();
                } catch (Exception ex) {
                    // Poor error handling
                    ex.printStackTrace();
                }
            }
        });
        
        exportItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                exportData(); // This will block UI thread
            }
        });
        
        exitItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.exit(0); // Abrupt exit without cleanup
            }
        });
        
        fileMenu.add(newEmpItem);
        fileMenu.add(exportItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        // Tools menu
        JMenu toolsMenu = new JMenu("Tools");
        toolsMenu.setMnemonic('T');
        
        JMenuItem refreshItem = new JMenuItem("Refresh Data");
        JMenuItem debugItem = new JMenuItem("Debug Info");
        JMenuItem stuffItem = new JMenuItem("Do Stuff"); // Mystery menu item
        
        refreshItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Refresh on UI thread - blocks interface
                updateStatus("Refreshing data...");
                empManager.refreshAllData();
                employeePanel.refreshEmployeeList();
                updateStatus("Data refreshed");
            }
        });
        
        debugItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                empManager.dumpCacheToConsole();
                updateStatus("Debug info printed to console");
            }
        });
        
        stuffItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                empManager.doStuff();
                updateStatus("Stuff done");
            }
        });
        
        toolsMenu.add(refreshItem);
        toolsMenu.add(debugItem);
        toolsMenu.addSeparator();
        toolsMenu.add(stuffItem);
        
        // Help menu
        JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic('H');
        
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showAboutDialog();
            }
        });
        
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(toolsMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void createToolBar() {
        toolBar = new JToolBar();
        toolBar.setFloatable(false);
        
        JButton addButton = new JButton("Add Employee");
        JButton refreshButton = new JButton("Refresh");
        JButton reportButton = new JButton("Generate Report");
        
        // Add listeners with poor error handling
        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showAddEmployeeDialog();
            }
        });
        
        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Block UI thread
                updateStatus("Refreshing...");
                empManager.refreshAllData();
                employeePanel.refreshEmployeeList();
                updateStatus("Refreshed");
            }
        });
        
        reportButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                generatePayrollReport(); // Blocks UI thread
            }
        });
        
        toolBar.add(addButton);
        toolBar.add(refreshButton);
        toolBar.add(reportButton);
        
        // Add some spacing
        toolBar.addSeparator();
        
        // Add a label showing current user
        JLabel userLabel = new JLabel("User: " + currentUser);
        toolBar.add(userLabel);
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Add tabs
        mainTabbedPane.addTab("Employees", employeePanel);
        
        // Create a simple department tab (placeholder)
        JPanel deptPanel = new JPanel();
        deptPanel.add(new JLabel("Department management coming soon..."));
        mainTabbedPane.addTab("Departments", deptPanel);
        
        // Add status area
        JScrollPane statusScroll = new JScrollPane(statusArea);
        statusScroll.setPreferredSize(new Dimension(0, 120));
        
        // Status bar at bottom
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createLoweredBevelBorder());
        statusBar.add(statusLabel, BorderLayout.WEST);
        
        add(toolBar, BorderLayout.NORTH);
        add(mainTabbedPane, BorderLayout.CENTER);
        add(statusScroll, BorderLayout.SOUTH);
        
        // Add status bar
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(statusScroll, BorderLayout.CENTER);
        bottomPanel.add(statusBar, BorderLayout.SOUTH);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void addEventListeners() {
        // Window closing event
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                // No cleanup - just exit
                System.exit(0);
            }
        });
    }
    
    private void loadInitialData() {
        updateStatus("Loading employee data...");
        
        // This blocks the UI thread - bad practice
        try {
            Thread.sleep(2000); // Simulate slow loading
            
            // Load some test data if database is empty
            ArrayList<Employee> employees = empManager.searchEmployees("", "name");
            if (employees.size() == 0) {
                createTestData();
            }
            
            employeePanel.refreshEmployeeList();
            updateStatus("Data loaded successfully");
            
        } catch (Exception e) {
            updateStatus("Error loading data: " + e.getMessage());
        }
    }
    
    // Create test data with hardcoded values
    private void createTestData() {
        try {
            // Add some test employees
            empManager.addNewEmployee("John", "Doe", "123-45-6789", 60000, 
                                    "Engineering", "01/15/2008", "", "", "", "", 
                                    "Developer", false, 5);
            
            empManager.addNewEmployee("Jane", "Smith", "987-65-4321", 75000, 
                                    "Marketing", "03/22/2009", "", "", "", "", 
                                    "Manager", true, 8);
            
            empManager.addNewEmployee("Bob", "Johnson", "555-12-3456", 50000, 
                                    "HR", "06/10/2007", "", "", "", "", 
                                    "Specialist", false, 3);
                                    
            statusArea.append("Test data created\n");
            
        } catch (Exception e) {
            statusArea.append("Error creating test data: " + e.getMessage() + "\n");
        }
    }
    
    private void showAddEmployeeDialog() {
        JDialog dialog = new JDialog(this, "Add New Employee", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        // Simple form with no validation
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JTextField firstNameField = new JTextField();
        JTextField lastNameField = new JTextField();
        JTextField ssnField = new JTextField();
        JTextField salaryField = new JTextField();
        JTextField deptField = new JTextField();
        JTextField startDateField = new JTextField();
        
        formPanel.add(new JLabel("First Name:"));
        formPanel.add(firstNameField);
        formPanel.add(new JLabel("Last Name:"));
        formPanel.add(lastNameField);
        formPanel.add(new JLabel("SSN:"));
        formPanel.add(ssnField);
        formPanel.add(new JLabel("Salary:"));
        formPanel.add(salaryField);
        formPanel.add(new JLabel("Department:"));
        formPanel.add(deptField);
        formPanel.add(new JLabel("Start Date (MM/dd/yyyy):"));
        formPanel.add(startDateField);
        
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        
        saveButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    // No input validation
                    String firstName = firstNameField.getText();
                    String lastName = lastNameField.getText();
                    String ssn = ssnField.getText();
                    double salary = Double.parseDouble(salaryField.getText()); // Could throw exception
                    String dept = deptField.getText();
                    String startDate = startDateField.getText();
                    
                    boolean success = empManager.addNewEmployee(firstName, lastName, ssn, salary, 
                                                               dept, startDate, "", "", "", "", 
                                                               "Employee", false, 0);
                    
                    if (success) {
                        employeePanel.refreshEmployeeList();
                        updateStatus("Employee added: " + firstName + " " + lastName);
                        dialog.dispose();
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Failed to add employee", 
                                                    "Error", JOptionPane.ERROR_MESSAGE);
                    }
                    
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
    
    private void exportData() {
        // Block UI thread with file chooser
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String fileName = chooser.getSelectedFile().getAbsolutePath();
            
            // This blocks the UI thread
            updateStatus("Exporting data...");
            
            try {
                empManager.generatePayrollReport(fileName);
                updateStatus("Export completed: " + fileName);
                
                JOptionPane.showMessageDialog(this, "Data exported successfully!", 
                                            "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                updateStatus("Export failed: " + e.getMessage());
                JOptionPane.showMessageDialog(this, "Export failed: " + e.getMessage(), 
                                            "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void generatePayrollReport() {
        updateStatus("Generating payroll report...");
        
        // Block UI thread
        try {
            String reportPath = "C:\\temp\\payroll_report_" + System.currentTimeMillis() + ".txt";
            empManager.generatePayrollReport(reportPath);
            
            updateStatus("Report generated: " + reportPath);
            
            JOptionPane.showMessageDialog(this, 
                "Payroll report generated:\n" + reportPath, 
                "Report Complete", JOptionPane.INFORMATION_MESSAGE);
                
        } catch (Exception e) {
            updateStatus("Report generation failed: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Report generation failed: " + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showAboutDialog() {
        String aboutText = "Employee Management System\n" +
                          "Version 1.0\n" +
                          "Copyright (c) 2009 LegacyCorp Inc.\n\n" +
                          "Developed by Bob Johnson\n" +
                          "Maintained by Sarah Wilson\n\n" +
                          "Built with Java and Swing\n" +
                          "Database: H2 Database Engine\n\n" +
                          "For support, contact IT department";
        
        JOptionPane.showMessageDialog(this, aboutText, "About", JOptionPane.INFORMATION_MESSAGE);
    }
    
    // Helper method to update status
    public void updateStatus(String message) {
        statusLabel.setText(message);
        statusArea.append(new java.util.Date() + " - " + message + "\n");
        
        // Auto-scroll to bottom
        statusArea.setCaretPosition(statusArea.getDocument().getLength());
    }
    
    // Getter for employee manager
    public EmployeeManager getEmployeeManager() {
        return empManager;
    }
}