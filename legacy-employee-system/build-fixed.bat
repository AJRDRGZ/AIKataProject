@echo off
REM Fixed build script that compiles in correct order
echo Building Legacy Employee Management System...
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

echo Compiling in correct dependency order...

REM Step 1: Compile base classes first (no dependencies)
echo 1. Compiling Employee and Department classes...
javac -cp "%CLASSPATH%" -d . src\com\company\legacy\Employee.java src\com\company\legacy\Department.java
if errorlevel 1 goto error

REM Step 2: Compile Database and utility classes
echo 2. Compiling DatabaseManager and Utils...
javac -cp "%CLASSPATH%" -d . src\com\company\legacy\DatabaseManager.java
if errorlevel 1 goto error

javac -cp "%CLASSPATH%" -d . src\com\company\legacy\Utils\*.java
if errorlevel 1 goto error

REM Step 3: Compile EmployeeManager (depends on DatabaseManager)
echo 3. Compiling EmployeeManager...
javac -cp "%CLASSPATH%" -d . src\com\company\legacy\EmployeeManager.java
if errorlevel 1 goto error

REM Step 4: Compile Reports (depends on EmployeeManager)
echo 4. Compiling Reports...
javac -cp "%CLASSPATH%" -d . src\com\company\legacy\Reports\*.java
if errorlevel 1 goto error

REM Step 5: Compile GUI classes (depend on EmployeeManager)
echo 5. Compiling GUI classes...
javac -cp "%CLASSPATH%" -d . src\com\company\legacy\GUI\*.java
if errorlevel 1 goto error

REM Step 6: Finally compile Main (depends on GUI)
echo 6. Compiling Main class...
javac -cp "%CLASSPATH%" -d . src\com\company\legacy\Main.java
if errorlevel 1 goto error

echo.
echo ✓ Compilation successful!
echo.
echo To run: java -cp lib\h2-1.4.200.jar;. com.company.legacy.Main
echo Login: admin / password123
echo.

REM Ask if user wants to run now
set /p choice="Run the application now? (Y/N): "
if /i "%choice%"=="Y" goto run
if /i "%choice%"=="YES" goto run
goto end

:run
echo Starting application...
java -cp "%CLASSPATH%" com.company.legacy.Main
goto end

:error
echo.
echo ✗ Compilation failed! Check the error messages above.
pause
exit /b 1

:end
pause