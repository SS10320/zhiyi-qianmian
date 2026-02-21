# Setup DeepSeek API Key
# Usage: .\setup-deepseek-key.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "DeepSeek API Key Setup" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check if already set
$currentKey = [System.Environment]::GetEnvironmentVariable('DEEPSEEK_API_KEY', 'User')
if ($currentKey) {
    Write-Host "Current DEEPSEEK_API_KEY (User): Set (length: $($currentKey.Length))" -ForegroundColor Green
    Write-Host ""
    $choice = Read-Host "Do you want to update it? (Y/N)"
    if ($choice -ne 'Y' -and $choice -ne 'y') {
        Write-Host "Cancelled." -ForegroundColor Yellow
        exit 0
    }
}

Write-Host "Please enter your DeepSeek API Key:" -ForegroundColor Yellow
Write-Host "(You can get it from: https://platform.deepseek.com/api_keys)" -ForegroundColor Gray
Write-Host ""
$apiKey = Read-Host "DeepSeek API Key" -AsSecureString

# Convert SecureString to plain text
$BSTR = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($apiKey)
$plainKey = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($BSTR)

if ([string]::IsNullOrWhiteSpace($plainKey)) {
    Write-Host "Error: API Key cannot be empty." -ForegroundColor Red
    exit 1
}

# Set as User environment variable (doesn't require admin)
try {
    [System.Environment]::SetEnvironmentVariable('DEEPSEEK_API_KEY', $plainKey, 'User')
    Write-Host ""
    Write-Host "Success! DEEPSEEK_API_KEY has been set as User environment variable." -ForegroundColor Green
    Write-Host ""
    Write-Host "Next steps:" -ForegroundColor Cyan
    Write-Host "1. Close this PowerShell window" -ForegroundColor Yellow
    Write-Host "2. Open a new PowerShell window" -ForegroundColor Yellow
    Write-Host "3. Run: .\start.ps1" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Or, if you want to use it immediately in this session:" -ForegroundColor Cyan
    Write-Host "  `$env:DEEPSEEK_API_KEY = 'your_key_here'" -ForegroundColor Gray
    Write-Host "  npm run dev" -ForegroundColor Gray
} catch {
    Write-Host "Error setting environment variable: $_" -ForegroundColor Red
    exit 1
}
