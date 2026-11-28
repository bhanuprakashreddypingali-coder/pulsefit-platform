@echo off
title Stop PulseFit Microservices
echo Stopping all PulseFit Microservices...

for %%P in (8762 8761 8080 8085 8081 8082 8083 8084) do (
    for /f "tokens=5" %%a in ('netstat -aon ^| findstr :%%P ^| findstr LISTENING') do (
        echo Killing PID %%a on port %%P...
        taskkill /F /PID %%a >nul 2>&1
    )
)

echo.
echo All PulseFit microservice ports cleared successfully.
pause
