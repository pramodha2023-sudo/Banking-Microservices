@echo off
echo ========================================
echo Starting Banking Frontend
echo ========================================
cd /d "%~dp0frontend"
call mvn clean javafx:run
