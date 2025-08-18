@echo off
REM Super simple build - compiles everything with wildcards
echo Super Simple Legacy Employee Management System Builder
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
    echo Go to: https://repo1.maven.org/maven2/com/h2database/h2/1.4.200/h2-1.4.200.jar
    echo Save as: lib\h2-1.4.200.jar
    echo.
    pause
    exit /b 1
)

echo Compiling all Java files using javac with source path...
javac -cp "lib\h2-1.4.200.jar;." -sourcepath src -d . src\com\company\legacy\Main.java

if errorlevel 1 (
    echo.
    echo Compilation failed with sourcepath method. Trying alternative...
    
    REM Alternative: compile with all files explicitly
    echo Trying to compile all files at once...
    
    REM Use PowerShell to find all .java files and compile them
    powershell -Command "& {$files = Get-ChildItem -Path 'src' -Filter '*.java' -Recurse | ForEach-Object {$_.FullName}; javac -cp 'lib\h2-1.4.200.jar;.' -d . $files}"
    
    if errorlevel 1 (
        echo.
        echo Both compilation methods failed. 
        echo Please check the error messages above.
        pause
        exit /b 1
    )
)

echo.
echo ✓ Compilation successful!
echo.
echo To run: java -cp lib\h2-1.4.200.jar;. com.company.legacy.Main
echo Login: admin / password123
echo.

REM Ask if user wants to run now
set /p choice="Run now? (Y/N): "
if /i "%choice%"=="Y" (
    echo Starting application...
    java -cp "lib\h2-1.4.200.jar;." com.company.legacy.Main
)

pause