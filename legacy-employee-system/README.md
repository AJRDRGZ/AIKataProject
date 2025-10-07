# Employee Management System v1.0

A legacy Java Swing-based desktop application for managing employee records, departments, and payroll calculations. Originally developed in 2009 by LegacyCorp Inc.

## Purpose

This application provides a graphical user interface for:
- **Employee Management**: Add, edit, view, and delete employee records
- **Department Management**: Organize employees by department
- **Payroll Processing**: Calculate employee payroll with tax deductions
- **Reporting**: Generate text-based reports for employees and payroll
- **Data Export**: Export employee data to files
- **Search Functionality**: Find employees by various criteria

## System Requirements

- Java Runtime Environment 6.0 or higher
- Minimum 512MB RAM (1GB recommended)
- 100MB free disk space
- H2 Database Engine (included in lib folder)

**Note**: Originally designed for Windows XP/Vista/7, but can run on modern systems with Java installed.

## How to Run the Program

### Quick Start

1. **Navigate to the project directory**:
   ```bash
   cd AIKataProject/legacy-employee-system
   ```

2. **Compile the Java files**:
   ```bash
   javac -cp lib/h2-1.2.147.jar:. -d . src/com/company/legacy/*.java src/com/company/legacy/GUI/*.java src/com/company/legacy/Utils/*.java src/com/company/legacy/Reports/*.java
   ```

   **On Windows**, use semicolons instead of colons:
   ```cmd
   javac -cp lib\h2-1.2.147.jar;. -d . src\com\company\legacy\*.java src\com\company\legacy\GUI\*.java src\com\company\legacy\Utils\*.java src\com\company\legacy\Reports\*.java
   ```

3. **Run the application**:
   ```bash
   java -cp lib/h2-1.2.147.jar:. com.company.legacy.Main
   ```

   **On Windows**:
   ```cmd
   java -cp lib\h2-1.2.147.jar;. com.company.legacy.Main
   ```

4. **Login with default credentials**:
   - Username: `admin`
   - Password: `password123`

### Alternative User Credentials

- **Manager**: username `manager`, password `manager456`
- **HR**: username `hr`, password `hr789`

## What You Can Do With This Application

### 1. Employee Operations
- **Add New Employees**: Create employee records with name, ID, salary, and department assignment
- **Edit Employee Details**: Update existing employee information
- **View Employee Records**: Browse and search through all employees
- **Delete Employees**: Remove employee records from the system

### 2. Department Management
- Create and manage department structures
- Assign employees to departments
- View department rosters

### 3. Payroll Functions
- Calculate employee salaries
- Apply tax deductions automatically
- Generate payroll reports

### 4. Reporting
- Generate text-based employee reports
- Create payroll summaries
- Export data for external use

### 5. Search & Filter
- Search employees by name, ID, or department
- **Note**: Search is case-sensitive

## Project Structure

```
legacy-employee-system/
├── src/                           # Source code
│   └── com/company/legacy/
│       ├── Main.java              # Application entry point
│       ├── Employee.java          # Employee data model
│       ├── Department.java        # Department data model
│       ├── EmployeeManager.java   # Business logic
│       ├── DatabaseManager.java   # Database operations
│       ├── GUI/                   # User interface components
│       │   ├── LoginDialog.java
│       │   ├── MainFrame.java
│       │   ├── EmployeePanel.java
│       │   └── DepartmentPanel.java
│       ├── Utils/                 # Utility classes
│       │   ├── Calculator.java
│       │   └── FileHelper.java
│       └── Reports/               # Report generation
│           └── PayrollReport.java
├── lib/                           # Required JAR files
│   └── h2-1.2.147.jar            # H2 Database
├── config/                        # Configuration files
│   └── database.properties
├── data/                          # Database files (auto-created)
└── logs/                          # Application logs (auto-created)
```

## Known Issues

⚠️ This is a legacy application with several known limitations:

- Application may freeze during report generation (please wait for completion)
- Search functionality is case-sensitive
- Some file paths are hardcoded for Windows
- Export function requires specific directory paths
- Some features marked "Coming Soon" are not implemented
- Database connection issues may occur (try running with appropriate permissions)

## Troubleshooting

**Application won't start**
- Verify Java is installed: `java -version`
- Ensure JAVA_HOME environment variable is set correctly

**Database errors on startup**
- Delete the `data/` folder and restart the application
- Check file permissions in the project directory

**Login fails**
- Credentials are case-sensitive
- Use default credentials: admin / password123

**Reports are empty**
- Add test employees first using the "Add Employee" button

## Technology Stack

- **Language**: Java 6
- **GUI Framework**: Swing
- **Database**: H2 Embedded Database
- **Build**: Manual compilation (no build tool)

## Development Information

This codebase follows legacy coding standards from 2009 and contains numerous code smells and deprecated practices. It serves as an excellent example for refactoring exercises and legacy code modernization training.

**Original Author**: Bob Johnson (left company 2011)
**Version**: 1.0
**Last Updated**: March 15, 2009

---

*Copyright (c) 2009 LegacyCorp Inc. - Provided "as is" without warranty.*
