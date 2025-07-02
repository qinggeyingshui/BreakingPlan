# Simple DeepSeek API Test
Write-Host "Testing DeepSeek API..."

# Get API key from config
$configPath = "backend\src\main\resources\application.yml"
$content = Get-Content $configPath -Raw
$apiKey = ($content | Select-String 'api-key:\s*(.+)').Matches[0].Groups[1].Value.Trim()

Write-Host "API Key found: $($apiKey.Substring(0,10))..."

# Test API call
$url = "https://api.deepseek.com/chat/completions"
$headers = @{
    "Content-Type" = "application/json"
    "Authorization" = "Bearer $apiKey"
}

$requestBody = @{
    model = "deepseek-chat"
    messages = @(
        @{ role = "system"; content = "You are a helpful assistant." },
        @{ role = "user"; content = "Hello!" }
    )
    stream = $false
} | ConvertTo-Json -Depth 10

Write-Host "Making API request to: $url"
Write-Host "Request body: $requestBody"

try {
    $response = Invoke-RestMethod -Uri $url -Method POST -Headers $headers -Body $requestBody
    Write-Host "SUCCESS: API call completed"
    Write-Host "Response: $($response | ConvertTo-Json -Depth 5)"
} catch {
    Write-Host "FAILED: $($_.Exception.Message)"
    if ($_.Exception.Response) {
        Write-Host "Status Code: $($_.Exception.Response.StatusCode)"
        Write-Host "Status Description: $($_.Exception.Response.StatusDescription)"
    }
}

Write-Host "Test completed."