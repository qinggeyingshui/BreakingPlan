$headers = @{
    'Content-Type' = 'application/json'
    'Accept' = 'text/event-stream'
}

$body = @{
    message = '你好'
    hollandCode = 'R'
} | ConvertTo-Json

try {
    $response = Invoke-WebRequest -Uri 'http://localhost:8888/api/chat/stream' -Method POST -Headers $headers -Body $body
    Write-Host "Status Code: $($response.StatusCode)"
    Write-Host "Content:"
    Write-Host $response.Content
} catch {
    Write-Host "Error: $($_.Exception.Message)"
    Write-Host "Response: $($_.Exception.Response)"
}