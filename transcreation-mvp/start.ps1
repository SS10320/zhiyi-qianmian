# PowerShell startup script - Auto-load system environment variables and start service
# Usage: .\start.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Starting Transcreation MVP Service" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

# Check Node.js
if (-not (Get-Command node -ErrorAction SilentlyContinue)) {
    Write-Host "Error: Node.js not found. Please install Node.js first." -ForegroundColor Red
    exit 1
}

# Check dependencies
if (-not (Test-Path "node_modules")) {
    Write-Host "Installing dependencies..." -ForegroundColor Yellow
    npm install
}

# Load environment variables from system/user scope to process scope
# This ensures Node.js process can access them even if PowerShell session didn't inherit them
$systemKey = [System.Environment]::GetEnvironmentVariable('DEEPSEEK_API_KEY', 'Machine')
$userKey = [System.Environment]::GetEnvironmentVariable('DEEPSEEK_API_KEY', 'User')
$translationUrl = [System.Environment]::GetEnvironmentVariable('TRANSLATION_SERVICE_URL', 'Machine')
if (-not $translationUrl) {
    $translationUrl = [System.Environment]::GetEnvironmentVariable('TRANSLATION_SERVICE_URL', 'User')
}

# Set to process environment if found in system/user scope
if ($systemKey -and -not $env:DEEPSEEK_API_KEY) {
    $env:DEEPSEEK_API_KEY = $systemKey
    Write-Host "[ENV] Loaded DEEPSEEK_API_KEY from System environment" -ForegroundColor Green
} elseif ($userKey -and -not $env:DEEPSEEK_API_KEY) {
    $env:DEEPSEEK_API_KEY = $userKey
    Write-Host "[ENV] Loaded DEEPSEEK_API_KEY from User environment" -ForegroundColor Green
}

if ($translationUrl -and -not $env:TRANSLATION_SERVICE_URL) {
    $env:TRANSLATION_SERVICE_URL = $translationUrl
    Write-Host "[ENV] Loaded TRANSLATION_SERVICE_URL from environment" -ForegroundColor Green
}

# Display environment variable status (without showing full key)
if ($env:DEEPSEEK_API_KEY) {
    $keyLength = $env:DEEPSEEK_API_KEY.Length
    Write-Host "[ENV] DEEPSEEK_API_KEY: Set (length: $keyLength)" -ForegroundColor Green
} else {
    Write-Host "[ENV] DEEPSEEK_API_KEY: Not set (will use translation-service or mock)" -ForegroundColor Yellow
    Write-Host "[ENV] Tip: Set it in System/User environment variables and restart PowerShell" -ForegroundColor Yellow
}

if ($env:TRANSLATION_SERVICE_URL) {
    $url = $env:TRANSLATION_SERVICE_URL
    Write-Host "[ENV] TRANSLATION_SERVICE_URL: $url" -ForegroundColor Green
} else {
    Write-Host "[ENV] TRANSLATION_SERVICE_URL: Not set (using default: http://localhost:8082)" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Starting service..." -ForegroundColor Cyan
Write-Host ""

# Start service (environment variables will be inherited automatically)
npm run dev
