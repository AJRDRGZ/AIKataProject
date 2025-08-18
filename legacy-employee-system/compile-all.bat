@echo off
REM Simple all-in-one compilation script
echo Compiling Legacy Employee Management System (All at once)...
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

REM Set classpath
set CLASSPATH=lib\h2-1.4.200.jar;.

echo Collecting all Java source files...

REM Create a list of all Java files
dir src\*.java /s /b > all-sources.txt 2>nul

echo Compiling all Java files in one go...
javac -cp "%CLASSPATH%" -d . @all-sources.txt

if errorlevel 1 (
    echo.
    echo ✗ Compilation failed! 
    echo Trying step-by-step compilation...
    echo.
    
    REM Fallback to step by step
    echo Step 1: Base classes...
    javac -cp "%CLASSPATH%" -d . src\com\company\legacy\Employee.java src\com\company\legacy\Department.java
    if errorlevel 1 goto error
    
    echo Step 2: DatabaseManager...
    javac -cp "%CLASSPATH%" -d . src\com\company\legacy\DatabaseManager.java
    if errorlevel 1 goto error
    
    echo Step 3: Utils...
    javac -cp "%CLASSPATH%" -d . src\com\company\legacy\Utils\*.java
    if errorlevel 1 goto error
    
    echo Step 4: EmployeeManager...
    javac -cp "%CLASSPATH%" -d . src\com\company\legacy\EmployeeManager.java
    if errorlevel 1 goto error
    
    echo Step 5: Reports...
    javac -cp "%CLASSPATH%" -d . src\com\company\legacy\Reports\*.java
    if errorlevel 1 goto error
    
    echo Step 6: GUI...
    javac -cp "%CLASSPATH%" -d . src\com\company\legacy\GUI\*.java
    if errorlevel 1 goto error
    
    echo Step 7: Main...
    javac -cp "%CLASSPATH%" -d . src\com\company\legacy\Main.java
    if errorlevel 1 goto error
    
    echo ✓ Step-by-step compilation successful!
) else (
    echo ✓ All-in-one compilation successful!
)

echo.
echo Ready to run!
echo Login: admin / password123
echo.

REM Clean up
del all-sources.txt 2>nul

REM Ask if user wants to run now
set /p choice="Run the application now? (Y/N): "
if /i "%choice%"=="Y" goto run
if /i "%choice%"=="YES" goto run
goto end

:run
echo Starting Legacy Employee Management System...
echo.
java -cp "%CLASSPATH%" com.company.legacy.Main
goto end

:error
echo.
echo ✗ Compilation failed! Please check error messages above.
pause
exit /b 1

:end
echo.
pause