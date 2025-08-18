# PowerShell run script for Legacy Employee Management System
# Run with: powershell -ExecutionPolicy Bypass -File run.ps1

Write-Host "Starting Legacy Employee Management System..." -ForegroundColor Green
Write-Host

# Check if compiled classes exist
if (-not (Test-Path "com\company\legacy\Main.class")) {
    Write-Host "Application not compiled. Running compilation first..." -ForegroundColor Yellow
    .\compile.ps1
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Compilation failed. Exiting." -ForegroundColor Red
        exit 1
    }
}

# Check if H2 jar exists
if (-not (Test-Path "lib\h2-1.4.200.jar")) {
    Write-Host "H2 database JAR not found. Please run .\compile.ps1 first." -ForegroundColor Red
    exit 1
}

Write-Host "Login credentials:" -ForegroundColor Cyan
Write-Host "  admin / password123" -ForegroundColor Yellow
Write-Host "  manager / manager456" -ForegroundColor Yellow
Write-Host "  hr / hr789" -ForegroundColor Yellow
Write-Host

# Run the application
java -cp "lib\h2-1.4.200.jar;." com.company.legacy.Main