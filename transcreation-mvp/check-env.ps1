# Check environment variables
Write-Host "Checking environment variables..." -ForegroundColor Cyan
Write-Host ""

# Check system environment variable
$systemKey = [System.Environment]::GetEnvironmentVariable('DEEPSEEK_API_KEY', 'Machine')
$userKey = [System.Environment]::GetEnvironmentVariable('DEEPSEEK_API_KEY', 'User')
$processKey = $env:DEEPSEEK_API_KEY

Write-Host "System (Machine) DEEPSEEK_API_KEY: " -NoNewline
if ($systemKey) {
    Write-Host "Set (length: $($systemKey.Length))" -ForegroundColor Green
} else {
    Write-Host "Not set" -ForegroundColor Yellow
}

Write-Host "User DEEPSEEK_API_KEY: " -NoNewline
if ($userKey) {
    Write-Host "Set (length: $($userKey.Length))" -ForegroundColor Green
} else {
    Write-Host "Not set" -ForegroundColor Yellow
}

Write-Host "Process DEEPSEEK_API_KEY: " -NoNewline
if ($processKey) {
    Write-Host "Set (length: $($processKey.Length))" -ForegroundColor Green
} else {
    Write-Host "Not set" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Note: If system/user variables are set but process variable is not," -ForegroundColor Yellow
Write-Host "      you need to restart PowerShell to load them." -ForegroundColor Yellow
