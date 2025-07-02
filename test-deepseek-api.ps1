$headers = @{
    'Content-Type' = 'application/json'
    'Authorization' = 'Bearer sk-87789578bf804c7f8632cc932a48c0c3'
}

$body = @{
    model = 'deepseek-chat'
    messages = @(
        @{
            role = 'user'
            content = 'Hello'
        }
    )
    max_tokens = 10
} | ConvertTo-Json -Depth 3

try {
    Write-Host "Testing DeepSeek API..."
    Write-Host "Request Body: $body"
    
    $response = Invoke-RestMethod -Uri 'https://api.deepseek.com/v1/chat/completions' -Method POST -Headers $headers -Body $body
    
    Write-Host "Success! Response:"
    $response | ConvertTo-Json -Depth 3
    
} catch {
    Write-Host "Error occurred:"
    Write-Host "Status Code: $($_.Exception.Response.StatusCode)"
    Write-Host "Status Description: $($_.Exception.Response.StatusDescription)"
    Write-Host "Error Message: $($_.Exception.Message)"
    
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response Body: $responseBody"
    }
}