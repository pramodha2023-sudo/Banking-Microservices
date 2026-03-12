@echo off
echo ========================================
echo Banking Microservices - Build Script
echo ========================================
echo.

cd /d "%~dp0"

echo Building Transaction Service...
cd transaction-service
call mvn clean package -DskipTests
if %errorlevel% neq 0 (
    echo ERROR: Transaction Service build failed!
    pause
    exit /b 1
)
echo Transaction Service build completed successfully!
echo.

echo Building Account Service...
cd ..\account-service
call mvn clean package -DskipTests
if %errorlevel% neq 0 (
    echo ERROR: Account Service build failed!
    pause
    exit /b 1
)
echo Account Service build completed successfully!
echo.

echo Building Frontend Application...
cd ..\frontend
call mvn clean package -DskipTests
if %errorlevel% neq 0 (
    echo ERROR: Frontend build failed!
    pause
    exit /b 1
)
echo Frontend build completed successfully!
echo.

cd ..
echo ========================================
echo All services built successfully!
echo ========================================
pause
