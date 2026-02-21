# PowerShell startup script - Start frontend development server
# Usage: .\start.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Starting Transcreation Frontend" -ForegroundColor Cyan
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
Write-Host "Access URL: http://localhost:5173" -ForegroundColor Green
Write-Host ""

# Start service
npm run dev
