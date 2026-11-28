@echo off
title PulseFit Interactive Console Client
echo ==========================================================
echo   PULSEFIT INTERACTIVE CLI - LIVE CONSOLE CLIENT
echo ==========================================================
set "BASE_DIR=%~dp0"
set "JAVA_CMD=C:\Program Files\Java\jdk-21\bin\java.exe"
if not exist "%JAVA_CMD%" set "JAVA_CMD=java"

"%JAVA_CMD%" -jar "%BASE_DIR%pulsefit-cli\target\pulsefit-cli-1.0.0-SNAPSHOT.jar"

pause
