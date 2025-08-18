/**
 * Login Dialog for Employee Management System
 * Copyright (c) 2009 LegacyCorp Inc.
 * 
 * Simple login form with hardcoded credentials
 * TODO: Implement proper authentication with database
 * 
 * @author Bob Johnson
 */
package com.company.legacy.GUI;

// import com.company.legacy.Main; // Removed to avoid circular dependency
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginDialog extends JDialog {
    
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton cancelButton;
    
    // More hardcoded credentials
    private final String[] VALID_USERS = {"admin", "manager", "hr"};
    private final String[] VALID_PASSWORDS = {"password123", "manager456", "hr789"};
    
    public LoginDialog() {
        super((Frame)null, "Employee Management System - Login", true);
        
        initializeComponents();
        layoutComponents();
        addEventListeners();
        
        setSize(300, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setResizable(false);
        
        // Focus on username field
        usernameField.requestFocus();
    }
    
    private void initializeComponents() {
        usernameField = new JTextField(15);
        passwordField = new JPasswordField(15);
        loginButton = new JButton("Login");
        cancelButton = new JButton("Cancel");
        
        // Set default button
        getRootPane().setDefaultButton(loginButton);
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Create form panel
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        
        formPanel.add(new JLabel("Username:"));
        formPanel.add(usernameField);
        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(loginButton);
        buttonPanel.add(cancelButton);
        
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void addEventListeners() {
        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        
        // Enter key on password field should login
        passwordField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });
    }
    
    private void performLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        
        // Clear password field immediately for security (good practice)
        passwordField.setText("");
        
        // Validate credentials - very insecure method
        if (isValidUser(username, password)) {
            // Successful login
            dispose();
            
            // Show main application window
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    try {
                        MainFrame mainFrame = new MainFrame(username);
                        mainFrame.setVisible(true);
                    } catch (Exception e) {
                        // Poor error handling
                        JOptionPane.showMessageDialog(null, 
                            "Error opening main window: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                        System.exit(1);
                    }
                }
            });
        } else {
            // Failed login
            JOptionPane.showMessageDialog(this,
                "Invalid username or password.\nTry: admin/password123",
                "Login Failed", JOptionPane.ERROR_MESSAGE);
                
            // Clear fields and focus username
            usernameField.setText("");
            usernameField.requestFocus();
        }
    }
    
    // Very insecure validation method
    private boolean isValidUser(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        
        // Check against hardcoded arrays - terrible security
        for (int i = 0; i < VALID_USERS.length; i++) {
            if (VALID_USERS[i].equals(username) && VALID_PASSWORDS[i].equals(password)) {
                return true;
            }
        }
        
        // Also check the main hardcoded credentials (duplicated to avoid circular dependency)
        if ("admin".equals(username) && "password123".equals(password)) {
            return true;
        }
        
        return false;
    }
}