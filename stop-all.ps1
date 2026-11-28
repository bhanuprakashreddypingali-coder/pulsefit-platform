# PulseFit Microservices Platform - Shutdown Automation Script
Write-Host "Stopping all PulseFit Microservices..." -ForegroundColor Yellow

$ports = @(8762, 8761, 8080, 8081, 8082, 8083, 8084)

foreach ($port in $ports) {
    try {
        $connections = Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue
        if ($connections) {
            foreach ($conn in $connections) {
                $pidToKill = $conn.OwningProcess
                if ($pidToKill -gt 0) {
                    Write-Host "Killing process $pidToKill listening on port $port..." -ForegroundColor Cyan
                    Stop-Process -Id $pidToKill -Force -ErrorAction SilentlyContinue
                }
            }
        } else {
            Write-Host "Port $port is free." -ForegroundColor DarkGray
        }
    } catch {
        Write-Host "Error checking port ${port}: $_" -ForegroundColor Red
    }
}

Write-Host "All PulseFit Microservice ports cleared successfully." -ForegroundColor Green
