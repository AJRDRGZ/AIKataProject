@echo off
REM Build script for Employee Management System
REM Copyright (c) 2009 LegacyCorp Inc.
REM
REM This script compiles and runs the Employee Management System
REM Requires Java 6 SDK to be installed and in PATH

echo Building Employee Management System v1.0...
echo.

REM Check if Java is installed
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 6 SDK and ensure it's in your PATH
    pause
    exit /b 1
)

REM Create necessary directories
if not exist "data" mkdir data
if not exist "logs" mkdir logs
if not exist "temp" mkdir temp

echo Creating directories...

REM Set classpath including H2 database
set CLASSPATH=lib\h2-1.2.147.jar;.

echo Compiling Java source files...

REM Compile main classes
javac -cp %CLASSPATH% -d . src\com\company\legacy\*.java
if errorlevel 1 (
    echo ERROR: Failed to compile main classes
    pause
    exit /b 1
)

REM Compile GUI classes  
javac -cp %CLASSPATH% -d . src\com\company\legacy\GUI\*.java
if errorlevel 1 (
    echo ERROR: Failed to compile GUI classes
    pause
    exit /b 1
)

REM Compile utility classes
javac -cp %CLASSPATH% -d . src\com\company\legacy\Utils\*.java
if errorlevel 1 (
    echo ERROR: Failed to compile utility classes
    pause
    exit /b 1
)

REM Compile report classes
javac -cp %CLASSPATH% -d . src\com\company\legacy\Reports\*.java
if errorlevel 1 (
    echo ERROR: Failed to compile report classes
    pause
    exit /b 1
)

echo.
echo Compilation successful!
echo.

REM Ask user if they want to run the application
set /p choice="Do you want to run the application now? (Y/N): "
if /i "%choice%"=="Y" goto run
if /i "%choice%"=="YES" goto run
goto end

:run
echo Starting Employee Management System...
echo.
java -cp %CLASSPATH% com.company.legacy.Main

:end
echo.
echo Build completed.
pause