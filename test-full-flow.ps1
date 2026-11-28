$loginBody = '{"username":"admin","password":"admin123"}'
$auth = Invoke-RestMethod -Uri 'http://localhost:8080/auth/login' -Method Post -ContentType 'application/json' -Body $loginBody
$token = $auth.token
Write-Output "JWT Token generated successfully."

$headers = @{
    "Authorization" = "Bearer $token"
}

Write-Output "`nTesting GET /members via Gateway (port 8080)..."
$members = Invoke-RestMethod -Uri 'http://localhost:8080/members' -Method Get -Headers $headers
Write-Output "Found $($members.Count) members:"
$members | Select-Object memberCode, fullName, email, currentStatus | Format-Table

Write-Output "`nTesting GET /subscriptions/plans via Gateway (port 8080)..."
$plans = Invoke-RestMethod -Uri 'http://localhost:8080/subscriptions/plans' -Method Get -Headers $headers
Write-Output "Found $($plans.Count) plans:"
$plans | Select-Object name, tier, durationDays, price | Format-Table

Write-Output "`nTesting POST /attendance/check-in via Gateway (port 8080)..."
$checkinBody = @{
    memberCode = "PF-1001"
    facilityId = "FAC-CENTRAL"
} | ConvertTo-Json
$checkin = Invoke-RestMethod -Uri 'http://localhost:8080/attendance/check-in' -Method Post -ContentType 'application/json' -Headers $headers -Body $checkinBody
$checkin | ConvertTo-Json
