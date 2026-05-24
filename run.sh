#!/bin/bash

echo "============================================"
echo "   ☕ Café POS System - Compile and Run"
echo "============================================"
echo ""
echo "Current folder: $(pwd)"
echo ""

# Check Java
echo "[CHECK] Looking for Java..."
if ! command -v java &> /dev/null; then
    echo "[ERROR] Java is not installed!"
    echo "Install Java JDK 21 from: https://adoptium.net/"
    exit 1
fi
echo "[OK] Java found: $(java -version 2>&1 | head -1)"
echo ""

# Check lib folder
echo "[CHECK] Looking for JAR files..."
if [ ! -f lib/postgresql-*.jar ]; then
    echo "[ERROR] Missing PostgreSQL JDBC driver in lib/ folder!"
    exit 1
fi
echo "[OK] JAR files found"
echo ""

# Check source
echo "[CHECK] Looking for source files..."
if [ ! -f src/com/posapp/Main.java ]; then
    echo "[ERROR] Cannot find src/com/posapp/Main.java"
    echo "Are you running this from the correct folder?"
    echo "Current folder: $(pwd)"
    exit 1
fi
echo "[OK] Source files found"
echo ""

# Clean
echo "[1/3] Cleaning old files..."
rm -rf bin
mkdir -p bin
echo "      Done."
echo ""

# Compile
echo "[2/3] Compiling... (this may take a moment)"
javac -encoding UTF-8 -cp "lib/*" -d bin \
    src/com/posapp/util/*.java \
    src/com/posapp/model/*.java \
    src/com/posapp/dao/*.java \
    src/com/posapp/dao/impl/*.java \
    src/com/posapp/controller/*.java \
    src/com/posapp/view/*.java \
    src/com/posapp/view/panels/*.java \
    src/com/posapp/view/dialogs/*.java \
    src/com/posapp/view/components/*.java \
    src/com/posapp/Main.java \
    src/com/posapp/AppContext.java

if [ $? -ne 0 ]; then
    echo ""
    echo "============================================"
    echo "   ❌ COMPILATION FAILED!"
    echo "   See errors above for details."
    echo "============================================"
    echo ""
    exit 1
fi
echo "      Compilation successful!"
echo ""

# Copy icon resources into runtime classpath
mkdir -p bin/icons
cp -r src/icons/* bin/icons/

echo "# Run"
echo "[3/3] Starting Café POS System..."
echo "============================================"
echo ""

java -cp "bin:lib/*" com.posapp.Main

echo ""
echo "============================================"
echo "   Application closed."
echo "============================================"