# Frontend Error Fix Script (前端错误修复脚本)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Frontend Error Fix Script" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check if in frontend directory
if (-not (Test-Path "package.json")) {
    Write-Host "Error: Please run this script in the frontend directory" -ForegroundColor Red
    exit 1
}

Write-Host "[Step 1/3] Clearing Vite cache..." -ForegroundColor Yellow
if (Test-Path "node_modules\.vite") {
    Remove-Item -Recurse -Force node_modules\.vite
    Write-Host "  Vite cache cleared" -ForegroundColor Green
} else {
    Write-Host "  No cache to clear" -ForegroundColor Gray
}

Write-Host ""
Write-Host "[Step 2/3] Checking and installing dependencies..." -ForegroundColor Yellow
if (-not (Test-Path "node_modules\sass-embedded")) {
    Write-Host "  Installing sass-embedded..." -ForegroundColor Gray
    npm install -D sass-embedded
    Write-Host "  sass-embedded installed" -ForegroundColor Green
} else {
    Write-Host "  sass-embedded already exists" -ForegroundColor Green
}

Write-Host ""
Write-Host "[Step 3/3] Verifying dependencies..." -ForegroundColor Yellow
npm install
Write-Host "  Dependencies verified" -ForegroundColor Green

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Fix completed!" -ForegroundColor Green
Write-Host "Please run: npm run dev" -ForegroundColor Yellow
Write-Host "========================================" -ForegroundColor Cyan
