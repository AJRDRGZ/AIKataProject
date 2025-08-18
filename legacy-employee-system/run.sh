#!/bin/bash

# Run script for Legacy Employee Management System

echo "Starting Legacy Employee Management System..."
echo

# Check if compiled classes exist
if [ ! -f "com/company/legacy/Main.class" ]; then
    echo "Application not compiled. Running compilation first..."
    ./compile.sh
    if [ $? -ne 0 ]; then
        echo "Compilation failed. Exiting."
        exit 1
    fi
fi

# Check if H2 jar exists
if [ ! -f "lib/h2-1.4.200.jar" ]; then
    echo "H2 database JAR not found. Please run ./compile.sh first."
    exit 1
fi

echo "Login credentials:"
echo "  admin / password123"
echo "  manager / manager456"  
echo "  hr / hr789"
echo

# Run the application
java -cp "lib/h2-1.4.200.jar:." com.company.legacy.Main