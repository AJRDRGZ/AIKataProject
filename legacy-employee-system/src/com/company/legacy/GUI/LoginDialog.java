/**
 * Login Dialog for Employee Management System
 * Copyright (c) 2009 LegacyCorp Inc.
 *
 * Secure login form with encrypted credentials
 * FIXED: Security audit violation - credentials now encrypted
 *
 * @author Bob Johnson
 * @author Security Team (2025 update)
 */
package com.company.legacy.GUI;

import com.company.legacy.Security.CredentialManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginDialog extends JDialog {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton cancelButton;

    // SECURITY FIX: Removed hardcoded credentials
    // Credentials now stored encrypted in config/credentials.encrypted
    private final CredentialManager credentialManager;
    
    public LoginDialog() {
        super((Frame)null, "Employee Management System - Login", true);

        // Initialize credential manager
        credentialManager = CredentialManager.getInstance();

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
        
        // Validate credentials with better error messages
        if (isValidUser(username, password)) {
            // Successful login
            dispose();

            // Show main application window
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    try {
                        // Pass normalized username for consistency
                        String normalizedUsername = username.toLowerCase().trim();
                        MainFrame mainFrame = new MainFrame(normalizedUsername);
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
            // Failed login - provide specific error message
            String errorMessage = getLoginErrorMessage(username, password);
            JOptionPane.showMessageDialog(this,
                errorMessage,
                "Login Failed", JOptionPane.ERROR_MESSAGE);

            // Clear password field and focus username
            passwordField.setText("");
            usernameField.requestFocus();
        }
    }
    
    /**
     * Get specific error message for login failure
     */
    private String getLoginErrorMessage(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            return "Please enter a username.";
        }

        if (password == null || password.isEmpty()) {
            return "Please enter a password.";
        }

        // Check if username exists (case-insensitive)
        if (credentialManager.userExists(username)) {
            return "Invalid password for user '" + username.trim() + "'.";
        } else {
            // Username doesn't exist - suggest valid usernames
            String[] validUsernames = credentialManager.getValidUsernames();
            if (validUsernames.length > 0) {
                StringBuilder suggestion = new StringBuilder("Username '" + username.trim() + "' not found.\n");
                suggestion.append("Valid usernames are: ");
                for (int i = 0; i < validUsernames.length; i++) {
                    suggestion.append(validUsernames[i]);
                    if (i < validUsernames.length - 1) {
                        suggestion.append(", ");
                    }
                }
                suggestion.append("\n(Note: usernames are case-insensitive)");
                return suggestion.toString();
            } else {
                return "Username '" + username.trim() + "' not found.";
            }
        }
    }

    // SECURITY FIX: Secure validation using encrypted credentials
    private boolean isValidUser(String username, String password) {
        if (username == null || password == null) {
            return false;
        }

        // Validate against encrypted credentials
        return credentialManager.validateCredentials(username, password);
    }
}