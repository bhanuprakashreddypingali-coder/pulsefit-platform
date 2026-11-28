@echo off
title PulseFit Microservices Launcher
echo ==========================================================
echo   PULSEFIT MULTI-FACILITY MEMBERSHIP ^& ATTENDANCE PLATFORM
echo ==========================================================

set "BASE_DIR=%~dp0"
set "JAVA_CMD=C:\Program Files\Java\jdk-21\bin\java.exe"
if not exist "%JAVA_CMD%" set "JAVA_CMD=java"

echo.
echo [0/6] Verifying MySQL Database Server (:3306)...
powershell -ExecutionPolicy Bypass -File "%BASE_DIR%check-db.ps1" | findstr "CONNECTED" >nul
if %errorlevel% neq 0 (
    echo   MySQL port 3306 not detected. Requesting to start MySQL80 service...
    powershell -Command "Start-Process cmd -ArgumentList '/c net start MySQL80' -Verb RunAs -Wait"
    timeout /t 3 /nobreak >nul
) else (
    echo   MySQL Server is active on port 3306.
)

echo.
echo [1/6] Starting Eureka Service Discovery (:8762)...
start "Eureka-Server (:8762)" "%JAVA_CMD%" -jar "%BASE_DIR%eureka-server\target\eureka-server-1.0.0-SNAPSHOT.jar"
echo Waiting 8 seconds for Eureka registry to initialize...
timeout /t 8 /nobreak >nul

echo.
echo [2/6] Starting API Gateway (:8080)...
start "API-Gateway (:8080)" "%JAVA_CMD%" -jar "%BASE_DIR%api-gateway\target\api-gateway-1.0.0-SNAPSHOT.jar"

echo.
echo [3/6] Starting Auth Service (:8085)...
start "Auth-Service (:8085)" "%JAVA_CMD%" -jar "%BASE_DIR%auth-service\target\auth-service-1.0.0-SNAPSHOT.jar"

echo.
echo [4/6] Starting Member Service (:8082)...
start "Member-Service (:8082)" "%JAVA_CMD%" -jar "%BASE_DIR%member-service\target\member-service-1.0.0-SNAPSHOT.jar"

echo.
echo [5/6] Starting Subscription Service (:8083)...
start "Subscription-Service (:8083)" "%JAVA_CMD%" -jar "%BASE_DIR%subscription-service\target\subscription-service-1.0.0-SNAPSHOT.jar"

echo.
echo [6/6] Starting Attendance Service (:8084)...
start "Attendance-Service (:8084)" "%JAVA_CMD%" -jar "%BASE_DIR%attendance-service\target\attendance-service-1.0.0-SNAPSHOT.jar"

echo.
echo ==========================================================
echo All PulseFit Microservices have been launched in windows!
echo   - MySQL Database:       localhost:3306
echo   - Eureka Discovery:     http://localhost:8762
echo   - API Gateway:          http://localhost:8080
echo   - Auth Service:         http://localhost:8085
echo   - Member Service:       http://localhost:8082
echo   - Subscription Service: http://localhost:8083
echo   - Attendance Service:   http://localhost:8084
echo ==========================================================

echo.
echo Opening Web Dashboard...
start "" "%BASE_DIR%pulsefit-ui\index.html"

pause
