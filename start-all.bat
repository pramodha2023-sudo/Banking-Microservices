@echo off
echo ========================================
echo Banking Microservices - Complete Setup
echo ========================================
echo.
echo This script will:
echo 1. Build all services
echo 2. Start Transaction Service
echo 3. Start Account Service
echo 4. Launch Frontend Application
echo.
echo Press any key to continue...
pause > nul

cd /d "%~dp0"

echo.
echo Step 1: Building all services...
call build.bat
if %errorlevel% neq 0 (
    echo Build failed! Please fix errors and try again.
    pause
    exit /b 1
)

echo.
echo Step 2: Starting Transaction Service in new window...
start "Transaction Service" cmd /k "cd /d "%~dp0" && start-transaction-service.bat"
timeout /t 5 > nul

echo.
echo Step 3: Starting Account Service in new window...
start "Account Service" cmd /k "cd /d "%~dp0" && start-account-service.bat"
timeout /t 5 > nul

echo.
echo Step 4: Waiting for services to initialize (15 seconds)...
timeout /t 15 > nul

echo.
echo Step 5: Launching Frontend Application...
start "Banking Frontend" cmd /k "cd /d "%~dp0" && start-frontend.bat"

echo.
echo ========================================
echo All services started!
echo.
echo Transaction Service: http://localhost:8082
echo Account Service: http://localhost:8081
echo Frontend: JavaFX Application Window
echo.
echo Test accounts: ACC001, ACC002, ACC003
echo ========================================
echo.
echo Press any key to exit this window...
pause > nul
