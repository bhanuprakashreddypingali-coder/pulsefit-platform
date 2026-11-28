try {
    $tcp = New-Object System.Net.Sockets.TcpClient
    $tcp.Connect("127.0.0.1", 3306)
    Write-Output "CONNECTED"
    $tcp.Close()
} catch {
    Write-Output "REFUSED"
}
