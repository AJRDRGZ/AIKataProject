# PowerShell compile script for Legacy Employee Management System
# Run with: powershell -ExecutionPolicy Bypass -File compile.ps1

Write-Host "Compiling Legacy Employee Management System..." -ForegroundColor Green
Write-Host ""

# Check if Java is available
try {
    $null = javac -version 2>&1
    if ($LASTEXITCODE -ne 0) {
        throw "Java not found"
    }
} catch {
    Write-Host "ERROR: Java compiler (javac) not found. Please install JDK 8 or higher." -ForegroundColor Red
    exit 1
}

# Create necessary directories
New-Item -ItemType Directory -Force -Path "data" | Out-Null
New-Item -ItemType Directory -Force -Path "logs" | Out-Null
New-Item -ItemType Directory -Force -Path "temp" | Out-Null

# Download H2 database if not present
if (-not (Test-Path "lib\h2-1.4.200.jar")) {
    Write-Host "Downloading H2 database..." -ForegroundColor Yellow
    New-Item -ItemType Directory -Force -Path "lib" | Out-Null
    
    try {
        Invoke-WebRequest -Uri "https://repo1.maven.org/maven2/com/h2database/h2/1.4.200/h2-1.4.200.jar" -OutFile "lib\h2-1.4.200.jar"
        Write-Host "H2 database downloaded successfully." -ForegroundColor Green
    } catch {
        Write-Host "Failed to download H2. Please download manually:" -ForegroundColor Red
        Write-Host "https://repo1.maven.org/maven2/com/h2database/h2/1.4.200/h2-1.4.200.jar"
        Write-Host "Save it as lib\h2-1.4.200.jar"
        exit 1
    }
}

# Set classpath
$CLASSPATH = "lib\h2-1.4.200.jar;."

Write-Host "Compiling Java source files..." -ForegroundColor Yellow

# Find all Java files and compile them
$javaFiles = Get-ChildItem -Path "src" -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }
$javaFiles | Out-File -FilePath "sources.txt" -Encoding ASCII

# Compile
javac -cp $CLASSPATH -d . "@sources.txt"

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "Compilation successful!" -ForegroundColor Green
    Write-Host ""
    Write-Host "To run the application:" -ForegroundColor Cyan
    Write-Host "java -cp lib\h2-1.4.200.jar;. com.company.legacy.Main"
    Write-Host ""
    Write-Host "Default login: admin / password123" -ForegroundColor Yellow
} else {
    Write-Host "Compilation failed. Check errors above." -ForegroundColor Red
    exit 1
}

# Clean up
if (Test-Path "sources.txt") {
    Remove-Item "sources.txt"
}