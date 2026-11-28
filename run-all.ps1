# PulseFit Fitness Platform - Launch Automation Script
Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host "  PULSEFIT MULTI-FACILITY MEMBERSHIP & ATTENDANCE PLATFORM" -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Cyan

$baseDir = $PSScriptRoot
$mvnCmd = "C:\Users\bhanuprakash reddy\Downloads\maven-mvnd-1.0.6-windows-amd64\maven-mvnd-1.0.6-windows-amd64\mvn\bin\mvn.cmd"
if (-not (Test-Path $mvnCmd)) {
    $mvnCmd = "mvn"
}

Write-Host "`n[Step 1/7] Checking jar packages..." -ForegroundColor Yellow
$needBuild = -not (Test-Path "$baseDir\api-gateway\target\api-gateway-1.0.0-SNAPSHOT.jar")
if ($needBuild) {
    Write-Host "Building microservices..." -ForegroundColor Yellow
    Push-Location $baseDir
    & $mvnCmd clean package -DskipTests
    Pop-Location
} else {
    Write-Host "Pre-built jar packages found! Starting services directly..." -ForegroundColor Green
}

$javaCmd = "C:\Program Files\Java\jdk-21\bin\java.exe"
if (-not (Test-Path $javaCmd)) { $javaCmd = "java" }

Write-Host "`n[Step 2/7] Starting Eureka Service Discovery (:8762)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\eureka-server'; & '$javaCmd' -jar target\eureka-server-1.0.0-SNAPSHOT.jar"
Write-Host "Waiting 8 seconds for Eureka registry to initialize..." -ForegroundColor DarkGray
Start-Sleep -Seconds 8

Write-Host "`n[Step 3/7] Starting API Gateway (:8080)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\api-gateway'; & '$javaCmd' -jar target\api-gateway-1.0.0-SNAPSHOT.jar"

Write-Host "`n[Step 4/7] Starting Auth Service (:8085)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\auth-service'; & '$javaCmd' -jar target\auth-service-1.0.0-SNAPSHOT.jar"

Write-Host "`n[Step 5/7] Starting Member Service (:8082)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\member-service'; & '$javaCmd' -jar target\member-service-1.0.0-SNAPSHOT.jar"

Write-Host "`n[Step 6/7] Starting Subscription Service (:8083)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\subscription-service'; & '$javaCmd' -jar target\subscription-service-1.0.0-SNAPSHOT.jar"

Write-Host "`n[Step 7/7] Starting Attendance Service (:8084)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\attendance-service'; & '$javaCmd' -jar target\attendance-service-1.0.0-SNAPSHOT.jar"

Write-Host "`n==========================================================" -ForegroundColor Green
Write-Host "All PulseFit Microservices have been launched in windows!" -ForegroundColor Green
Write-Host "  - Eureka Discovery:     http://localhost:8762" -ForegroundColor Cyan
Write-Host "  - API Gateway:          http://localhost:8080" -ForegroundColor Cyan
Write-Host "  - Auth Service:         http://localhost:8085" -ForegroundColor Cyan
Write-Host "  - Member Service:       http://localhost:8082" -ForegroundColor Cyan
Write-Host "  - Subscription Service: http://localhost:8083" -ForegroundColor Cyan
Write-Host "  - Attendance Service:   http://localhost:8084" -ForegroundColor Cyan
Write-Host "  - Interactive CLI:      cd '$baseDir\pulsefit-cli'; java -cp target\pulsefit-cli-1.0.0-SNAPSHOT.jar com.pulsefit.cli.PulseFitInteractiveCLI" -ForegroundColor Magenta
Write-Host "==========================================================" -ForegroundColor Green

# Launch the Interactive Console Client in its own terminal window
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\pulsefit-cli'; java -cp target\pulsefit-cli-1.0.0-SNAPSHOT.jar com.pulsefit.cli.PulseFitInteractiveCLI"

# Open the Web Dashboard
Start-Process "file://$baseDir\pulsefit-ui\index.html"

