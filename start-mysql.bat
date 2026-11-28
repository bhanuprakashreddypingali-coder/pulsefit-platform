@echo off
title PulseFit - MySQL Database Starter
echo ==========================================================
echo        STARTING MYSQL SERVICE (MySQL80)
echo ==========================================================

net session >nul 2>&1
if %errorlevel% == 0 (
    echo Starting MySQL80 service directly...
    net start MySQL80
) else (
    echo Requesting administrator permission to start MySQL80...
    powershell -Command "Start-Process cmd -ArgumentList '/c net start MySQL80' -Verb RunAs"
)

echo.
echo Checking port 3306...
powershell -ExecutionPolicy Bypass -File "%~dp0check-db.ps1" | findstr "CONNECTED" >nul
if %errorlevel% == 0 (
    echo MySQL is successfully running on port 3306!
) else (
    echo Please ensure MySQL80 is running (or start it in Services.msc / MySQL Workbench).
)
echo.
pause
