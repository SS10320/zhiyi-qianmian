# PowerShell startup script - Start frontend development server
# Usage: .\start.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Starting Zhiyi Qianmian Frontend" -ForegroundColor Cyan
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

Write-Host ""
Write-Host "Starting development server..." -ForegroundColor Cyan
Write-Host "Access URL: http://localhost:3000" -ForegroundColor Green
Write-Host ""

# Verify vite is installed
$vitePath = "node_modules\vite\bin\vite.js"
if (-not (Test-Path $vitePath)) {
    Write-Host "Vite not found, installing dependencies..." -ForegroundColor Yellow
    npm install
}

# Start service
Write-Host "Starting Vite..." -ForegroundColor Cyan
node node_modules\vite\bin\vite.js
