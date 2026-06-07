@echo off
echo ========================================
echo Routing Algorithm Learning Platform
echo ========================================
echo.

echo [1/2] Building Spring Boot application...
call mvn clean package -DskipTests

if %ERRORLEVEL% NEQ 0 (
    echo Build failed! Please check the error messages above.
    pause
    exit /b 1
)

echo.
echo [2/2] Starting Spring Boot server...
echo Server will be available at: http://localhost:8080
echo.
echo Press Ctrl+C to stop the server
echo.

call mvn spring-boot:run

pause
