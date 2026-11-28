@echo off
title Push PulseFit to GitHub
echo ==========================================================
echo           PUSH PULSEFIT PLATFORM TO GITHUB
echo ==========================================================
cd /d "%~dp0"

git remote get-url origin >nul 2>&1
if %errorlevel% neq 0 (
    echo No GitHub remote URL found.
    set /p REPO_URL="Enter your GitHub Repository URL (e.g., https://github.com/username/pulsefit-platform.git): "
    if "%REPO_URL%"=="" (
        echo Error: No repository URL entered. Exiting.
        pause
        exit /b 1
    )
    git remote add origin %REPO_URL%
    echo Remote origin set to %REPO_URL%
)

echo.
echo Pushing branch 'main' to GitHub origin...
git push -u origin main

if %errorlevel% == 0 (
    echo.
    echo ==========================================================
    echo SUCCESS: Project successfully pushed to GitHub!
    echo ==========================================================
) else (
    echo.
    echo If authentication failed, please sign in to GitHub in the popup window.
)

pause
