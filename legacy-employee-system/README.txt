Employee Management System v1.0
Copyright (c) 2009 LegacyCorp Inc.
==================================

SYSTEM REQUIREMENTS
-------------------
- Java Runtime Environment 6.0 or higher (recommended: Java 6 Update 14)
- Windows XP SP3, Windows Vista, or Windows 7
- Minimum 512MB RAM (1GB recommended)  
- 100MB free disk space
- H2 Database Engine (included in lib folder)

INSTALLATION INSTRUCTIONS
-------------------------

1. Extract all files to C:\Program Files\Employee Management System\
   (IMPORTANT: Must be installed to this exact path due to hardcoded file paths)

2. Ensure Java is properly installed and JAVA_HOME is set
   - Open Command Prompt
   - Type: java -version
   - Should show Java version 1.6.0 or higher

3. Navigate to the installation directory:
   cd "C:\Program Files\Employee Management System"

4. Compile the Java files:
   javac -cp lib\h2-1.2.147.jar;. -d . src\com\company\legacy\*.java src\com\company\legacy\GUI\*.java src\com\company\legacy\Utils\*.java src\com\company\legacy\Reports\*.java

5. Run the application:
   java -cp lib\h2-1.2.147.jar;. com.company.legacy.Main

CONFIGURATION
-------------

Database configuration is stored in config\database.properties
WARNING: This file contains sensitive information including passwords

Default login credentials:
- Username: admin
- Password: password123

Alternative credentials:
- Username: manager, Password: manager456
- Username: hr, Password: hr789

FILE STRUCTURE
--------------
\Employee Management System
  \src                  - Source code files
    \com\company\legacy - Main application packages
      \GUI              - User interface components  
      \Utils            - Utility classes
      \Reports          - Report generation
  \lib                  - Required JAR files
  \config               - Configuration files
  \data                 - Database files (auto-created)
  \logs                 - Application log files (auto-created)
  README.txt            - This file

FEATURES
--------
- Add, edit, view, and delete employees
- Department management
- Payroll calculation with tax deductions
- Report generation (text format)
- Employee search functionality
- Data export capabilities

KNOWN ISSUES
------------
- Application may freeze during report generation (please wait)
- Search function is case-sensitive
- Database connection issues on Vista (run as Administrator)
- Some features marked "Coming Soon" are not yet implemented
- File paths are hardcoded for Windows only
- Export function only works with C:\temp directory

TROUBLESHOOTING
---------------

Q: Application won't start
A: Ensure Java 6 is installed and try running as Administrator

Q: Database errors on startup
A: Delete the \data folder and restart the application

Q: "File not found" errors
A: Make sure application is installed to C:\Program Files\Employee Management System

Q: Login fails
A: Try username "admin" with password "password123" (case sensitive)

Q: Reports are empty
A: Add some test employees first using the "Add Employee" button

Q: Application crashes during export
A: Ensure C:\temp directory exists and you have write permissions

SUPPORT
-------
For technical support, contact:
- Bob Johnson (Developer) - bjohnson@legacycorp.com
- Sarah Wilson (QA) - swilson@legacycorp.com  
- IT Help Desk - ext. 1234

Business hours: Monday-Friday 9:00 AM to 5:00 PM EST

DEVELOPMENT NOTES
-----------------
This system was developed using:
- Java 6 SDK
- Swing for GUI components
- H2 embedded database
- Standard Java libraries only

The codebase follows company coding standards circa 2009.
For modifications, please contact the development team.

VERSION HISTORY
---------------
v1.0 (March 2009) - Initial release
  - Basic employee management
  - Department assignments
  - Payroll calculations
  - Login system
  - Report generation

FUTURE ENHANCEMENTS
------------------
- Web-based interface (planned for v2.0)
- Integration with Active Directory
- Advanced reporting with charts
- Email notifications
- Audit trail functionality
- Performance improvements

LEGAL NOTICE
------------
This software is proprietary to LegacyCorp Inc. and is provided "as is" 
without warranty of any kind. Unauthorized distribution is prohibited.

Employee Management System and LegacyCorp are trademarks of LegacyCorp Inc.

For license information, see LICENSE.txt (not included in this version)

====================================================================
Last updated: March 15, 2009 by Bob Johnson
System tested on Windows XP Professional SP3 with Java 6 Update 13