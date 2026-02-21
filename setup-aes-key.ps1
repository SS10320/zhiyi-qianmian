# 配置 AES 密钥环境变量
Write-Host "配置 AES 密钥 (APP_AES256_KEY_B64)..." -ForegroundColor Cyan
Write-Host ""

# 检查当前环境变量
Write-Host "[1] 检查当前环境变量..." -ForegroundColor Yellow
$currentKey = [System.Environment]::GetEnvironmentVariable("APP_AES256_KEY_B64", "User")
if ($currentKey) {
    Write-Host "  [已存在] APP_AES256_KEY_B64 (用户级别)" -ForegroundColor Green
    Write-Host "  值: $($currentKey.Substring(0, [Math]::Min(20, $currentKey.Length)))..." -ForegroundColor Gray
} else {
    Write-Host "  [未设置] APP_AES256_KEY_B64" -ForegroundColor Yellow
}

Write-Host ""

# 生成新的 AES-256 密钥（如果不存在）
if (-not $currentKey) {
    Write-Host "[2] 生成新的 AES-256 密钥..." -ForegroundColor Yellow
    
    # 生成 32 字节 (256 位) 的随机密钥
    $keyBytes = New-Object byte[] 32
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    $rng.GetBytes($keyBytes)
    
    # 转换为 Base64
    $base64Key = [Convert]::ToBase64String($keyBytes)
    
    Write-Host "  生成的密钥 (Base64): $base64Key" -ForegroundColor Gray
    Write-Host ""
    
    # 设置为用户环境变量（永久）
    Write-Host "[3] 设置环境变量（用户级别，永久）..." -ForegroundColor Yellow
    [System.Environment]::SetEnvironmentVariable("APP_AES256_KEY_B64", $base64Key, "User")
    
    Write-Host "  [成功] 已设置为用户环境变量" -ForegroundColor Green
    Write-Host ""
    Write-Host "  [重要] 请保存这个密钥，用于生产环境：" -ForegroundColor Yellow
    Write-Host "  APP_AES256_KEY_B64=$base64Key" -ForegroundColor White
    Write-Host ""
    
    # 同时设置为当前进程环境变量（立即生效）
    $env:APP_AES256_KEY_B64 = $base64Key
    Write-Host "  [成功] 已设置为当前进程环境变量（立即生效）" -ForegroundColor Green
    
} else {
    Write-Host "[2] 使用现有密钥..." -ForegroundColor Yellow
    Write-Host "  如需重新生成，请先删除现有环境变量" -ForegroundColor Gray
    Write-Host ""
    
    # 确保当前进程也有这个变量
    $env:APP_AES256_KEY_B64 = $currentKey
    Write-Host "  [成功] 已同步到当前进程环境变量" -ForegroundColor Green
}

Write-Host ""
Write-Host "[4] 验证环境变量..." -ForegroundColor Yellow
$verifyKey = [System.Environment]::GetEnvironmentVariable("APP_AES256_KEY_B64", "User")
$verifyProcess = $env:APP_AES256_KEY_B64

if ($verifyKey) {
    Write-Host "  [OK] 用户级别: 已设置" -ForegroundColor Green
} else {
    Write-Host "  [X] 用户级别: 未设置" -ForegroundColor Red
}

if ($verifyProcess) {
    Write-Host "  [OK] 当前进程: 已设置" -ForegroundColor Green
} else {
    Write-Host "  [X] 当前进程: 未设置" -ForegroundColor Red
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "配置完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "下一步操作：" -ForegroundColor Yellow
Write-Host "1. 重启需要 AES 密钥的服务（如 translation-service）" -ForegroundColor White
Write-Host "2. 新启动的服务会自动读取用户级别的环境变量" -ForegroundColor White
Write-Host ""
Write-Host "注意：" -ForegroundColor Yellow
Write-Host "- 用户级别的环境变量在重启 PowerShell 后仍然有效" -ForegroundColor Gray
Write-Host "- 如果服务已经在运行，需要重启服务才能读取新的环境变量" -ForegroundColor Gray
Write-Host "- 生产环境请使用安全的密钥管理方式" -ForegroundColor Gray
