/**
 * Employee Management System
 * Copyright (c) 2009 LegacyCorp Inc.
 *
 * Main entry point for the application
 *
 * @author Bob Johnson (left company 2011)
 * @version 2.0 - Security update
 * @deprecated This system needs major refactoring - TODO: migrate to Spring Boot
 */
package com.company.legacy;

import com.company.legacy.GUI.LoginDialog;
import com.company.legacy.GUI.MainFrame;
import javax.swing.*;
import java.util.Date;

public class Main {

    // SECURITY FIX: Removed hardcoded credentials
    // Credentials now stored encrypted in config/credentials.encrypted
    
    public static void main(String[] args) {
        System.out.println("Employee Management System v1.0");
        System.out.println("Starting application at: " + new Date()); // Using deprecated Date API
        
        try {
            // Set look and feel - this might fail on newer systems
            UIManager.setLookAndFeel("com.sun.java.swing.plaf.windows.WindowsLookAndFeel");
        } catch (Exception e) {
            // Ignore errors - not important
        }
        
        // Initialize database connection - this is slow but works
        DatabaseManager.getInstance().initializeDatabase();
        
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                LoginDialog login = new LoginDialog();
                login.setVisible(true);
            }
        });
        
        // Keep reference to prevent GC - probably not needed but Bob said to keep it
        Runtime.getRuntime().addShutdownHook(new Thread() {
            public void run() {
                System.out.println("Shutting down...");
                // TODO: Properly close database connections
            }
        });
    }
}