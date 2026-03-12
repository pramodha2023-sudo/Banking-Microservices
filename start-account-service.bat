@echo off
echo ========================================
echo Starting Account Service (Port 8081)
echo ========================================
cd /d "%~dp0account-service"
call mvn spring-boot:run
