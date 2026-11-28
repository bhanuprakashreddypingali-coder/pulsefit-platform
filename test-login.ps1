$body = '{"username":"admin","password":"admin123"}'
$res = Invoke-RestMethod -Uri 'http://localhost:8080/auth/login' -Method Post -ContentType 'application/json' -Body $body
$res | ConvertTo-Json
