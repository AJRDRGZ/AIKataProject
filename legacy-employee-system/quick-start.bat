@echo off
REM Quick start script - simplest way to compile and run
echo Starting Legacy Employee Management System Setup...
echo.

REM Check Java
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java not found. Please install JDK 8 or higher.
    pause
    exit /b 1
)

REM Create directories
mkdir data 2>nul
mkdir logs 2>nul
mkdir temp 2>nul
mkdir lib 2>nul

REM Check for H2 database
if not exist "lib\h2-1.4.200.jar" (
    echo H2 database not found. You need to download it manually:
    echo.
    echo 1. Go to: https://repo1.maven.org/maven2/com/h2database/h2/1.4.200/h2-1.4.200.jar
    echo 2. Save the file as: lib\h2-1.4.200.jar
    echo 3. Then run this script again
    echo.
    pause
    exit /b 1
)

REM Compile step by step
echo Compiling main classes...
javac -cp "lib\h2-1.4.200.jar;." -d . src\com\company\legacy\*.java
if errorlevel 1 goto error

echo Compiling GUI classes...
javac -cp "lib\h2-1.4.200.jar;." -d . src\com\company\legacy\GUI\*.java  
if errorlevel 1 goto error

echo Compiling utility classes...
javac -cp "lib\h2-1.4.200.jar;." -d . src\com\company\legacy\Utils\*.java
if errorlevel 1 goto error

echo Compiling report classes...
javac -cp "lib\h2-1.4.200.jar;." -d . src\com\company\legacy\Reports\*.java
if errorlevel 1 goto error

echo.
echo Compilation successful! Starting application...
echo.
echo Login: admin / password123
echo.

REM Run the application
java -cp "lib\h2-1.4.200.jar;." com.company.legacy.Main
goto end

:error
echo.
echo Compilation failed! Check the error messages above.
pause
exit /b 1

:end
echo.
echo Application closed.
pause