# Fix Vite path issue
Write-Host "Checking Vite installation..." -ForegroundColor Cyan

$vitePath = "node_modules\vite\bin\vite.js"
if (Test-Path $vitePath) {
    Write-Host "[OK] Vite found at: $vitePath" -ForegroundColor Green
    $fullPath = Resolve-Path $vitePath
    Write-Host "[INFO] Full path: $fullPath" -ForegroundColor Gray
} else {
    Write-Host "[ERROR] Vite not found at: $vitePath" -ForegroundColor Red
    Write-Host "Reinstalling dependencies..." -ForegroundColor Yellow
    npm install
}

Write-Host ""
Write-Host "Checking for problematic environment variables..." -ForegroundColor Cyan
$envVars = @('VITE_PATH', 'NODE_PATH', 'NPM_CONFIG_PREFIX')
foreach ($var in $envVars) {
    $value = [System.Environment]::GetEnvironmentVariable($var, 'User')
    if ($value) {
        Write-Host "[WARN] $var is set to: $value" -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "Try running: npm run dev" -ForegroundColor Green
