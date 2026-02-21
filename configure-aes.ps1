# 配置 AES 密钥
Write-Host "配置 AES 密钥 (APP_AES256_KEY_B64)..." -ForegroundColor Cyan
Write-Host ""

# 生成 32 字节的随机密钥
$keyBytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($keyBytes)

# 转换为 Base64
$base64Key = [Convert]::ToBase64String($keyBytes)

Write-Host "生成的 AES-256 密钥 (Base64):" -ForegroundColor Yellow
Write-Host $base64Key -ForegroundColor White
Write-Host ""

# 设置为用户环境变量（永久）
[System.Environment]::SetEnvironmentVariable("APP_AES256_KEY_B64", $base64Key, "User")
Write-Host "[成功] 已设置为用户环境变量（永久）" -ForegroundColor Green

# 设置为当前进程环境变量（立即生效）
$env:APP_AES256_KEY_B64 = $base64Key
Write-Host "[成功] 已设置为当前进程环境变量（立即生效）" -ForegroundColor Green

Write-Host ""
Write-Host "验证配置:" -ForegroundColor Yellow
$verify = [System.Environment]::GetEnvironmentVariable("APP_AES256_KEY_B64", "User")
if ($verify) {
    Write-Host "  用户级别: 已设置" -ForegroundColor Green
    Write-Host "  密钥: $verify" -ForegroundColor Gray
} else {
    Write-Host "  用户级别: 未设置" -ForegroundColor Red
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "配置完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "下一步: 重启需要 AES 密钥的服务" -ForegroundColor Yellow
Write-Host "  - translation-service (8082)" -ForegroundColor White
Write-Host "  - auth-service (8081)" -ForegroundColor White
