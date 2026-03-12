@echo off
echo ========================================
echo Starting Transaction Service (Port 8082)
echo ========================================
cd /d "%~dp0transaction-service"
call mvn spring-boot:run
