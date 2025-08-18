@echo off
REM Simple compilation batch file for Command Prompt (not PowerShell)
REM Use this if PowerShell scripts don't work

echo Compiling Legacy Employee Management System...
echo.

REM Check if Java is available
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java is not installed or not in PATH
    pause
    exit /b 1
)

REM Create directories
if not exist "data" mkdir data
if not exist "logs" mkdir logs  
if not exist "temp" mkdir temp

echo Creating directories...

REM You need to manually download H2 database first
if not exist "lib\h2-1.4.200.jar" (
    echo ERROR: H2 database JAR not found
    echo Please download: https://repo1.maven.org/maven2/com/h2database/h2/1.4.200/h2-1.4.200.jar
    echo Save it as: lib\h2-1.4.200.jar
    pause
    exit /b 1
)

REM Set classpath
set CLASSPATH=lib\h2-1.4.200.jar;.

echo Compiling Java source files...

REM Compile each package separately to avoid command line length issues
javac -cp %CLASSPATH% -d . src\com\company\legacy\*.java
if errorlevel 1 (
    echo ERROR: Failed to compile main classes
    pause
    exit /b 1
)

javac -cp %CLASSPATH% -d . src\com\company\legacy\GUI\*.java
if errorlevel 1 (
    echo ERROR: Failed to compile GUI classes
    pause
    exit /b 1
)

javac -cp %CLASSPATH% -d . src\com\company\legacy\Utils\*.java
if errorlevel 1 (
    echo ERROR: Failed to compile utility classes
    pause
    exit /b 1
)

javac -cp %CLASSPATH% -d . src\com\company\legacy\Reports\*.java
if errorlevel 1 (
    echo ERROR: Failed to compile report classes
    pause
    exit /b 1
)

echo.
echo Compilation successful!
echo.
echo To run: java -cp lib\h2-1.4.200.jar;. com.company.legacy.Main
echo Default login: admin / password123
echo.
pause