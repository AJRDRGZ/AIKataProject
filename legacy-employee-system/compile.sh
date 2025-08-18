#!/bin/bash

# Compile script for Legacy Employee Management System
# Works on Linux/Mac/Windows with Git Bash

echo "Compiling Legacy Employee Management System..."
echo

# Check if Java is available
if ! command -v javac &> /dev/null; then
    echo "ERROR: Java compiler (javac) not found. Please install JDK 8 or higher."
    exit 1
fi

# Create necessary directories
mkdir -p data logs temp

# Download H2 database if not present
if [ ! -f "lib/h2-1.4.200.jar" ]; then
    echo "Downloading H2 database..."
    mkdir -p lib
    curl -o lib/h2-1.4.200.jar https://repo1.maven.org/maven2/com/h2database/h2/1.4.200/h2-1.4.200.jar
    if [ $? -ne 0 ]; then
        echo "Failed to download H2. Please download manually:"
        echo "https://repo1.maven.org/maven2/com/h2database/h2/1.4.200/h2-1.4.200.jar"
        echo "Save it as lib/h2-1.4.200.jar"
        exit 1
    fi
fi

# Set classpath
CLASSPATH="lib/h2-1.4.200.jar:."

# Compile all Java files
echo "Compiling Java source files..."

# Find all java files and compile them
find src -name "*.java" > sources.txt

javac -cp "$CLASSPATH" -d . @sources.txt

if [ $? -eq 0 ]; then
    echo
    echo "✓ Compilation successful!"
    echo
    echo "To run the application:"
    echo "java -cp lib/h2-1.4.200.jar:. com.company.legacy.Main"
    echo
    echo "Default login: admin / password123"
else
    echo "✗ Compilation failed. Check errors above."
    exit 1
fi

# Clean up
rm -f sources.txt