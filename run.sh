#!/bin/bash

echo "========================================"
echo "Routing Algorithm Learning Platform"
echo "========================================"
echo ""

echo "[1/2] Building Spring Boot application..."
mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "Build failed! Please check the error messages above."
    exit 1
fi

echo ""
echo "[2/2] Starting Spring Boot server..."
echo "Server will be available at: http://localhost:8080"
echo ""
echo "Press Ctrl+C to stop the server"
echo ""

mvn spring-boot:run
