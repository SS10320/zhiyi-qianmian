# Verify environment setup
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Environment Setup Verification" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check DEEPSEEK_API_KEY
$deepseekKey = [System.Environment]::GetEnvironmentVariable('DEEPSEEK_API_KEY', 'User')
if ($deepseekKey) {
    Write-Host "[OK] DEEPSEEK_API_KEY: Set (length: $($deepseekKey.Length))" -ForegroundColor Green
} else {
    Write-Host "[X] DEEPSEEK_API_KEY: Not set" -ForegroundColor Red
}

# Check TRANSLATION_SERVICE_URL
$translationUrl = [System.Environment]::GetEnvironmentVariable('TRANSLATION_SERVICE_URL', 'User')
if ($translationUrl) {
    Write-Host "[OK] TRANSLATION_SERVICE_URL: $translationUrl" -ForegroundColor Green
} else {
    Write-Host "[INFO] TRANSLATION_SERVICE_URL: Not set (will use default: http://localhost:8082)" -ForegroundColor Yellow
}

# Check APP_AES256_KEY_B64 (for translation-service)
$aesKey = [System.Environment]::GetEnvironmentVariable('APP_AES256_KEY_B64', 'Machine')
if (-not $aesKey) {
    $aesKey = [System.Environment]::GetEnvironmentVariable('APP_AES256_KEY_B64', 'User')
}
if ($aesKey) {
    Write-Host "[OK] APP_AES256_KEY_B64: Set (length: $($aesKey.Length))" -ForegroundColor Green
} else {
    Write-Host "[INFO] APP_AES256_KEY_B64: Not set (translation-service will use fallback key)" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Next Steps:" -ForegroundColor Cyan
Write-Host "1. Close current PowerShell window" -ForegroundColor Yellow
Write-Host "2. Open new PowerShell window" -ForegroundColor Yellow
Write-Host "3. Start services:" -ForegroundColor Yellow
Write-Host "   - translation-service: cd backend; mvn -pl translation-service -DskipTests spring-boot:run" -ForegroundColor Gray
Write-Host "   - orchestrator: cd transcreation-mvp; .\start.ps1" -ForegroundColor Gray
Write-Host "   - frontend: cd transcreation-frontend; .\start.ps1" -ForegroundColor Gray
Write-Host "========================================" -ForegroundColor Cyan
