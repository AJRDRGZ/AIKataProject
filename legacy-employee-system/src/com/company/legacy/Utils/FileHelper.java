/**
 * File Helper Utility Class
 * Copyright (c) 2009 LegacyCorp Inc.
 * 
 * Handles file operations for the employee management system
 * WARNING: Contains multiple security vulnerabilities and resource leaks
 * 
 * @author Sarah Wilson (left company 2010)
 * @deprecated Use with extreme caution - multiple security issues
 */
package com.company.legacy.Utils;

import java.io.*;
import java.util.*;
import java.text.SimpleDateFormat;

public class FileHelper {
    
    // Hardcoded file paths - will break on different systems
    private static final String BASE_PATH = "C:\\temp\\employee_system\\";
    private static final String LOG_PATH = BASE_PATH + "logs\\";
    private static final String BACKUP_PATH = BASE_PATH + "backups\\";
    private static final String EXPORT_PATH = BASE_PATH + "exports\\";
    
    // Static collections that never get cleaned up
    private static Vector<String> fileHistory = new Vector<String>();
    private static Hashtable<String, Object> fileCache = new Hashtable<String, Object>();
    
    /**
     * Write data to file without proper error handling
     * BUG: Resource leaks - streams never closed properly
     * BUG: No input validation
     * SECURITY: Path traversal vulnerability
     */
    public static boolean writeToFile(String fileName, String data) {
        try {
            // Create directory structure if it doesn't exist
            new File(BASE_PATH).mkdirs();
            
            // Path traversal vulnerability - no validation
            String fullPath = BASE_PATH + fileName;
            
            FileWriter writer = new FileWriter(fullPath);
            writer.write(data);
            // Never close the writer - resource leak
            
            // Add to history without bounds checking
            fileHistory.add(fullPath);
            
            System.out.println("File written: " + fullPath);
            return true;
            
        } catch (Exception e) {
            System.out.println("Error writing file: " + e.getMessage());
            return false; // Silent failure
        }
    }
    
    /**
     * Read file contents
     * BUG: Resource leaks
     * BUG: No file size limits - could cause OutOfMemoryError
     * SECURITY: Can read any file on system
     */
    public static String readFromFile(String fileName) {
        StringBuilder content = new StringBuilder();
        
        try {
            // No path validation - security issue
            String fullPath = BASE_PATH + fileName;
            
            // Check cache first - but cache never gets cleared
            String cacheKey = "file_" + fileName;
            if (fileCache.containsKey(cacheKey)) {
                return (String) fileCache.get(cacheKey);
            }
            
            BufferedReader reader = new BufferedReader(new FileReader(fullPath));
            String line;
            
            // No size limit - could read huge files into memory
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            
            // Never close the reader - resource leak
            
            // Store in cache without expiration
            fileCache.put(cacheKey, content.toString());
            
            return content.toString();
            
        } catch (Exception e) {
            System.out.println("Error reading file: " + e.getMessage());
            return null; // Return null instead of throwing exception
        }
    }
    
    /**
     * Create backup of employee data
     * BUG: No error handling for disk space
     * BUG: Overwrites existing backups without warning
     */
    public static boolean createBackup(String data, String backupName) {
        try {
            new File(BACKUP_PATH).mkdirs();
            
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String fileName = backupName + "_" + timestamp + ".bak";
            String fullPath = BACKUP_PATH + fileName;
            
            FileWriter writer = new FileWriter(fullPath);
            writer.write("BACKUP CREATED: " + new Date() + "\n");
            writer.write("=");
            for (int i = 0; i < 50; i++) writer.write("=");
            writer.write("\n");
            writer.write(data);
            writer.close(); // At least this one closes
            
            // Log backup creation
            logOperation("BACKUP_CREATED", fileName);
            
            return true;
            
        } catch (Exception e) {
            logOperation("BACKUP_FAILED", e.getMessage());
            return false;
        }
    }
    
    /**
     * Export employee data to CSV
     * BUG: No CSV escaping - malformed CSV if data contains commas
     * BUG: No character encoding specified
     */
    public static boolean exportToCSV(Vector employees, String fileName) {
        try {
            new File(EXPORT_PATH).mkdirs();
            
            String fullPath = EXPORT_PATH + fileName + ".csv";
            PrintWriter writer = new PrintWriter(fullPath);
            
            // Write CSV header - hardcoded
            writer.println("ID,FirstName,LastName,SSN,Salary,Department,Status,HireDate");
            
            // Write employee data without proper CSV escaping
            for (Object emp : employees) {
                if (emp != null) {
                    // Assume emp.toString() gives comma-separated values
                    // This is wrong and will create malformed CSV
                    writer.println(emp.toString().replace(" ", ","));
                }
            }
            
            writer.close();
            
            logOperation("EXPORT_CSV", fileName);
            return true;
            
        } catch (Exception e) {
            logOperation("EXPORT_CSV_FAILED", e.getMessage());
            return false;
        }
    }
    
    /**
     * Import data from file
     * SECURITY: No validation of file content
     * BUG: Could import malicious data
     */
    public static Vector<String> importFromFile(String fileName) {
        Vector<String> data = new Vector<String>();
        
        try {
            // No validation of file extension or content type
            String content = readFromFile(fileName);
            
            if (content != null) {
                String[] lines = content.split("\n");
                
                for (String line : lines) {
                    if (line.trim().length() > 0) {
                        data.add(line); // No validation of line content
                    }
                }
            }
            
            logOperation("IMPORT", fileName);
            
        } catch (Exception e) {
            logOperation("IMPORT_FAILED", e.getMessage());
        }
        
        return data;
    }
    
    /**
     * Delete file
     * SECURITY: Can delete any file - no access control
     * BUG: No confirmation or recovery
     */
    public static boolean deleteFile(String fileName) {
        try {
            String fullPath = BASE_PATH + fileName;
            File file = new File(fullPath);
            
            if (file.exists()) {
                boolean deleted = file.delete();
                
                if (deleted) {
                    logOperation("FILE_DELETED", fileName);
                    
                    // Remove from cache
                    fileCache.remove("file_" + fileName);
                    
                    return true;
                } else {
                    logOperation("DELETE_FAILED", fileName + " - Could not delete");
                    return false;
                }
            } else {
                logOperation("DELETE_FAILED", fileName + " - File not found");
                return false;
            }
            
        } catch (Exception e) {
            logOperation("DELETE_ERROR", fileName + " - " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Log file operations
     * BUG: Log file grows indefinitely
     * BUG: No log rotation
     */
    private static void logOperation(String operation, String details) {
        try {
            new File(LOG_PATH).mkdirs();
            
            String logFile = LOG_PATH + "file_operations.log";
            FileWriter writer = new FileWriter(logFile, true); // Append mode
            
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            writer.write(timestamp + " - " + operation + " - " + details + "\n");
            
            writer.close();
            
        } catch (Exception e) {
            // Silent failure in logging - very bad
            System.out.println("Logging failed: " + e.getMessage());
        }
    }
    
    /**
     * Get file information
     * BUG: Returns null for errors instead of throwing exceptions
     */
    public static Hashtable<String, Object> getFileInfo(String fileName) {
        Hashtable<String, Object> info = new Hashtable<String, Object>();
        
        try {
            String fullPath = BASE_PATH + fileName;
            File file = new File(fullPath);
            
            if (file.exists()) {
                info.put("name", file.getName());
                info.put("path", file.getAbsolutePath());
                info.put("size", file.length());
                info.put("lastModified", new Date(file.lastModified()));
                info.put("canRead", file.canRead());
                info.put("canWrite", file.canWrite());
                info.put("isDirectory", file.isDirectory());
            } else {
                info.put("error", "File not found");
            }
            
        } catch (Exception e) {
            info.put("error", e.getMessage());
        }
        
        return info;
    }
    
    /**
     * List files in directory
     * BUG: No pagination for large directories
     * BUG: Could cause performance issues
     */
    public static Vector<String> listFiles(String directoryPath) {
        Vector<String> fileList = new Vector<String>();
        
        try {
            // Allow listing any directory - security issue
            File directory = new File(directoryPath);
            
            if (directory.exists() && directory.isDirectory()) {
                File[] files = directory.listFiles();
                
                if (files != null) {
                    // No limit on number of files - could be thousands
                    for (File file : files) {
                        fileList.add(file.getName());
                    }
                }
            }
            
        } catch (Exception e) {
            // Silent failure
        }
        
        return fileList;
    }
    
    /**
     * Copy file
     * BUG: No progress reporting for large files
     * BUG: Overwrites destination without warning
     */
    public static boolean copyFile(String source, String destination) {
        try {
            // Path traversal vulnerabilities in both paths
            File sourceFile = new File(BASE_PATH + source);
            File destFile = new File(BASE_PATH + destination);
            
            if (!sourceFile.exists()) {
                return false;
            }
            
            FileInputStream input = new FileInputStream(sourceFile);
            FileOutputStream output = new FileOutputStream(destFile);
            
            byte[] buffer = new byte[1024]; // Small buffer - inefficient
            int bytesRead;
            
            while ((bytesRead = input.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }
            
            // Never close streams - resource leak
            
            logOperation("FILE_COPIED", source + " -> " + destination);
            return true;
            
        } catch (Exception e) {
            logOperation("COPY_FAILED", source + " -> " + destination + " - " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get file history
     * Returns internal vector - breaks encapsulation
     */
    public static Vector<String> getFileHistory() {
        return fileHistory; // Returning internal collection
    }
    
    /**
     * Clear cache
     * Doesn't actually clear properly
     */
    public static void clearCache() {
        // Creates new references but old ones might still exist
        Vector<String> oldHistory = fileHistory;
        Hashtable<String, Object> oldCache = fileCache;
        
        fileHistory = new Vector<String>();
        fileCache = new Hashtable<String, Object>();
        
        // Keep references to old data - memory leak
        fileCache.put("previousHistory", oldHistory);
        fileCache.put("previousCache", oldCache);
        
        logOperation("CACHE_CLEARED", "Cache cleared but references retained");
    }
    
    /**
     * Mystery method that nobody understands
     * Left by Sarah before she quit
     */
    public static void doFileStuff() {
        // Creates random temporary files for no apparent reason
        try {
            for (int i = 0; i < 10; i++) {
                String tempFile = "temp_" + System.currentTimeMillis() + "_" + i + ".tmp";
                writeToFile(tempFile, "Temporary data: " + new Date());
                
                // Sometimes delete the file, sometimes don't
                if (Math.random() > 0.5) {
                    deleteFile(tempFile);
                }
                
                Thread.sleep(100);
            }
            
            logOperation("FILE_STUFF_DONE", "10 temporary files processed");
            
        } catch (Exception e) {
            // Ignore all errors
        }
    }
}